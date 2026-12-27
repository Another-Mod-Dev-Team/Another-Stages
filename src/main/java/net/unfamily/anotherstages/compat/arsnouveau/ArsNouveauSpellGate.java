package net.unfamily.anotherstages.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.event.ScribesTableInteractEvent;
import com.hollingsworth.arsnouveau.api.event.SpellCastEvent;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.spell.SpellStageGate;
import net.unfamily.anotherstages.spell.StageSpellHandler;
import net.unfamily.anotherstages.spell.StageSpellRule;
import net.unfamily.iskalib.text.MessageSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ars Nouveau spell-part gate ({@code SpellCastEvent}, server bus).
 * Part-based semantics: {@code block_cast} cancels the whole cast when any locked glyph
 * is in the recipe; {@code strip_cast} removes locked parts via
 * {@link SpellContext#withSpell} (empty remainder cancels).
 * Non-player casters (turret / automata / armor) fall back to world stages; feedback
 * fires only for player subjects.
 */
public final class ArsNouveauSpellGate {
    private ArsNouveauSpellGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsNouveau();
    }

    /** Extract part registry ids from an AN {@link Spell}. */
    public static List<String> partIdsOf(@Nullable Spell spell) {
        List<String> ids = new ArrayList<>();
        if (spell == null) {
            return ids;
        }
        for (AbstractSpellPart part : spell.recipe()) {
            if (part == null) {
                continue;
            }
            ResourceLocation id = part.getRegistryName();
            if (id != null) {
                ids.add(id.toString());
            }
        }
        return ids;
    }

    /** Part id of a glyph item stack, or {@code null} when not a glyph. */
    @Nullable
    public static String glyphPartId(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof Glyph glyph)) {
            return null;
        }
        AbstractSpellPart part = glyph.spellPart;
        if (part == null) {
            return null;
        }
        ResourceLocation id = part.getRegistryName();
        return id == null ? null : id.toString();
    }

    /** Cast gate entry ({@code SpellCastEvent}). */
    public static void onSpellCast(SpellCastEvent event) {
        if (!enabled() || event.isCanceled()) {
            return;
        }
        List<String> partIds = partIdsOf(event.spell);
        if (partIds.isEmpty()) {
            return;
        }
        var caster = event.context != null ? event.context.getUnwrappedCaster() : null;
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        StageSpellRule rule = SpellStageGate.firstBlockingRule(
                SpellStageGate.MOD_ARS_NOUVEAU, caster, event.getWorld(), partIds);
        if (rule == null) {
            return;
        }
        String action = StageSpellHandler.normalizeAction(rule.action);
        if (StageSpellHandler.ACTION_STRIP_CAST.equals(action) && event.context != null) {
            stripCast(event, player);
            return;
        }
        // block_cast (default, and strip fallback when context is unavailable)
        event.setCanceled(true);
        deliver(rule, player);
    }

    /**
     * {@code strip_cast}: remove locked parts from the context's spell. Empty remainder
     * cancels the whole cast with feedback.
     */
    private static void stripCast(SpellCastEvent event, @Nullable ServerPlayer player) {
        SpellContext context = event.context;
        Spell spell = event.spell;
        List<AbstractSpellPart> kept = new ArrayList<>();
        StageSpellRule lastRule = null;
        boolean removed = false;
        for (AbstractSpellPart part : spell.recipe()) {
            ResourceLocation id = part == null ? null : part.getRegistryName();
            if (id == null) {
                kept.add(part);
                continue;
            }
            StageSpellRule rule = SpellStageGate.firstBlockingRule(
                    SpellStageGate.MOD_ARS_NOUVEAU,
                    context != null ? context.getUnwrappedCaster() : null,
                    event.getWorld(),
                    List.of(id.toString()));
            if (rule != null) {
                removed = true;
                lastRule = rule;
                continue;
            }
            kept.add(part);
        }
        if (!removed) {
            return;
        }
        if (kept.isEmpty()) {
            event.setCanceled(true);
            deliver(lastRule, player);
            return;
        }
        Spell stripped = new Spell(kept)
                .withName(spell.name())
                .withColor(spell.color());
        try {
            stripped = stripped.withSound(spell.sound());
        } catch (Throwable ignored) {
            // Sound is optional
        }
        if (context != null) {
            context.withSpell(stripped);
        } else {
            event.spell = stripped;
        }
    }

    private static void deliver(@Nullable StageSpellRule rule, @Nullable ServerPlayer player) {
        if (rule == null || player == null) {
            return;
        }
        if (rule.messageSpec != null) {
            rule.messageSpec.sendTo(player);
        } else if (rule.messageComponent != null) {
            MessageSpec.deliver(player, rule.messageComponent, MessageSpec.Channel.ACTION_BAR);
        } else {
            MessageSpec.deliver(
                    player,
                    net.minecraft.network.chat.Component.translatable("message.another_stages.spell_locked"),
                    MessageSpec.Channel.ACTION_BAR);
        }
    }

    /**
     * Scribes Table: cancel scribing a spell containing locked glyphs into a spellbook
     * (block_encoding axis; message only — no lock overlay on this UI).
     */
    public static void onScribesTableInteract(ScribesTableInteractEvent event) {
        if (!enabled() || event.isCanceled()
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (event.level == null || event.level.isClientSide()) {
            return;
        }
        // The scribed result is validated server-side when the book saves; here the
        // interacted glyph item is checked directly.
        String partId = glyphPartId(event.stack);
        if (partId == null) {
            return;
        }
        if (SpellStageGate.isEncodeBlocked(
                SpellStageGate.MOD_ARS_NOUVEAU, player, event.level, List.of(partId))) {
            event.setCanceled(true);
        }
    }
}

package net.unfamily.anotherstages.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.constants.AMRegistries;
import at.minecraftschurli.mods.arsmagicalegacy.api.event.SpellCastEvent;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.Spell;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellPart;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellShapeGroup;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.spell.SpellStageGate;
import net.unfamily.anotherstages.spell.StageSpellHandler;
import net.unfamily.anotherstages.spell.StageSpellRule;
import net.unfamily.iskalib.text.MessageSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ars Magica: Legacy spell-part gate ({@code SpellCastEvent.Pre}, server bus).
 * <p>
 * Part-based spell: the whole cast is canceled when any locked component / shape is in
 * the spell. {@code strip_cast} <b>degrades to {@code block_cast}</b> on AML: the
 * installed AML API posts {@code SpellPartCastEvent} after the part has executed and the
 * event is not cancellable (verified against the 1.7.0 pin bytecode), so per-part
 * refusal is impossible without mixins into AML internals. This matches the documented
 * whole-spell degradation and stays fail-closed.
 *
 * <p>Non-player casters fall back to world stages; feedback only for player subjects.
 */
public final class ArsMagicaLegacySpellGate {
    private ArsMagicaLegacySpellGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsMagicaLegacy();
    }

    /** Extract spell-part registry ids from an AML {@link Spell}. */
    public static List<String> partIdsOf(@Nullable Spell spell, @Nullable net.minecraft.world.level.Level level) {
        List<String> ids = new ArrayList<>();
        if (spell == null || level == null) {
            return ids;
        }
        Registry<SpellPart> parts = AMRegistries.SPELL_PARTS;
        for (SpellShapeGroup group : spell.shapeGroups()) {
            if (group == null) {
                continue;
            }
            collect(parts, group.primaryShape(), ids);
            for (SpellPart part : group.parts()) {
                collect(parts, part, ids);
            }
            collect(parts, group.secondaryShape(), ids);
        }
        return ids;
    }

    private static void collect(Registry<SpellPart> parts, @Nullable SpellPart part, List<String> out) {
        if (part == null) {
            return;
        }
        Identifier id = parts.getKey(part);
        if (id != null) {
            out.add(id.toString());
        }
    }

    /** {@code SpellCastEvent.Pre}: whole-cast gate (block_cast; strip degrades to block). */
    public static void onSpellCastPre(SpellCastEvent.Pre event) {
        if (!enabled() || event.isCanceled()) {
            return;
        }
        var caster = event.getEntity();
        if (caster == null || caster.level() == null || caster.level().isClientSide()) {
            return;
        }
        List<String> partIds = partIdsOf(event.getSpell(), caster.level());
        if (partIds.isEmpty()) {
            return;
        }
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        StageSpellRule rule = SpellStageGate.firstBlockingRule(
                SpellStageGate.MOD_AML, caster, caster.level(), partIds);
        if (rule == null) {
            return;
        }
        // strip_cast degrades to block_cast on AML (see class javadoc) — both actions cancel.
        event.setCanceled(true);
        deliver(rule, player, event);
    }

    private static void deliver(
            @Nullable StageSpellRule rule,
            @Nullable ServerPlayer player,
            @Nullable SpellCastEvent.Pre event) {
        if (player == null) {
            return;
        }
        Component message;
        if (rule != null && rule.messageSpec != null) {
            message = rule.messageSpec.resolveComponent();
        } else if (rule != null && rule.messageComponent != null) {
            message = rule.messageComponent;
        } else {
            message = Component.translatable("message.another_stages.spell_locked");
        }
        if (event != null) {
            // AML Pre carries a cancellation message shown to the caster.
            event.setCanceled(message);
        } else if (rule != null && rule.messageSpec != null) {
            rule.messageSpec.sendTo(player);
        } else {
            MessageSpec.deliver(player, message, MessageSpec.Channel.ACTION_BAR);
        }
    }
}

package net.unfamily.anotherstages.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import net.unfamily.anotherstages.spell.SpellStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side helpers for the AN spellbook encode axis (block_encoding):
 * strip locked glyphs from a spell payload before the book saves it.
 * Pure statics; no client classes.
 */
public final class ArsNouveauBookGate {
    private ArsNouveauBookGate() {}

    /** True when at least one glyph in the spell is locked for the caster (encode axis). */
    public static boolean hasLockedPart(@Nullable Spell spell, @Nullable net.minecraft.world.entity.LivingEntity caster) {
        if (spell == null) {
            return false;
        }
        for (AbstractSpellPart part : spell.recipe()) {
            if (part != null && isLocked(part, caster)) {
                return true;
            }
        }
        return false;
    }

    /** Locked-glyph check for a single part (encode axis; client-safe entry point). */
    public static boolean isLocked(AbstractSpellPart part, @Nullable net.minecraft.world.entity.LivingEntity caster) {
        if (part == null) {
            return false;
        }
        var id = part.getRegistryName();
        if (id == null) {
            return false;
        }
        List<String> ids = List.of(id.toString());
        // Encode query with no player subject: works on both sides. Client-side the
        // stage registry calls below resolve from the local player via the same API.
        return net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlockedFor(
                SpellStageGate.MOD_ARS_NOUVEAU, caster, null, ids);
    }

    /**
     * Strip locked glyphs from the spell (kept name/color/sound/timeline).
     * Returns {@code null} when nothing was removed.
     */
    @Nullable
    public static Spell stripLocked(@Nullable Spell spell, @Nullable net.minecraft.world.entity.LivingEntity caster) {
        if (spell == null) {
            return null;
        }
        List<AbstractSpellPart> kept = new ArrayList<>();
        boolean removed = false;
        for (AbstractSpellPart part : spell.recipe()) {
            if (part != null && isLocked(part, caster)) {
                removed = true;
                continue;
            }
            kept.add(part);
        }
        if (!removed) {
            return null;
        }
        Spell stripped = new Spell(kept)
                .withName(spell.name())
                .withColor(spell.color());
        try {
            stripped = stripped.withSound(spell.sound());
        } catch (Throwable ignored) {
            // Sound is optional
        }
        try {
            stripped = stripped.withTimeline(spell.particleTimeline());
        } catch (Throwable ignored) {
            // Timeline is optional
        }
        return stripped;
    }
}

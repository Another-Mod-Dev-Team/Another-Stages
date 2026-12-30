package net.unfamily.anotherstages.spell;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Static spell gate query facade used by mod integrations.
 * Each integration passes its own mod id constant so rules are pre-partitioned per
 * spell system (no cross-mod lookup, no collision even when mods reuse ids).
 *
 * <p>{@code MOD_IRONS} / {@code MOD_ARS_NOUVEAU} / {@code MOD_AML} are the canonical
 * scoping constants; integrations must never pass a different mod id.
 */
public final class SpellStageGate {
    public static final String MOD_IRONS = "irons_spellbooks";
    public static final String MOD_ARS_NOUVEAU = "ars_nouveau";
    public static final String MOD_AML = "arsmagicalegacy";

    private SpellStageGate() {}

    /**
     * Whole-spell cast gate (Iron's style). Delivers feedback when blocked.
     * The caller must cancel the mod event / abort the cast; this method does not.
     *
     * @param caster the casting entity (turret/armor paths may be non-player)
     * @param spellIds spell id(s) participating in the cast, {@code modid:path} or bare
     * @param schoolId optional school id ({@code modid:path}) for school-scoped rules
     * @return true when the cast must be canceled
     */
    public static boolean isCastBlocked(
            String modId,
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable net.minecraft.world.level.Level level,
            List<String> spellIds,
            @Nullable String schoolId) {
        return StageSpellHandler.isCastBlocked(modId, caster, null, level, spellIds, schoolId);
    }

    /**
     * Whole-spell cast gate with an explicit owner (claimed machine / network profile).
     * Fail-closed: unknown owner resolves world stages only.
     */
    public static boolean isCastBlockedForOwner(
            String modId,
            @Nullable java.util.UUID ownerUuid,
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable net.minecraft.world.level.Level level,
            List<String> spellIds,
            @Nullable String schoolId) {
        return StageSpellHandler.isCastBlocked(modId, caster, ownerUuid, level, spellIds, schoolId);
    }

    /**
     * Part-based cast gate (AN/AML). Returns the winning rule, or {@code null} when
     * nothing blocks. Delivery is owned by the caller so {@code strip_cast} stays silent
     * per part.
     */
    @Nullable
    public static StageSpellRule firstBlockingRule(
            String modId,
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable net.minecraft.world.level.Level level,
            List<String> partIds) {
        return StageSpellHandler.firstBlockingRule(modId, caster, null, level, partIds, null);
    }

    /**
     * Strip a part list for {@code strip_cast}: locked parts removed, message delivered
     * when a player subject exists and something was removed. Empty result means the
     * caller must cancel the whole cast.
     */
    public static List<String> filterParts(
            String modId,
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable net.minecraft.world.level.Level level,
            List<String> partIds) {
        return StageSpellHandler.filterParts(modId, caster, null, level, partIds);
    }

    /**
     * Encode / learn gate (default {@code block_encoding: true}): true when the player
     * cannot inscribe / compose / learn this spell or part. Server-side authoritative;
     * client presentation is a nicety.
     */
    public static boolean isEncodeBlocked(
            String modId,
            @Nullable net.minecraft.server.level.ServerPlayer player,
            @Nullable net.minecraft.world.level.Level level,
            List<String> spellIds) {
        return StageSpellHandler.isEncodeBlocked(modId, player, level, spellIds);
    }

    /** Any rule (regardless of {@code block_encoding}) gates this content? */
    public static boolean hasAnySpellGate(String modId, List<String> spellIds) {
        return StageSpellHandler.hasAnySpellGate(modId, spellIds);
    }
}

package net.unfamily.anotherstages.compat.ironsspells;

import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.spell.SpellStageGate;
import net.unfamily.anotherstages.spell.StageSpellRule;
import net.unfamily.anotherstages.config.AsConfig;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Iron's Spells 'n Spellbooks cast gate ({@code SpellPreCastEvent}, server bus).
 * Whole-spell semantics: {@code strip_cast} degrades to {@code block_cast} because an
 * Iron's cast has no removable parts. One gate covers spellbook / scroll / armor /
 * curio cast paths — they all funnel through the same event.
 */
public final class IronSpellbooksStageGate {
    private IronSpellbooksStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinIronsSpellbooks();
    }

    /** Event listener entry ({@code SpellPreCastEvent}). */
    public static void onSpellPreCast(SpellPreCastEvent event) {
        if (!enabled() || event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level() == null || player.level().isClientSide()) {
            return;
        }
        String spellId = normalizeSpellId(event.getSpellId());
        if (spellId == null) {
            return;
        }
        String schoolId = schoolIdOf(event.getSchoolType());
        // isCastBlocked only evaluates rules and delivers feedback. Iron's aborts
        // attemptInitiateCast only when SpellPreCastEvent is canceled.
        if (SpellStageGate.isCastBlocked(
                SpellStageGate.MOD_IRONS,
                player,
                player.level(),
                List.of(spellId),
                schoolId)) {
            event.setCanceled(true);
        }
    }

    /**
     * Inscription Table gate ({@code InscribeSpellEvent}): blocks inscribing locked
     * spells into spellbooks when the winning rule has {@code block_encoding: true}
     * (default). Cast-only rules ({@code allowEncoding()}) keep inscription open.
     */
    public static boolean inscriptionBlocked(
            @Nullable Player player,
            @Nullable String spellId,
            @Nullable net.minecraft.world.level.Level level) {
        if (!enabled() || !(player instanceof ServerPlayer sp) || spellId == null || spellId.isBlank()) {
            return false;
        }
        if (level == null || level.isClientSide()) {
            return false;
        }
        String normalized = normalizeSpellId(spellId);
        if (normalized == null) {
            return false;
        }
        return SpellStageGate.isEncodeBlocked(
                SpellStageGate.MOD_IRONS, sp, level, List.of(normalized));
    }

    /** Normalize an Iron's spell id to {@code modid:path} (bare ids get the Iron's namespace). */
    @Nullable
    public static String normalizeSpellId(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String id = raw.trim();
        if (id.indexOf(':') >= 0) {
            return id;
        }
        return SpellStageGate.MOD_IRONS + ":" + id;
    }

    @Nullable
    private static String schoolIdOf(@Nullable SchoolType school) {
        if (school == null) {
            return null;
        }
        try {
            ResourceLocation id = school.getId();
            return id == null ? null : id.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Exposed for machine gates that need the winning rule semantics. */
    @Nullable
    public static StageSpellRule blockingRule(
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable net.minecraft.world.level.Level level,
            @Nullable String spellId) {
        if (spellId == null || spellId.isBlank()) {
            return null;
        }
        String normalized = normalizeSpellId(spellId);
        if (normalized == null) {
            return null;
        }
        return SpellStageGate.firstBlockingRule(
                SpellStageGate.MOD_IRONS, caster, level, List.of(normalized));
    }
}

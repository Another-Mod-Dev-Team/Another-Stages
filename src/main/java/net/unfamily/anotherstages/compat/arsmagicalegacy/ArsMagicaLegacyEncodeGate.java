package net.unfamily.anotherstages.compat.arsmagicalegacy;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.spell.SpellStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import at.minecraftschurli.mods.arsmagicalegacy.api.constants.AMRegistries;

/**
 * AML encode-axis gates (26.1.2, {@code block_encoding}): Occulus skill learn and
 * Inscription Table spell creation. Skill ids and spell-part registry ids share the
 * same path ({@code arsmagicalegacy:dig} is both), so one id list serves both gates.
 * Pure statics used by the packet mixins; server-side authoritative, fail-closed.
 */
public final class ArsMagicaLegacyEncodeGate {
    private ArsMagicaLegacyEncodeGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsMagicaLegacy();
    }

    /**
     * Occulus: {@code true} when the skill unlocks a stage-locked spell part. Any skill
     * whose registry id matches a locked part id (same namespace/path convention) is refused.
     */
    public static boolean learnBlocked(@Nullable Holder<?> skill, @Nullable ServerPlayer player) {
        if (!enabled() || skill == null || player == null) {
            return false;
        }
        if (player.level() == null || player.level().isClientSide()) {
            return false;
        }
        var key = keyOf(skill);
        if (key == null) {
            return false;
        }
        return net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlocked(
                SpellStageGate.MOD_AML, player, player.level(), List.of(key.toString()));
    }

    /** Client variant for the Occulus overlay (no feedback delivery). */
    public static boolean learnBlockedClient(@Nullable Holder<?> skill) {
        if (!enabled() || skill == null) {
            return false;
        }
        var key = keyOf(skill);
        if (key == null) {
            return false;
        }
        return net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlockedFor(
                SpellStageGate.MOD_AML, null, null, List.of(key.toString()));
    }

    /** Client variant keyed by raw skill (Occulus renderer has no holder at draw time). */
    public static boolean learnBlockedSkillClient(@Nullable at.minecraftschurli.mods.arsmagicalegacy.api.magic.Skill skill) {
        if (!enabled() || skill == null) {
            return false;
        }
        var key = skillKeyOf(skill);
        if (key == null) {
            return false;
        }
        return net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlockedFor(
                SpellStageGate.MOD_AML, null, null, List.of(key.toString()));
    }

    @Nullable
    private static net.minecraft.resources.Identifier skillKeyOf(
            at.minecraftschurli.mods.arsmagicalegacy.api.magic.Skill skill) {
        try {
            var skills = AMRegistries.skills(true);
            return skills.getKey(skill);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static net.minecraft.resources.Identifier keyOf(Holder<?> holder) {
        try {
            // AML skill/part holders are registry holders; unwrap the registry key.
            java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> key = holder.unwrapKey();
            if (key.isEmpty()) {
                return null;
            }
            return key.get().identifier();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Feedback for the server-side refusal (uses the rule message or the AS default). */
    public static Component refusalMessage(@Nullable ServerPlayer player) {
        // Delivery already happened via isEncodeBlocked (rule MessageSpec). This only
        // provides the packet-cancel text when the caller needs one explicitly.
        return Component.translatable("message.another_stages.spell_locked");
    }
}

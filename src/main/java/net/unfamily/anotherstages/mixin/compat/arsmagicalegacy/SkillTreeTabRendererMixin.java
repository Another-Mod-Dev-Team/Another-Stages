package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.magic.Skill;
import at.minecraftschurli.mods.arsmagicalegacy.client.gui.occulus.SkillTreeTabRenderer;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyEncodeGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * AML Occulus (client presentation): skills locked on the encode axis render tinted
 * toward gray. The redirect wraps {@code getColorForSkill} (cost-point color or the
 * 0xCCCCCC default, | alpha) so locked skills blend toward gray while unlocked ones
 * keep their vanilla color. Click refusal stays server-side ({@code LearnSkillPacketMixin}).
 */
@Pseudo
@Mixin(value = SkillTreeTabRenderer.class, remap = false)
public abstract class SkillTreeTabRendererMixin {

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lat/minecraftschurli/mods/arsmagicalegacy/client/gui/occulus/SkillTreeTabRenderer;getColorForSkill(Lat/minecraftschurli/mods/arsmagicalegacy/api/magic/Skill;)I",
                    remap = false
            ),
            remap = false
    )
    private static int anotherStages$colorForSkill(Skill skill) {
        // Replicate the vanilla computation, then tint when locked.
        int base = 0xCCCCCC;
        try {
            base = skill.cost()
                    .map(cost -> cost.value().color())
                    .orElse(0xCCCCCC) | 0xFF000000;
        } catch (Throwable ignored) {
            base = 0xFFCCCCCC;
        }
        if (ArsMagicaLegacyEncodeGate.learnBlockedSkillClient(skill)) {
            int r = (base >> 16) & 0xFF;
            int g = (base >> 8) & 0xFF;
            int b = base & 0xFF;
            // Blend 60% toward gray for a clearly desaturated look.
            r = (r * 2 + 0x99) / 3;
            g = (g * 2 + 0x99) / 3;
            b = (b * 2 + 0x99) / 3;
            return (0xFF << 24) | (r << 16) | (g << 8) | b;
        }
        return base;
    }
}

package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionInput;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipeMatcher;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Infusion start already treats {@code Match.locked()} as "do not craft"
 * (research gate). Reuse that path for stage locks.
 */
@Pseudo
@Mixin(value = InfusionRecipeMatcher.class, remap = false)
public abstract class InfusionRecipeMatcherMixin {
    @WrapMethod(method = "find", remap = false)
    private static InfusionRecipeMatcher.Match anotherStages$gateFind(
            ServerLevel level, Player player, InfusionInput input, Operation<InfusionRecipeMatcher.Match> original) {
        InfusionRecipeMatcher.Match match = original.call(level, player, input);
        if (match != null
                && match.holder() != null
                && ThaumaturgeStageGate.blockedHolder(match.holder(), null, level, player)) {
            return new InfusionRecipeMatcher.Match(match.holder(), true);
        }
        return match;
    }
}

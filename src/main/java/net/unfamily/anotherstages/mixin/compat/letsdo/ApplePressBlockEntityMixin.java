package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.satisfy.vinery.core.block.entity.ApplePressBlockEntity;
import net.satisfy.vinery.core.recipe.ApplePressFermentingRecipe;
import net.satisfy.vinery.core.recipe.ApplePressMashingRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Apple Press: locked mashing / fermenting does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = ApplePressBlockEntity.class, remap = false)
public abstract class ApplePressBlockEntityMixin {
    @Inject(method = "canProcessMashing", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateMash(
            ApplePressBlockEntity press, ApplePressMashingRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (LetsDoStageGate.bareBlocked(recipe, press)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canProcessFermenting", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateFerment(
            ApplePressBlockEntity press, ApplePressFermentingRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (LetsDoStageGate.bareBlocked(recipe, press)) {
            cir.setReturnValue(false);
        }
    }
}

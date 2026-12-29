package net.unfamily.anotherstages.mixin.compat.arstechnica;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zeroregard.ars_technica.helpers.MixingRecipeHelpers;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Fuse / mix glyphs resolve Create mixing recipes here. */
@Pseudo
@Mixin(value = MixingRecipeHelpers.class, remap = false)
public abstract class MixingRecipeHelpersMixin {
    @ModifyReturnValue(method = "getMixingRecipe", at = @At("RETURN"), remap = false)
    private static Optional<MixingRecipeHelpers.MixingRecipeResult> anotherStages$gate(
            Optional<MixingRecipeHelpers.MixingRecipeResult> found) {
        if (found.isPresent() && ArsTechnicaStageGate.recipeBlocked(found.get().recipe)) {
            return Optional.empty();
        }
        return found;
    }
}

package net.unfamily.anotherstages.mixin.compat.arstechnica;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.zeroregard.ars_technica.helpers.RecipeHelpers;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Ars Technica glyphs look up Create recipes here, not through Create machines.
 * A locked lookup resolves as unmatched so the spell conversion does not start.
 */
@Pseudo
@Mixin(value = RecipeHelpers.class, remap = false)
public abstract class RecipeHelpersMixin {
    @ModifyReturnValue(method = "getPressingRecipeForItemStack", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<PressingRecipe>> anotherStages$press(
            Optional<RecipeHolder<PressingRecipe>> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "findCompactingMatch", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHelpers.CompactingMatch> anotherStages$compact(
            Optional<RecipeHelpers.CompactingMatch> found) {
        if (found.isPresent() && ArsTechnicaStageGate.holderBlocked(found.get().recipe())) {
            return Optional.empty();
        }
        return found;
    }

    @ModifyReturnValue(method = "getCrushingRecipeForItemStack", at = @At("RETURN"), remap = false)
    private static Optional<AbstractCrushingRecipe> anotherStages$crush(Optional<AbstractCrushingRecipe> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getSplashingRecipeForItemStack", at = @At("RETURN"), remap = false)
    private static Optional<SplashingRecipe> anotherStages$splash(Optional<SplashingRecipe> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getHauntingRecipeForItemStack", at = @At("RETURN"), remap = false)
    private static Optional<HauntingRecipe> anotherStages$haunt(Optional<HauntingRecipe> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getItemApplicationRecipeForItemStack", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<Recipe<RecipeInput>>> anotherStages$applyAny(
            Optional<RecipeHolder<Recipe<RecipeInput>>> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getItemApplicationRecipe", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<ManualApplicationRecipe>> anotherStages$apply(
            Optional<RecipeHolder<ManualApplicationRecipe>> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getDeployingRecipe", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<DeployerApplicationRecipe>> anotherStages$deploy(
            Optional<RecipeHolder<DeployerApplicationRecipe>> found) {
        return cast(ArsTechnicaStageGate.gateOptional(found));
    }

    @ModifyReturnValue(method = "getSequencedAssemblyRecipe", at = @At("RETURN"), remap = false)
    private static Optional<? extends RecipeHolder<? extends ProcessingRecipe<?, ?>>> anotherStages$sequence(
            Optional<? extends RecipeHolder<? extends ProcessingRecipe<?, ?>>> found) {
        if (found.isPresent() && ArsTechnicaStageGate.holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<T> cast(Optional<?> found) {
        return (Optional<T>) found;
    }
}

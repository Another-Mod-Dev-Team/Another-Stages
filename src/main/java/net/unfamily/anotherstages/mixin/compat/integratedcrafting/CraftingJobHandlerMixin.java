package net.unfamily.anotherstages.mixin.compat.integratedcrafting;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.integratedcrafting.IntegratedCraftingStageGate;
import org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeDefinition;
import org.cyclops.commoncapabilities.api.ingredient.IMixedIngredients;
import org.cyclops.integratedcrafting.api.crafting.CraftingJob;
import org.cyclops.integratedcrafting.core.CraftingJobHandler;
import org.cyclops.integrateddynamics.api.network.INetwork;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Integrated Crafting: do not insert or override-craft a stage-locked recipe.
 * {@code insertCrafting} is the choke point for Crafting Table / Stonecutter / Smithing /
 * Brewing Stand overrides and for inserting into adjacent machines.
 * Returning {@code false} leaves the job pending (UI may show invalid inputs) and retries later.
 */
@Pseudo
@Mixin(value = CraftingJobHandler.class, remap = false)
public abstract class CraftingJobHandlerMixin {
    @WrapMethod(method = "insertCrafting", remap = false)
    private boolean anotherStages$gateInsertCrafting(
            PartPos partPos,
            IMixedIngredients ingredients,
            IRecipeDefinition recipe,
            CraftingJob job,
            INetwork network,
            int channel,
            boolean simulate,
            Operation<Boolean> original) {
        if (IntegratedCraftingStageGate.isBlockedJob(recipe, job, partPos)) {
            return false;
        }
        return original.call(partPos, ingredients, recipe, job, network, channel, simulate);
    }
}

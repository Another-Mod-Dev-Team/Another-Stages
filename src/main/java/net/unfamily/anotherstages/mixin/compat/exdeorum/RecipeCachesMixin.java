package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import thedarkcolour.exdeorum.recipe.RecipeCaches;
import thedarkcolour.exdeorum.recipe.barrel.BarrelCompostRecipe;
import thedarkcolour.exdeorum.recipe.barrel.BarrelFluidMixingRecipe;
import thedarkcolour.exdeorum.recipe.barrel.BarrelMixingRecipe;
import thedarkcolour.exdeorum.recipe.barrel.FluidTransformationRecipe;
import thedarkcolour.exdeorum.recipe.crucible.CrucibleRecipe;
import thedarkcolour.exdeorum.recipe.hammer.CompressedHammerRecipe;
import thedarkcolour.exdeorum.recipe.hammer.HammerRecipe;
import thedarkcolour.exdeorum.recipe.sieve.CompressedSieveRecipe;
import thedarkcolour.exdeorum.recipe.sieve.SieveRecipe;

import java.util.List;

/** Filter stage-locked Ex Deorum recipes when a machine or player context is bound. */
@Pseudo
@Mixin(value = RecipeCaches.class, remap = false)
public abstract class RecipeCachesMixin {
    @WrapMethod(method = "getSieveRecipes", remap = false)
    private List<SieveRecipe> anotherStages$sieve(
            Item mesh, ItemStack input, Operation<List<SieveRecipe>> original) {
        return ExDeorumStageGate.filterList(original.call(mesh, input), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getCompressedSieveRecipes", remap = false)
    private List<CompressedSieveRecipe> anotherStages$compressedSieve(
            Item mesh, ItemStack input, Operation<List<CompressedSieveRecipe>> original) {
        return ExDeorumStageGate.filterList(original.call(mesh, input), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getLavaCrucibleRecipe", remap = false)
    private CrucibleRecipe anotherStages$lava(ItemStack stack, Operation<CrucibleRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(stack), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getWaterCrucibleRecipe", remap = false)
    private CrucibleRecipe anotherStages$water(ItemStack stack, Operation<CrucibleRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(stack), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getBarrelCompostRecipe", remap = false)
    private BarrelCompostRecipe anotherStages$compost(ItemStack stack, Operation<BarrelCompostRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(stack), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getHammerRecipe", remap = false)
    private HammerRecipe anotherStages$hammer(Item item, Operation<HammerRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(item), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getCompressedHammerRecipe", remap = false)
    private CompressedHammerRecipe anotherStages$compressedHammer(
            Item item, Operation<CompressedHammerRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(item), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getBarrelMixingRecipe", remap = false)
    private BarrelMixingRecipe anotherStages$mixing(
            RecipeManager manager, ItemStack stack, FluidStack fluid, Operation<BarrelMixingRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(manager, stack, fluid), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getFluidMixingRecipe", remap = false)
    private BarrelFluidMixingRecipe anotherStages$fluidMixing(
            FluidStack stack, Fluid fluid, Operation<BarrelFluidMixingRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(stack, fluid), ExDeorumStageGate.contextLevel());
    }

    @WrapMethod(method = "getFluidTransformationRecipe", remap = false)
    private FluidTransformationRecipe anotherStages$transform(
            Fluid fluid, BlockState state, Operation<FluidTransformationRecipe> original) {
        return ExDeorumStageGate.filterOne(original.call(fluid, state), ExDeorumStageGate.contextLevel());
    }
}


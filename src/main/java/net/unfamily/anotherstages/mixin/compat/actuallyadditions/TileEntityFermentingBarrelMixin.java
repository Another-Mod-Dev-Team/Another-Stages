package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.ellpeck.actuallyadditions.mod.crafting.FermentingRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityFermentingBarrel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/** Fermenting Barrel: a locked fermenting recipe resolves as unmatched. */
@Pseudo
@Mixin(value = TileEntityFermentingBarrel.class, remap = false)
public abstract class TileEntityFermentingBarrelMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityFermentingBarrel be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityFermentingBarrel be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @ModifyReturnValue(method = "getRecipeForInput", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<FermentingRecipe>> anotherStages$gate(
            Optional<RecipeHolder<FermentingRecipe>> found, FluidStack stack) {
        if (found.isPresent() && ActuallyAdditionsStageGate.holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }
}

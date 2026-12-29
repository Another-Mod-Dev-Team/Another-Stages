package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.ellpeck.actuallyadditions.mod.crafting.PressingRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityCanolaPress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/** Canola Press: a locked pressing recipe resolves as unmatched. */
@Pseudo
@Mixin(value = TileEntityCanolaPress.class, remap = false)
public abstract class TileEntityCanolaPressMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityCanolaPress be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityCanolaPress be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @ModifyReturnValue(method = "getRecipeForInput", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<PressingRecipe>> anotherStages$gate(
            Optional<RecipeHolder<PressingRecipe>> found, ItemStack stack) {
        if (found.isPresent() && ActuallyAdditionsStageGate.holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }
}

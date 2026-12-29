package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.ellpeck.actuallyadditions.mod.crafting.CrushingRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityCrusher;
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

/** Crusher: a locked crushing recipe resolves as unmatched. Insert stays allowed. */
@Pseudo
@Mixin(value = TileEntityCrusher.class, remap = false)
public abstract class TileEntityCrusherMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityCrusher be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityCrusher be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @ModifyReturnValue(method = "getRecipeForInput", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<CrushingRecipe>> anotherStages$gate(
            Optional<RecipeHolder<CrushingRecipe>> found, ItemStack stack) {
        if (found.isPresent() && ActuallyAdditionsStageGate.holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }
}

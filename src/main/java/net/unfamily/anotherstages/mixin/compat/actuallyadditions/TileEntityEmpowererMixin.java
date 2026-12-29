package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.ellpeck.actuallyadditions.mod.crafting.EmpowererRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityEmpowerer;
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

/** Empowerer: a locked empowering recipe resolves as unmatched. */
@Pseudo
@Mixin(value = TileEntityEmpowerer.class, remap = false)
public abstract class TileEntityEmpowererMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityEmpowerer be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityEmpowerer be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @ModifyReturnValue(method = "findMatchingRecipe", at = @At("RETURN"), remap = false)
    private static RecipeHolder<EmpowererRecipe> anotherStages$gateFind(
            RecipeHolder<EmpowererRecipe> found,
            ItemStack input,
            ItemStack a,
            ItemStack b,
            ItemStack c,
            ItemStack d) {
        return ActuallyAdditionsStageGate.gateHolder(found);
    }

    @ModifyReturnValue(method = "getCurrentRecipe", at = @At("RETURN"), remap = false)
    private RecipeHolder<EmpowererRecipe> anotherStages$gateCurrent(RecipeHolder<EmpowererRecipe> found) {
        return ActuallyAdditionsStageGate.holderBlocked(found, (BlockEntity) (Object) this) ? null : found;
    }
}

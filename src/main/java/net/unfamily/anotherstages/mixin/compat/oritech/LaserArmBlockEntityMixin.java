package net.unfamily.anotherstages.mixin.compat.oritech;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.oritech.OritechStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rearth.oritech.block.entity.interaction.LaserArmBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;

/** Laser: skip block break when the laser recipe is stage-locked. */
@Pseudo
@Mixin(value = LaserArmBlockEntity.class, remap = false)
public abstract class LaserArmBlockEntityMixin {
    @Inject(method = "finishBlockBreaking", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateLaser(BlockPos target, BlockState state, CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        RecipeHolder<OritechRecipe> holder = LaserArmBlockEntity.tryGetRecipeOfBlock(state, level);
        if (OritechStageGate.holderBlocked(holder, be, level)) {
            ci.cancel();
        }
    }
}

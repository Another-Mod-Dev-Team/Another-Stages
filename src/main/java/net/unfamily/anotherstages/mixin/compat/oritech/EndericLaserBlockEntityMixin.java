package net.unfamily.anotherstages.mixin.compat.oritech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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
import rearth.oritech.block.entity.interaction.EndericLaserBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;

/** Laser: skip block break when the laser recipe is stage-locked. */
@Pseudo
@Mixin(value = EndericLaserBlockEntity.class, remap = false)
public abstract class EndericLaserBlockEntityMixin {
    @Inject(method = "finishBlockBreaking", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateLaser(BlockPos target, BlockState state, CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        Level level = be.getLevel();
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        RecipeHolder<OritechRecipe> holder = EndericLaserBlockEntity.tryGetRecipeOfBlock(state, server);
        if (OritechStageGate.holderBlocked(holder, be, server)) {
            ci.cancel();
        }
    }
}

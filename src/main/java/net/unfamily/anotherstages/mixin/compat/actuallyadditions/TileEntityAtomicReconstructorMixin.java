package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import de.ellpeck.actuallyadditions.mod.tile.TileEntityAtomicReconstructor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the Atomic Reconstructor while laser / color lenses resolve recipes. */
@Pseudo
@Mixin(value = TileEntityAtomicReconstructor.class, remap = false)
public abstract class TileEntityAtomicReconstructorMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityAtomicReconstructor be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityAtomicReconstructor be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @Inject(method = "activateOnPulse", at = @At("HEAD"), remap = false)
    private void anotherStages$pushPulse(CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) (Object) this);
    }

    @Inject(method = "activateOnPulse", at = @At("RETURN"), remap = false)
    private void anotherStages$popPulse(CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }
}

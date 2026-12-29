package net.unfamily.anotherstages.mixin.compat.botania;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.common.block.block_entity.TerrestrialAgglomerationPlateBlockEntity;

/** Bind the Terra Plate during recipe matching. */
@Pseudo
@Mixin(value = TerrestrialAgglomerationPlateBlockEntity.class, remap = false)
public abstract class TerrestrialAgglomerationPlateBlockEntityMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TerrestrialAgglomerationPlateBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TerrestrialAgglomerationPlateBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.pop();
    }
}

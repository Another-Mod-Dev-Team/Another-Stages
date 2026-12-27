package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import thedarkcolour.exdeorum.blockentity.BarrelBlockEntity;

/** Bind the barrel while ticking so compost / mixing / transform lookups apply stage locks. */
@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.BarrelBlockEntity$Ticker", remap = false)
public abstract class BarrelTickerMixin {
    @WrapMethod(
            method =
                    "tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lthedarkcolour/exdeorum/blockentity/BarrelBlockEntity;)V",
            remap = false)
    private void anotherStages$gateTick(
            Level level, BlockPos pos, BlockState state, BarrelBlockEntity barrel, Operation<Void> original) {
        ExDeorumStageGate.pushMachine(barrel);
        try {
            original.call(level, pos, state, barrel);
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }
}

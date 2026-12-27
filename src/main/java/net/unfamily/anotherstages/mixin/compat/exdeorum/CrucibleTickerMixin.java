package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import thedarkcolour.exdeorum.blockentity.AbstractCrucibleBlockEntity;

/** Bind the crucible while ticking so melt lookups apply stage locks. */
@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.AbstractCrucibleBlockEntity$Ticker", remap = false)
public abstract class CrucibleTickerMixin {
    @WrapMethod(
            method =
                    "tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lthedarkcolour/exdeorum/blockentity/AbstractCrucibleBlockEntity;)V",
            remap = false)
    private void anotherStages$gateTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AbstractCrucibleBlockEntity crucible,
            Operation<Void> original) {
        ExDeorumStageGate.pushMachine(crucible);
        try {
            original.call(level, pos, state, crucible);
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }
}

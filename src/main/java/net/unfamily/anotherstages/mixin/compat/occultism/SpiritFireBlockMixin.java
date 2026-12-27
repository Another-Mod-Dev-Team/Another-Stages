package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.block.SpiritFireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spirit Fire conversion: a locked recipe leaves the item entity unchanged. */
@Pseudo
@Mixin(value = SpiritFireBlock.class, remap = false)
public abstract class SpiritFireBlockMixin {
    @Inject(
            method = "entityInside(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/InsideBlockEffectApplier;Z)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateConvert(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier applier,
            boolean isPrecise,
            CallbackInfo ci) {
        if (entity instanceof ItemEntity item && OccultismStageGate.spiritFireBlocked(item, level)) {
            ci.cancel();
        }
    }
}

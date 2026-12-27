package net.unfamily.anotherstages.mixin.compat.farmersdelight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;

/**
 * Skillet cooking uses {@code minecraft:campfire_cooking} ids.
 * {@code addItemToCook} still matches so insert stays allowed; this tick skip
 * prevents the cook from starting or advancing while locked.
 */
@Pseudo
@Mixin(value = SkilletBlockEntity.class, remap = false)
public abstract class SkilletBlockEntityMixin {
    @Inject(
            method =
                    "cookingTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lvectorwing/farmersdelight/common/block/entity/SkilletBlockEntity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void anotherStages$gateCookingTick(
            Level level, BlockPos pos, BlockState state, SkilletBlockEntity skillet, CallbackInfo ci) {
        if (FarmersDelightStageGate.skilletCookBlocked(level, pos, state, skillet)) {
            ci.cancel();
        }
    }
}

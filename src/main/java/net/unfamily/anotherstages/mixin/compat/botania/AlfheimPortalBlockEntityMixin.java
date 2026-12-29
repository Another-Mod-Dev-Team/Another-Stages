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
import velrondevs.botania.common.block.block_entity.AlfheimPortalBlockEntity;

/** Bind the Alfheim portal during elven trade matching. */
@Pseudo
@Mixin(value = AlfheimPortalBlockEntity.class, remap = false)
public abstract class AlfheimPortalBlockEntityMixin {
    @Inject(method = "commonTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, AlfheimPortalBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) be);
    }

    @Inject(method = "commonTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, AlfheimPortalBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.pop();
    }
}

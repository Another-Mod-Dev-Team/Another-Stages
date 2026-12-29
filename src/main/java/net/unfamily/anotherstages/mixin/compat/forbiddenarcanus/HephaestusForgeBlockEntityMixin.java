package net.unfamily.anotherstages.mixin.compat.forbiddenarcanus;

import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ritual start is player-interactive: a locked Hephaestus ritual does not start. */
@Pseudo
@Mixin(value = HephaestusForgeBlockEntity.class, remap = false)
public abstract class HephaestusForgeBlockEntityMixin {
    @Inject(
            method = "startRitual",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateStart(
            ServerLevel level, ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
        HephaestusForgeBlockEntity forge = (HephaestusForgeBlockEntity) (Object) this;
        Holder<?> ritual = forge.getSharedData().getValidRitual().orElse(null);
        if (ForbiddenArcanusStageGate.ritualBlockedForPlayer(ritual, player, ((BlockEntity) (Object) this).getLevel())) {
            cir.setReturnValue(false);
        }
    }
}

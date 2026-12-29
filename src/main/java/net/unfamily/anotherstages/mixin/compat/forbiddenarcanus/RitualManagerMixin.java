package net.unfamily.anotherstages.mixin.compat.forbiddenarcanus;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesStorage;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.RitualManager;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Ritual start is player-interactive: a locked Hephaestus ritual does not start. */
@Pseudo
@Mixin(value = RitualManager.class, remap = false)
public abstract class RitualManagerMixin {
    @Shadow
    public abstract Optional<Holder<com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual>> getValidRitual();

    @Inject(method = "startRitual", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateStart(
            ServerPlayer player, EssencesStorage essences, CallbackInfoReturnable<Boolean> cir) {
        Holder<?> ritual = getValidRitual().orElse(null);
        if (ForbiddenArcanusStageGate.ritualBlockedForPlayer(ritual, player, player.level())) {
            cir.setReturnValue(false);
        }
    }
}

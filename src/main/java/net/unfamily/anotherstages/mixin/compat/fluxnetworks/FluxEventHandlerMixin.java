package net.unfamily.anotherstages.mixin.compat.fluxnetworks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.unfamily.anotherstages.compat.fluxnetworks.FluxStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Flux Networks in-world flux dust recipe (obsidian bonk with redstone ItemEntity
 * below and bedrock / flux block two below): cancelled when the synthetic
 * {@code fluxnetworks:flux_dust} id is stage-locked for the clicking player.
 * The obsidian / redstone / base blocks stay in place, so granting the stage unlocks
 * the very next left click with no re-setup.
 * <p>
 * The Flux Networks crafting recipes (flux dust -> blocks / configurator, storage
 * upgrade, config wipe) are vanilla shaped / shapeless crafts and already inherit the
 * vanilla crafting lock — no mixin needed for those.
 */
@Pseudo
@Mixin(value = sonar.fluxnetworks.register.EventHandler.class, remap = false)
public abstract class FluxEventHandlerMixin {
    @Inject(
            method =
                    "onPlayerInteract(Lnet/neoforged/neoforge/event/entity/player/PlayerInteractEvent$LeftClickBlock;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void anotherStages$gateDustBonk(PlayerInteractEvent.LeftClickBlock event, CallbackInfo ci) {
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        if (FluxStageGate.isDustConversionBlocked(player, event.getLevel(), pos)) {
            ci.cancel();
        }
    }
}

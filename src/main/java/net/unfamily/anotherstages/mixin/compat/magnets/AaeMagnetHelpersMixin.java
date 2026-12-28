package net.unfamily.anotherstages.mixin.compat.magnets;

import appeng.api.stacks.GenericStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * AdvancedAE Quantum Armor magnet card: the magnet upgrade consults
 * {@code MagnetHelpers.validEntities} as its per-entity filter; accepted items are
 * then teleported to the player ({@code playerTouch} + {@code setPos}). Returning
 * {@code false} for blocked items excludes them from the filter result, so they are
 * neither pulled nor teleported.
 */
@Mixin(value = net.pedroksl.advanced_ae.common.helpers.MagnetHelpers.class, remap = false)
public abstract class AaeMagnetHelpersMixin {

    @Inject(
            method = "validEntities(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/entity/player/Player;Ljava/util/List;Z)Z",
            at = @At("HEAD"),
            cancellable = true)
    private static void anotherStages$blockValid(ItemEntity item, Player player,
            List<GenericStack> filter, boolean blacklist, CallbackInfoReturnable<Boolean> cir) {
        if (MagnetStageGate.isMagnetAttractionBlocked(player, item)) {
            cir.setReturnValue(false);
        }
    }
}

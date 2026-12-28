package net.unfamily.anotherstages.mixin.compat.magnets;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.upgrades.magnet.MagnetUpgradeWrapper;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sophisticated Backpacks / Storage Magnet Upgrade: {@code pickupItems} iterates the
 * area and calls {@code tryToInsertItem}, which inserts directly into the backpack
 * storage — it never fires {@link net.neoforged.neoforge.event.entity.item.ItemEntityPickupEvent}
 * nor vanilla {@code playerTouch}, so the pickup gate alone cannot protect stage-locked
 * items. Returning {@code false} keeps the entity untouched (caller treats it as
 * "not inserted" and leaves it in the world).
 */
@Mixin(value = MagnetUpgradeWrapper.class, remap = false)
public abstract class MagnetUpgradeWrapperMixin {

    @Inject(
            method = "tryToInsertItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/item/ItemEntity;)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void anotherStages$blockInsert(Player player, ItemEntity itemEntity, CallbackInfoReturnable<Boolean> cir) {
        if (MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity)) {
            cir.setReturnValue(false);
        }
    }
}

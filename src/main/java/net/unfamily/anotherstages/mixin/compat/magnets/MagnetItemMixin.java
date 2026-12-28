package net.unfamily.anotherstages.mixin.compat.magnets;

import com.supermartijn642.simplemagnets.MagnetItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Simple Magnets: {@code MagnetItem} scans ItemEntities around the holder each tick
 * ({@code inventoryUpdate}), stores them via the static {@code claim} map, and
 * {@code resolveClaims} (ServerTickEvent.Post) teleports them onto the player where
 * vanilla pickup runs. Cancelling the claim leaves stage-locked items in the world
 * instead of glueing them to the player (vanilla pickup stays blocked by can_pickup).
 */
@Mixin(value = MagnetItem.class, remap = false)
public abstract class MagnetItemMixin {

    @Inject(
            method = "claim(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private static void anotherStages$blockClaim(Entity target, Entity holder, CallbackInfo ci) {
        if (target instanceof ItemEntity itemEntity && holder instanceof Player player
                && MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity)) {
            ci.cancel();
        }
    }
}

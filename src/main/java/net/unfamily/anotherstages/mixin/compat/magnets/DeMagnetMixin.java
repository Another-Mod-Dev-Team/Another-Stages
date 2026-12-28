package net.unfamily.anotherstages.mixin.compat.magnets;

import com.brandon3055.draconicevolution.items.tools.Magnet;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Draconic Evolution Magnet: {@code updateMagnet(ItemStack, Entity)} scans ItemEntities
 * in range every 10 ticks plus a narrow 5-block follow-up scan (three
 * {@code getEntitiesOfClass(ItemEntity.class, ...)} calls); matched entities are
 * teleported under the player ({@code setDeltaMovement(0)} + {@code setPos}) where
 * vanilla pickup applies. Filtering the scan results keeps stage-locked items in the
 * world (no teleport, no magnet drag animation).
 */
@Mixin(value = Magnet.class, remap = false)
public abstract class DeMagnetMixin {

    @ModifyExpressionValue(
            method = "updateMagnet",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;",
                    remap = true),
            allow = 3)
    private List<ItemEntity> anotherStages$filterBlocked(List<ItemEntity> entities,
            @Local(argsOnly = true) Entity holder) {
        if (!(holder instanceof Player player)) {
            return entities;
        }
        entities.removeIf(itemEntity -> MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity));
        return entities;
    }
}

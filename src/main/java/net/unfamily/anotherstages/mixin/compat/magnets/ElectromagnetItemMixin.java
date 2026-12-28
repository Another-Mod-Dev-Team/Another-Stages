package net.unfamily.anotherstages.mixin.compat.magnets;

import com.enderio.enderio.content.tools.ElectromagnetItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Ender IO Electromagnet: {@code onTickWhenActive(Player player, ...)} scans a small
 * AABB every tick with {@code level.getEntities(player, bounds, this::isMagnetable)}
 * and pulls the returned entities toward the player ({@code AttractionUtil.moveToPos})
 * until they touch the player (where the vanilla pickup gate applies). Filtering the
 * scan result prevents the attraction phase for stage-locked items: they stay in place.
 */
@Mixin(value = ElectromagnetItem.class, remap = false)
public abstract class ElectromagnetItemMixin {

    @ModifyExpressionValue(
            method = "onTickWhenActive",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
                    remap = true))
    private List<? extends Entity> anotherStages$filterBlocked(List<? extends Entity> entities,
            @Local(argsOnly = true, ordinal = 0) Player player) {
        entities.removeIf(entity -> entity instanceof ItemEntity itemEntity
                && MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity));
        return entities;
    }
}

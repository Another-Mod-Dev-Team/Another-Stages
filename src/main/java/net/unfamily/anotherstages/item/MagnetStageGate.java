package net.unfamily.anotherstages.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import javax.annotation.Nullable;

/**
 * Central server-side gate for magnet-style item attraction (magnet items, magnet upgrades,
 * magnet mob effects and similar). Silent: magnets attract passively, so blocking is quiet
 * — locked ItemEntities simply stay in the world where they were dropped.
 */
public final class MagnetStageGate {
    private MagnetStageGate() {}

    /**
     * True when a {@code block_magnets} rule is active for {@code holder} and the attracted
     * ItemEntity must not be pulled / vacuumed / teleported toward the player.
     */
    public static boolean isMagnetAttractionBlocked(@Nullable Player holder, @Nullable ItemEntity itemEntity) {
        if (holder == null || itemEntity == null || holder.level().isClientSide()) return false;
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) return false;
        return isItemMagnetBlocked(holder, stack.getItem());
    }

    /**
     * Item-level variant for scan filters that check candidate items before an ItemEntity exists.
     */
    public static boolean isItemMagnetBlocked(@Nullable Player holder, @Nullable Item item) {
        if (holder == null || item == null || holder.level().isClientSide()) return false;
        return StageItemHandler.findMagnetBlockingRule(holder, holder.level(), item) != null;
    }
}

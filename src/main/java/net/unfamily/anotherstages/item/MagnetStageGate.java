package net.unfamily.anotherstages.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Central gate for magnet-style item attraction (server side only).
 *
 * <p>Magnet mods must not attract, teleport or vacuum ItemEntities whose item is
 * denied by an active stage_item rule with {@code block_magnets: true} for the
 * attracting player. Vanilla walk-over pickup is handled separately by
 * {@code StageItemEvents.onItemPickup} (can_pickup), which stays authoritative.</p>
 *
 * <p>Compatibility mixins call {@link #isMagnetAttractionBlocked(Player, ItemEntity)}
 * from their mod-specific interception points (claim/insert/filter). All checks are
 * silent: no action-bar feedback, since attraction happens passively and constantly.</p>
 */
public final class MagnetStageGate {
    private MagnetStageGate() {
    }

    /**
     * {@code true} when the given ItemEntity must not be magnet-attracted by the given
     * player (an active rule with {@code block_magnets: true} covers its item).
     * Always {@code false} on the client side or when arguments are missing/empty.
     */
    public static boolean isMagnetAttractionBlocked(@Nullable Player holder, @Nullable ItemEntity itemEntity) {
        if (holder == null || itemEntity == null || holder.level().isClientSide()) {
            return false;
        }
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return false;
        }
        return isItemMagnetBlocked(holder, stack.getItem());
    }

    /**
     * Item-based overload for scan-filter interception points where only the
     * attracted {@link Item} and the attracting player are known.
     */
    public static boolean isItemMagnetBlocked(@Nullable Player holder, @Nullable Item item) {
        if (holder == null || item == null || holder.level().isClientSide()) {
            return false;
        }
        return StageItemHandler.findMagnetBlockingRule(holder, holder.level(), item) != null;
    }
}

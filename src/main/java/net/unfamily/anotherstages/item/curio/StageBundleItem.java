package net.unfamily.anotherstages.item.curio;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;

/**
 * Stage Bundle (26.1.2): a curio storage item (any curio slot, {@code curios:any} tag) that can
 * hold stage-locked items in an <b>unbounded</b> internal list. No GUI, no slot limit.
 * Right-click releases every stored item that is no longer stage-blocked for the player
 * (inventory first, drop when full). Items still locked remain inside.
 *
 * <p>Does not implement {@code ICurioItem}: Curios is optional and the {@code curios:any}
 * tag is enough for slot validity.</p>
 *
 * <p>Client overlay: {@code bundle_has_releasable} item property + model override switches to
 * {@code stage_bundle_full} (layer1 overlay texture) when at least one stored item is releasable.</p>
 */
public class StageBundleItem extends Item {

    public StageBundleItem(Properties properties) {
        super(properties);
    }

    /** Right-click release scan: give back items unlocked for this player. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!AsConfig.itemBundleEnabled()) {
            return InteractionResult.PASS;
        }
        ItemStack bundleStack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            releaseUnlockedItems(serverPlayer, bundleStack);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.another_stages.stage_bundle.tooltip.release")
                .withStyle(ChatFormatting.GRAY));
    }

    /**
     * Release scan: for every stored stack, if the item is no longer stage-blocked for the
     * player (and no active rule redirects it to the bundle again), give it back to the
     * inventory (dropped when full). Items still locked stay inside.
     */
    private static void releaseUnlockedItems(net.minecraft.server.level.ServerPlayer player, ItemStack bundleStack) {
        StageBundleStorage storage = getStorage(bundleStack);
        if (storage.isEmpty()) {
            player.sendSystemMessage(Component.translatable(
                    "message.another_stages.bundle_released_none"), true);
            return;
        }
        java.util.List<ItemStack> contents = storage.asList();
        boolean changed = false;
        boolean anyReleased = false;
        Iterator<ItemStack> it = contents.iterator();
        while (it.hasNext()) {
            ItemStack stored = it.next();
            if (!isReleasable(player, stored)) {
                continue;
            }
            ItemStack toGive = stored.copy();
            player.getInventory().add(toGive);
            if (!toGive.isEmpty()) {
                player.drop(toGive, false);
            }
            it.remove();
            changed = true;
            anyReleased = true;
        }
        if (changed) {
            // of() is bound to the live stack; fromList() is a detached snapshot and would not persist.
            getStorage(bundleStack).replaceContents(contents);
        }
        if (anyReleased) {
            player.sendSystemMessage(Component.translatable(
                    "message.another_stages.bundle_released"), true);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.BUNDLE_REMOVE_ONE,
                    SoundSource.PLAYERS, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }
    }

    /**
     * An item is releasable when no active stage_item rule still pickup-locks it and no
     * active rule with {@code bundle_pickup: true} would immediately re-capture it.
     */
    public static boolean isReleasable(Player player, ItemStack stored) {
        if (player == null || stored == null || stored.isEmpty()) {
            return false;
        }
        var rules = net.unfamily.anotherstages.item.StageItemHandler
                .findActiveRules(player, player.level(), stored.getItem());
        for (var rule : rules) {
            if (!rule.canPickup || rule.bundlePickup()) {
                return false;
            }
        }
        return true;
    }

    /**
     * True when at least one stored item is releasable right now (drives the client overlay).
     */
    public static boolean hasReleasableItems(ItemStack bundleStack, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        StageBundleStorage storage = getStorage(bundleStack);
        if (storage.isEmpty()) {
            return false;
        }
        for (ItemStack stored : storage.asList()) {
            if (isReleasable(player, stored)) {
                return true;
            }
        }
        return false;
    }

    // ===== Storage access =====

    /** Gets the stack-backed storage view for this bundle stack (live component-backed). */
    public static StageBundleStorage getStorage(ItemStack stack) {
        return StageBundleStorage.of(stack);
    }

    /** Writes storage back onto the stack (mutates the given stack in place). */
    public static void setStorage(ItemStack stack, StageBundleStorage storage) {
        storage.saveToStack();
    }

    /** Finds the first equipped bundle for a living entity (server + client safe). */
    public static @Nullable ItemStack findEquippedBundle(LivingEntity entity) {
        ItemStack equipped = AsCurios.findEquippedBundle(entity);
        return equipped.isEmpty() ? ItemStack.EMPTY : equipped;
    }

    /**
     * Tries to insert a stack into an equipped bundle.
     *
     * @return remainder (EMPTY when fully inserted).
     */
    public static ItemStack insertIntoEquippedBundle(LivingEntity entity, ItemStack stack) {
        if (!AsConfig.itemBundleEnabled()) {
            return stack;
        }
        ItemStack equipped = findEquippedBundle(entity);
        if (equipped.isEmpty()) {
            return stack;
        }
        StageBundleStorage storage = getStorage(equipped);
        return storage.insert(stack, entity.level().isClientSide());
    }
}

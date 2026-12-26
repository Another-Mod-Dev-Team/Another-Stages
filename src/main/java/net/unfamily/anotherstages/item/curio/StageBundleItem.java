package net.unfamily.anotherstages.item.curio;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import org.jetbrains.annotations.Nullable;

/**
 * Stage Bundle: a curio storage item (any curio slot via {@code curios:any}) that parks
 * stage-locked items. NO menu and NO GUI — storage is an unbounded internal list of stacks
 * serialized into the {@code bundle_content} component. Right-click = RELEASE: every stored
 * item that is no longer stage-blocked is given back to the inventory (dropped if full);
 * items still locked (or covered by an active {@code bundle_pickup} rule) stay inside.
 *
 * <p>Does not implement {@code ICurioItem}: Curios is optional and the {@code curios:any}
 * tag is enough for slot validity.</p>
 */
public class StageBundleItem extends Item {

    public StageBundleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(net.minecraft.network.chat.Component.translatable("item.another_stages.stage_bundle.tooltip.release")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    /**
     * Right-click with the bundle in hand = release of unlocked items (server authoritative).
     * Client predicts success so the swing animates.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!AsConfig.itemBundleEnabled()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            releaseUnlockedItems(serverPlayer, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // ===== Storage access =====

    /**
     * Working copy of the stack-backed storage. Mutating the returned instance does not
     * change the component until {@link #setStorage}.
     */
    public static StageBundleStorage getStorage(ItemStack stack) {
        StageBundleStorage stored = stack.get(net.unfamily.anotherstages.item.AsDataComponents.BUNDLE_CONTENT.get());
        return stored == null ? new StageBundleStorage() : stored.copyForSimulate();
    }

    /** Writes a snapshot of {@code storage} onto the stack (mutates the given stack in place). */
    public static void setStorage(ItemStack stack, StageBundleStorage storage) {
        StageBundleStorage snapshot = storage == null ? StageBundleStorage.EMPTY : storage.copyForSimulate();
        stack.set(net.unfamily.anotherstages.item.AsDataComponents.BUNDLE_CONTENT.get(), snapshot);
    }

    /** Finds the first equipped bundle for a living entity (server + client safe). */
    public static @Nullable ItemStack findEquippedBundle(LivingEntity entity) {
        ItemStack equipped = AsCurios.findEquippedBundle(entity);
        return equipped.isEmpty() ? ItemStack.EMPTY : equipped;
    }

    /** True when an equipped bundle exists (no slot limit — space is never an issue). */
    public static boolean hasEquippedBundleWithSpace(LivingEntity entity) {
        return !findEquippedBundle(entity).isEmpty();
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
        ItemStack remainder = storage.insert(stack);
        if (remainder.isEmpty()) {
            setStorage(equipped, storage);
        }
        return remainder;
    }

    // ===== Right-click release =====

    /**
     * Release scan: for every stored stack, if the item is no longer stage-blocked for the
     * player (and no active rule redirects it to the bundle again), give it back to the
     * inventory (dropped when full). Items still locked stay inside.
     */
    private static void releaseUnlockedItems(ServerPlayer player, ItemStack bundleStack) {
        StageBundleStorage storage = getStorage(bundleStack);
        if (storage.isEmpty()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.another_stages.bundle_released_none"), true);
            return;
        }
        java.util.List<ItemStack> contents = storage.asList();
        boolean changed = false;
        boolean anyReleased = false;
        java.util.Iterator<ItemStack> it = contents.iterator();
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
            StageBundleStorage updated = new StageBundleStorage();
            for (ItemStack s : contents) {
                updated.insert(s);
            }
            setStorage(bundleStack, updated);
        }
        if (anyReleased) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.another_stages.bundle_released"), true);
            player.level().playSound(null, player.blockPosition(),
                    net.minecraft.sounds.SoundEvents.BUNDLE_REMOVE_ONE,
                    SoundSource.PLAYERS, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }
    }

    /**
     * An item is releasable when no active stage_item rule still pickup-locks it and no
     * active rule with {@code bundle_pickup: true} would immediately re-capture it.
     */
    public static boolean isReleasable(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return false;
        }
        var rules = net.unfamily.anotherstages.item.StageItemHandler
                .findActiveRules(player, player.level(), stack.getItem());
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
}

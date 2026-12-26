package net.unfamily.anotherstages.item.curio;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Server-side reconcile for the Curio stage runtime: while an item-id with rules is equipped
 * in any Curios slot, the {@code equip[]} actions are re-checked periodically. A grant or
 * revoke that already matches the player's stage is skipped (no Library mutation, no
 * {@code stageChanged}, no client sync). Covers login, dimension changes, and missed equip
 * events. Item-ids applied in a previous pass but no longer equipped get their
 * {@code unequip[]} actions (tracked per-player).
 *
 * <p>AS does not verify the item is actually a Curio: rules attach to the item-id and are
 * only observed when the id shows up in a Curios slot scan.</p>
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class CurioRuntimeReconcile {
    /** Reconcile cadence in ticks (1s). */
    private static final int INTERVAL = 20;

    /** Per-player set of item-ids whose equip[] was applied (tracking for unequip). */
    private static final Map<java.util.UUID, Set<String>> APPLIED = new HashMap<>();

    private CurioRuntimeReconcile() {}

    @SubscribeEvent
    public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!AsConfig.itemRingEnabled()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (CurioRuntimeRules.isEmpty()) {
            APPLIED.clear();
            return;
        }
        if (player.tickCount % INTERVAL != 0) {
            return;
        }
        reconcile(player);
    }

    @SubscribeEvent
    public static void onLogin(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!AsConfig.itemRingEnabled()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
            // Curios may not be equipped yet at login tick 0; run immediately and let the
            // periodic pass re-assert next second.
            reconcile(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        APPLIED.remove(event.getEntity().getUUID());
    }

    /**
     * One reconcile pass: count equipped item-ids with rules, apply equip[] for present ones
     * (idempotent) and unequip[] for previously-applied ids that are now gone.
     */
    private static void reconcile(ServerPlayer player) {
        if (player.level().isClientSide() || player.level().getServer() == null) {
            return;
        }
        Map<String, Integer> counts = CurioRuntimeRules.equippedCounts(player);
        Set<String> applied = APPLIED.computeIfAbsent(player.getUUID(), k -> new HashSet<>());

        // Unequip: previously applied but no longer equipped (count reached 0)
        for (String id : new HashSet<>(applied)) {
            if (!counts.containsKey(id)) {
                CurioRuntimeRules.CurioRuntimeRule rule = CurioRuntimeRules.effective(id);
                if (rule != null) {
                    CurioRuntimeApplier.apply(player, rule.unequip());
                }
                applied.remove(id);
            }
        }

        // Equip: present now (idempotent re-apply covers login/dimension change)
        for (String id : counts.keySet()) {
            CurioRuntimeRules.CurioRuntimeRule rule = CurioRuntimeRules.effective(id);
            if (rule != null) {
                CurioRuntimeApplier.apply(player, rule.equip());
                applied.add(id);
            }
        }
    }

    /** Clears tracking state (server stop / reload). */
    public static void clearTracking() {
        APPLIED.clear();
    }
}

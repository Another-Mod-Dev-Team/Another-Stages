package net.unfamily.anotherstages.claim;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;

/**
 * Denies break / place / use inside locked Library claims and strips explosion damage there.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class StageClaimEvents {
    private StageClaimEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBreak(BreakBlockEvent event) {
        if (!AsConfig.mixinClaimInteract()) {
            return;
        }
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isSpectator()) {
            return;
        }
        BlockPos pos = event.getPos();
        StageClaimHandler.LockHit hit = StageClaimHandler.findLocking(player.level(), pos, player);
        if (hit == null) {
            return;
        }
        StageClaimHandler.maybeWarn(player, hit);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        denyBlock(event.getEntity(), event.getLevel(), event.getPos(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        denyBlock(event.getEntity(), event.getLevel(), event.getPos(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        denyEntity(event.getEntity(), event.getTarget(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        denyEntity(event.getEntity(), event.getTarget(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDetonate(ExplosionEvent.Detonate event) {
        if (!AsConfig.mixinClaimInteract()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        event.getAffectedBlocks().removeIf(pos -> StageClaimHandler.isLockedForExplosion(level, pos));
        event.getAffectedEntities().removeIf(entity -> protectsEntity(level, entity));
    }

    private static boolean protectsEntity(ServerLevel level, Entity entity) {
        return entity != null && StageClaimHandler.isLockedForExplosion(level, entity.blockPosition());
    }

    private static void denyEntity(
            Player player,
            Entity target,
            net.neoforged.bus.api.ICancellableEvent event) {
        if (!AsConfig.mixinClaimInteract()) {
            return;
        }
        if (player == null || player.isSpectator() || player.level().isClientSide()) {
            return;
        }
        BlockPos pos = target != null ? target.blockPosition() : player.blockPosition();
        StageClaimHandler.LockHit hit = StageClaimHandler.findLocking(player.level(), pos, player);
        if (hit == null) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            StageClaimHandler.maybeWarn(serverPlayer, hit);
        }
        event.setCanceled(true);
    }

    private static void denyBlock(
            Player player,
            Level level,
            BlockPos pos,
            net.neoforged.bus.api.ICancellableEvent event) {
        if (!AsConfig.mixinClaimInteract()) {
            return;
        }
        if (player == null || pos == null || level == null || player.isSpectator() || level.isClientSide()) {
            return;
        }
        StageClaimHandler.LockHit hit = StageClaimHandler.findLocking(level, pos, player);
        if (hit == null) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            StageClaimHandler.maybeWarn(serverPlayer, hit);
        }
        event.setCanceled(true);
    }
}

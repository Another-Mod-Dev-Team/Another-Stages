package net.unfamily.anotherstages.dimension;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.kubejs.KubeDimensionBridge;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cancels locked dimension travel, ejects players already inside, and samples position history.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class StageDimensionEvents {
    private static final int REENTRY_WINDOW_TICKS = 60;
    private static final int MIN_AGE_TICKS = 5 * 20;
    private static final int MAX_AGE_TICKS = 30 * 20;

    private static final Set<UUID> EJECTING = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> LAST_EJECT_TIME = new ConcurrentHashMap<>();
    private static final Map<UUID, StageDimensionHistory.Sample> PENDING_ORIGIN = new ConcurrentHashMap<>();

    private StageDimensionEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (!AsConfig.mixinDimensionTravel()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isSpectator()) {
            return;
        }
        if (EJECTING.contains(player.getUUID())) {
            return;
        }
        String to = dimId(event.getDimension());
        String from = StageDimensionHistory.dimId(player);
        StageDimensionHistory.rememberOrigin(player);
        PENDING_ORIGIN.put(player.getUUID(), new StageDimensionHistory.Sample(
                player.level().getGameTime(), from, player.getX(), player.getY(), player.getZ()));
        if (!StageDimensionHandler.hasLoadedRules()) {
            return;
        }
        StageDimensionRule lock = StageDimensionHandler.findLock(player, to);
        if (lock == null) {
            return;
        }
        event.setCanceled(true);
        warn(player, lock);
        KubeDimensionBridge.postDenied(player, from, to, "portal");
        if (AsConfig.loggingEnabled()) {
            AnotherStages.LOGGER.info(
                    "Cancelled dimension travel for {} ({} -> {})",
                    player.getGameProfile().name(), from, to);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        String from = dimId(event.getFrom());
        String to = dimId(event.getTo());
        StageDimensionHistory.Sample origin = PENDING_ORIGIN.remove(player.getUUID());
        if (origin == null) {
            origin = StageDimensionHistory.lastOrigin(player);
        }
        if (!AsConfig.mixinDimensionTravel() || player.isSpectator() || EJECTING.contains(player.getUUID())) {
            return;
        }
        if (!StageDimensionHandler.hasLoadedRules()) {
            postEntered(player, from, to, origin);
            return;
        }
        StageDimensionRule lock = StageDimensionHandler.findLock(player, to);
        if (lock == null) {
            postEntered(player, from, to, origin);
            return;
        }
        boolean loop = recentlyEjected(player);
        eject(player, from, to, lock, loop ? "safe_fallback" : "eject", origin);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ejectIfInsideLocked(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ejectIfInsideLocked(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StageDimensionHistory.clear(player);
            LAST_EJECT_TIME.remove(player.getUUID());
            PENDING_ORIGIN.remove(player.getUUID());
            EJECTING.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        StageDimensionHistory.sample(player);
        if (player.tickCount % 20 == 0) {
            ejectIfInsideLocked(player);
        }
    }

    public static void ejectIfInsideLocked(ServerPlayer player) {
        if (player == null || player.isSpectator() || !AsConfig.mixinDimensionTravel()) {
            return;
        }
        if (!StageDimensionHandler.hasLoadedRules() || EJECTING.contains(player.getUUID())) {
            return;
        }
        String here = StageDimensionHistory.dimId(player);
        StageDimensionRule lock = StageDimensionHandler.findLock(player, here);
        if (lock == null) {
            return;
        }
        StageDimensionHistory.Sample origin = StageDimensionHistory.lastOrigin(player);
        String from = origin != null ? origin.dimension() : "";
        boolean loop = recentlyEjected(player);
        eject(player, from, here, lock, loop ? "safe_fallback" : "eject", origin, false);
    }

    /**
     * Script helper: RAM origin, then declared fallback, then overworld.
     * Does not post {@code dimensionDenied}.
     */
    public static boolean returnFromDimension(ServerPlayer player) {
        if (player == null || player.isSpectator() || EJECTING.contains(player.getUUID())) {
            return false;
        }
        String here = StageDimensionHistory.dimId(player);
        StageDimensionRule lock = StageDimensionHandler.findLock(player, here);
        StageDimensionHistory.Sample origin = StageDimensionHistory.lastOrigin(player);
        String from = origin != null ? origin.dimension() : "";
        return teleportReturn(player, from, here, lock, false, origin, false, 0, 0, 0);
    }

    /**
     * Script helper: explicit origin pose when usable; otherwise fallback / overworld.
     */
    public static boolean returnFromDimension(
            ServerPlayer player,
            String from,
            double x,
            double y,
            double z
    ) {
        if (player == null || player.isSpectator() || EJECTING.contains(player.getUUID())) {
            return false;
        }
        String here = StageDimensionHistory.dimId(player);
        StageDimensionRule lock = StageDimensionHandler.findLock(player, here);
        String originDim = from == null ? "" : from.trim();
        return teleportReturn(player, originDim, here, lock, false, null, true, x, y, z);
    }

    private static void eject(
            ServerPlayer player,
            String from,
            String to,
            StageDimensionRule lock,
            String reason,
            StageDimensionHistory.Sample origin
    ) {
        eject(player, from, to, lock, reason, origin, "safe_fallback".equals(reason));
    }

    private static void eject(
            ServerPlayer player,
            String from,
            String to,
            StageDimensionRule lock,
            String reason,
            StageDimensionHistory.Sample origin,
            boolean forceSafe
    ) {
        boolean moved = teleportReturn(player, from, to, lock, forceSafe, origin, false, 0, 0, 0);
        if (!moved) {
            return;
        }
        String destId = StageDimensionHistory.dimId(player);
        warn(player, lock);
        KubeDimensionBridge.postDenied(player, destId, to, reason);
        if (AsConfig.loggingEnabled()) {
            AnotherStages.LOGGER.info(
                    "Ejected {} from locked dimension {} to {} ({})",
                    player.getGameProfile().name(), to, destId, reason);
        }
    }

    private static boolean teleportReturn(
            ServerPlayer player,
            String from,
            String here,
            StageDimensionRule lock,
            boolean forceSafe,
            StageDimensionHistory.Sample origin,
            boolean explicitPose,
            double explicitX,
            double explicitY,
            double explicitZ
    ) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return false;
        }
        ReturnTarget target = resolveReturn(
                player, server, from, here, lock, forceSafe, origin, explicitPose, explicitX, explicitY, explicitZ);
        if (target == null) {
            return false;
        }
        EJECTING.add(player.getUUID());
        try {
            player.teleportTo(
                    target.level, target.pos.x, target.pos.y, target.pos.z,
                    java.util.Set.of(), player.getYRot(), player.getXRot(), false);
        } finally {
            EJECTING.remove(player.getUUID());
        }
        LAST_EJECT_TIME.put(player.getUUID(), player.level().getGameTime());
        return true;
    }

    private static ReturnTarget resolveReturn(
            ServerPlayer player,
            MinecraftServer server,
            String from,
            String here,
            StageDimensionRule lock,
            boolean forceSafe,
            StageDimensionHistory.Sample origin,
            boolean explicitPose,
            double explicitX,
            double explicitY,
            double explicitZ
    ) {
        if (!forceSafe && isUsableOrigin(player, server, from, here)) {
            ServerLevel dest = levelOf(server, from);
            Vec3 pos;
            if (explicitPose) {
                pos = new Vec3(explicitX, explicitY, explicitZ);
            } else {
                pos = historicalOrSafe(player, dest, from, origin);
            }
            return new ReturnTarget(dest, pos);
        }
        String fallback = StageDimensionHandler.findFallback(player, here, lock);
        if (isUsableOrigin(player, server, fallback, here)) {
            ServerLevel dest = levelOf(server, fallback);
            return new ReturnTarget(dest, StageDimensionSafeSpot.find(dest, player));
        }
        ServerLevel overworld = server.overworld();
        return new ReturnTarget(overworld, StageDimensionSafeSpot.find(overworld, player));
    }

    private static boolean isUsableOrigin(
            ServerPlayer player,
            MinecraftServer server,
            String dimId,
            String here
    ) {
        if (dimId == null || dimId.isBlank() || dimId.equals(here)) {
            return false;
        }
        if (levelOf(server, dimId) == null) {
            return false;
        }
        return !StageDimensionHandler.isLocked(player, dimId);
    }

    private record ReturnTarget(ServerLevel level, Vec3 pos) {}

    private static Vec3 historicalOrSafe(
            ServerPlayer player,
            ServerLevel dest,
            String from,
            StageDimensionHistory.Sample origin
    ) {
        StageDimensionHistory.Sample aged = StageDimensionHistory.pickAged(
                player, from, MIN_AGE_TICKS, MAX_AGE_TICKS);
        if (aged != null) {
            return new Vec3(aged.x(), aged.y(), aged.z());
        }
        if (origin != null && from.equals(origin.dimension())) {
            return new Vec3(origin.x(), origin.y(), origin.z());
        }
        StageDimensionHistory.Sample latest = StageDimensionHistory.latestIn(player, from);
        if (latest != null) {
            return new Vec3(latest.x(), latest.y(), latest.z());
        }
        return StageDimensionSafeSpot.find(dest, player);
    }

    private static boolean recentlyEjected(ServerPlayer player) {
        Long last = LAST_EJECT_TIME.get(player.getUUID());
        if (last == null) {
            return false;
        }
        return player.level().getGameTime() - last <= REENTRY_WINDOW_TICKS;
    }

    private static void postEntered(
            ServerPlayer player,
            String from,
            String to,
            StageDimensionHistory.Sample origin
    ) {
        double x = origin != null ? origin.x() : player.getX();
        double y = origin != null ? origin.y() : player.getY();
        double z = origin != null ? origin.z() : player.getZ();
        KubeDimensionBridge.postEntered(player, from, to, x, y, z);
    }

    private static void warn(ServerPlayer player, StageDimensionRule lock) {
        net.unfamily.iskalib.text.MessageSpec spec = StageDimensionHandler.resolveMessageSpec(lock);
        if (spec != null) {
            spec.sendTo(player);
        } else {
            player.sendSystemMessage(StageDimensionHandler.resolveMessage(lock), true);
        }
    }

    private static ServerLevel levelOf(MinecraftServer server, String dimId) {
        Identifier id = Identifier.tryParse(dimId);
        if (id == null) {
            return null;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        return server.getLevel(key);
    }

    private static String dimId(ResourceKey<Level> key) {
        return key.identifier().toString();
    }
}

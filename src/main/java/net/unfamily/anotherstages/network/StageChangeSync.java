package net.unfamily.anotherstages.network;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.dimension.StageDimensionEvents;
import net.unfamily.anotherstages.gui.StageGuiBootstrap;
import net.unfamily.iskalib.team.ShopTeamManager;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Coalesces stage-change side effects so several grants/losses in one server tick
 * produce one sync / GUI close / dimension eject per affected player.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class StageChangeSync {
    private static final Set<UUID> PENDING = new LinkedHashSet<>();

    private StageChangeSync() {}

    public static void enqueue(ServerPlayer player) {
        if (player != null) {
            PENDING.add(player.getUUID());
        }
    }

    public static void enqueueAll(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            enqueue(player);
        }
    }

    public static void enqueueTeam(MinecraftServer server, String teamKey) {
        if (server == null) {
            return;
        }
        if (teamKey == null || teamKey.isBlank()) {
            enqueueAll(server);
            return;
        }
        ServerLevel overworld = server.getLevel(net.minecraft.world.level.Level.OVERWORLD);
        ShopTeamManager teams = overworld != null ? ShopTeamManager.getInstance(overworld) : null;
        if (teams == null) {
            // Membership cannot be resolved; keep the previous full fan-out.
            enqueueAll(server);
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (isTeamMember(player, teamKey, teams)) {
                enqueue(player);
            }
        }
    }

    private static boolean isTeamMember(ServerPlayer player, String teamKey, ShopTeamManager teams) {
        if (player == null) {
            return false;
        }
        if (teamKey.equals(player.getUUID().toString())) {
            return true;
        }
        if (teams == null) {
            return false;
        }
        String key = teams.getPlayerTeamKey(player);
        return key != null && teamKey.equals(key);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        flush(event.getServer());
    }

    public static void flush(MinecraftServer server) {
        if (PENDING.isEmpty() || server == null) {
            return;
        }
        Set<UUID> batch = new LinkedHashSet<>(PENDING);
        PENDING.clear();
        for (UUID id : batch) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) {
                continue;
            }
            AsNetworking.syncTo(player);
            StageGuiBootstrap.forceCloseIfBlocked(player);
            StageDimensionEvents.ejectIfInsideLocked(player);
        }
    }
}

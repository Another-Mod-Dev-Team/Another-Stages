package net.unfamily.anotherstages.dimension;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-only position history sampled about once per second.
 * Used to return a player to a 5–30s-old pose in the previous dimension.
 */
public final class StageDimensionHistory {
    public record Sample(long gameTime, String dimension, double x, double y, double z) {}

    private static final int KEEP_TICKS = 40 * 20;
    private static final Map<UUID, Deque<Sample>> HISTORY = new ConcurrentHashMap<>();
    private static final Map<UUID, Sample> LAST_ORIGIN = new ConcurrentHashMap<>();

    private StageDimensionHistory() {}

    public static void sample(ServerPlayer player) {
        if (player == null || player.level() == null) {
            return;
        }
        long now = player.level().getGameTime();
        Deque<Sample> deque = HISTORY.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
        Sample last = deque.peekLast();
        if (last != null && now - last.gameTime() < 20) {
            return;
        }
        deque.addLast(new Sample(now, dimId(player), player.getX(), player.getY(), player.getZ()));
        while (!deque.isEmpty() && now - deque.peekFirst().gameTime() > KEEP_TICKS) {
            deque.removeFirst();
        }
    }

    public static void rememberOrigin(ServerPlayer player) {
        if (player == null) {
            return;
        }
        LAST_ORIGIN.put(player.getUUID(), new Sample(
                player.level().getGameTime(), dimId(player), player.getX(), player.getY(), player.getZ()));
    }

    @Nullable
    public static Sample lastOrigin(ServerPlayer player) {
        return player == null ? null : LAST_ORIGIN.get(player.getUUID());
    }

    /**
     * Pose in {@code dimensionId} aged between {@code minAgeTicks} and {@code maxAgeTicks}.
     * Prefers the oldest sample inside that window.
     */
    @Nullable
    public static Sample pickAged(ServerPlayer player, String dimensionId, int minAgeTicks, int maxAgeTicks) {
        if (player == null || dimensionId == null) {
            return null;
        }
        Deque<Sample> deque = HISTORY.get(player.getUUID());
        if (deque == null || deque.isEmpty()) {
            return null;
        }
        long now = player.level().getGameTime();
        Sample chosen = null;
        for (Sample sample : deque) {
            if (!dimensionId.equals(sample.dimension())) {
                continue;
            }
            long age = now - sample.gameTime();
            if (age >= minAgeTicks && age <= maxAgeTicks) {
                chosen = sample;
                break;
            }
        }
        return chosen;
    }

    @Nullable
    public static Sample latestIn(ServerPlayer player, String dimensionId) {
        if (player == null || dimensionId == null) {
            return null;
        }
        Deque<Sample> deque = HISTORY.get(player.getUUID());
        if (deque == null) {
            return null;
        }
        Sample latest = null;
        for (Sample sample : deque) {
            if (dimensionId.equals(sample.dimension())) {
                latest = sample;
            }
        }
        return latest;
    }

    public static void clear(ServerPlayer player) {
        if (player == null) {
            return;
        }
        HISTORY.remove(player.getUUID());
        LAST_ORIGIN.remove(player.getUUID());
    }

    public static String dimId(ServerPlayer player) {
        return player.level().dimension().identifier().toString();
    }
}

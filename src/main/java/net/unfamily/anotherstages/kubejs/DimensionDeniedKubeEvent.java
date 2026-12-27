package net.unfamily.anotherstages.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Payload for {@code AnotherStagesEvents.dimensionDenied}.
 * Fired after a stage lock cancelled travel or ejected the player.
 */
public final class DimensionDeniedKubeEvent implements KubeEvent {
    public final ServerPlayer player;
    public final String from;
    public final String to;
    /** {@code portal}, {@code eject}, or {@code safe_fallback}. */
    public final String reason;
    public final MinecraftServer server;

    public DimensionDeniedKubeEvent(
            ServerPlayer player,
            String from,
            String to,
            String reason,
            MinecraftServer server
    ) {
        this.player = player;
        this.from = from;
        this.to = to;
        this.reason = reason;
        this.server = server;
    }
}

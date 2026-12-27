package net.unfamily.anotherstages.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Payload for {@code AnotherStagesEvents.dimensionEntered}.
 * Fired after a player is allowed into a dimension.
 */
public final class DimensionEnteredKubeEvent implements KubeEvent {
    public final ServerPlayer player;
    /** Origin dimension id, e.g. {@code minecraft:overworld}. */
    public final String from;
    /** Destination dimension id. */
    public final String to;
    /** Position in the origin dimension immediately before travel. */
    public final double fromX;
    public final double fromY;
    public final double fromZ;
    public final MinecraftServer server;

    public DimensionEnteredKubeEvent(
            ServerPlayer player,
            String from,
            String to,
            double fromX,
            double fromY,
            double fromZ,
            MinecraftServer server
    ) {
        this.player = player;
        this.from = from;
        this.to = to;
        this.fromX = fromX;
        this.fromY = fromY;
        this.fromZ = fromZ;
        this.server = server;
    }
}

package net.unfamily.anotherstages.kubejs;

import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import org.jetbrains.annotations.Nullable;

/**
 * Posts {@code dimensionEntered} / {@code dimensionDenied} when KubeJS is present.
 */
public final class KubeDimensionBridge {
    private KubeDimensionBridge() {}

    public static void postEntered(
            ServerPlayer player,
            String from,
            String to,
            double fromX,
            double fromY,
            double fromZ
    ) {
        if (!canPost(player) || !AnotherStagesEvents.DIMENSION_ENTERED.hasListeners()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        try {
            AnotherStagesEvents.DIMENSION_ENTERED.post(
                    ScriptType.SERVER,
                    new DimensionEnteredKubeEvent(player, from, to, fromX, fromY, fromZ, server));
        } catch (Exception ex) {
            AnotherStages.LOGGER.error(
                    "AnotherStagesEvents.dimensionEntered failed ({} -> {}): {}",
                    from, to, ex.toString());
            if (AsConfig.loggingEnabled()) {
                AnotherStages.LOGGER.error("dimensionEntered stack", ex);
            }
        }
    }

    public static void postDenied(ServerPlayer player, String from, String to, String reason) {
        if (!canPost(player) || !AnotherStagesEvents.DIMENSION_DENIED.hasListeners()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        try {
            AnotherStagesEvents.DIMENSION_DENIED.post(
                    ScriptType.SERVER,
                    new DimensionDeniedKubeEvent(player, from, to, reason, server));
        } catch (Exception ex) {
            AnotherStages.LOGGER.error(
                    "AnotherStagesEvents.dimensionDenied failed ({} -> {}, {}): {}",
                    from, to, reason, ex.toString());
            if (AsConfig.loggingEnabled()) {
                AnotherStages.LOGGER.error("dimensionDenied stack", ex);
            }
        }
    }

    private static boolean canPost(@Nullable ServerPlayer player) {
        return player != null
                && player.level() != null
                && player.level().getServer() != null
                && ModList.get().isLoaded("kubejs");
    }
}

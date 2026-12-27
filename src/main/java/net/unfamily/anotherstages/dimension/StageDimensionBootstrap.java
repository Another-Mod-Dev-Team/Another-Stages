package net.unfamily.anotherstages.dimension;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.iskalib.stage.StageCatalog;
import net.unfamily.iskalib.stage.StageHooks;
import net.unfamily.iskalib.stage.StageReloadHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Wires stage_dimension loaders into catalog/reload and ejects players when stages change.
 */
public final class StageDimensionBootstrap {
    private static boolean installed;

    private StageDimensionBootstrap() {}

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        StageCatalog.addContributor(new StageCatalog.Contributor() {
            @Override
            public java.util.Collection<String> knownStages() {
                return StageDimensionHandler.collectReferencedStages();
            }

            @Override
            public java.util.Collection<String> knownStagesForType(String stageType) {
                return StageDimensionHandler.collectReferencedStages(stageType);
            }
        });
        StageReloadHooks.Listener previous = StageReloadHooks.getListener();
        StageReloadHooks.setListener(source -> {
            int result = previous != null ? previous.reloadStageBlock(source) : 1;
            reload(null);
            return result;
        });
        StageHooks.addListener(new StageHooks.Listener() {
            @Override
            public void onPlayerStageChanged(ServerPlayer player, String stage, boolean value) {
                StageDimensionEvents.ejectIfInsideLocked(player);
            }

            @Override
            public void onWorldStageChanged(MinecraftServer server, String stage, boolean value) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    StageDimensionEvents.ejectIfInsideLocked(player);
                }
            }

            @Override
            public void onTeamStageChanged(MinecraftServer server, String teamName, String stage, boolean value) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    StageDimensionEvents.ejectIfInsideLocked(player);
                }
            }
        });
        reload(null);
        if (AsConfig.loggingEnabled()) {
            AnotherStages.LOGGER.info("Another Stages dimension loaders installed");
        }
    }

    public static void reload(@Nullable ResourceManager rm) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ResourceManager pending = StageReloadHooks.currentResourceManagerOrNull();
        ResourceManager manager = rm != null ? rm : (pending != null ? pending : (server != null ? server.getResourceManager() : null));
        StageDimensionHandler.loadAll(manager);
    }
}

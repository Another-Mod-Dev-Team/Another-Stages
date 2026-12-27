package net.unfamily.anotherstages.claim;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.iskalib.claim.ClaimStageRuleHooks;
import net.unfamily.iskalib.stage.StageCatalog;
import net.unfamily.iskalib.stage.StageReloadHooks;
import org.jetbrains.annotations.Nullable;

public final class StageClaimBootstrap {
    private static boolean installed;

    private StageClaimBootstrap() {}

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        StageCatalog.addContributor(new StageCatalog.Contributor() {
            @Override
            public java.util.Collection<String> knownStages() {
                return StageClaimHandler.collectReferencedStages();
            }

            @Override
            public java.util.Collection<String> knownStagesForType(String stageType) {
                return StageClaimHandler.collectReferencedStages(stageType);
            }
        });
        ClaimStageRuleHooks.setListener(new ClaimStageRuleHooks.Listener() {
            @Override
            public java.util.Collection<String> knownRuleIds() {
                return StageClaimHandler.lockRuleIds();
            }

            @Override
            public boolean isKnownRule(String ruleId) {
                return StageClaimHandler.hasLockRuleId(ruleId);
            }

            @Override
            public boolean isClaimMapHidden(String claimId) {
                return StageClaimHandler.isClaimMapHidden(claimId);
            }
        });
        StageReloadHooks.Listener previous = StageReloadHooks.getListener();
        StageReloadHooks.setListener(source -> {
            int result = previous != null ? previous.reloadStageBlock(source) : 1;
            reload(null);
            return result;
        });
        reload(null);
        if (AsConfig.loggingEnabled()) {
            AnotherStages.LOGGER.info("Another Stages claim loaders installed");
        }
    }

    public static void reload(@Nullable ResourceManager rm) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ResourceManager pending = StageReloadHooks.currentResourceManagerOrNull();
        ResourceManager manager = rm != null ? rm : (pending != null ? pending : (server != null ? server.getResourceManager() : null));
        StageClaimHandler.loadAll(manager);
        if (server != null) {
            net.unfamily.iskalib.network.IskaLibNetworking.syncAll(server);
        }
    }

    public static void syncMaps() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            net.unfamily.iskalib.network.IskaLibNetworking.syncAll(server);
        }
    }
}

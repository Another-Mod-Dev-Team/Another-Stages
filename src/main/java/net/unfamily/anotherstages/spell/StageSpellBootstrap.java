package net.unfamily.anotherstages.spell;

import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.iskalib.stage.StageCatalog;
import net.unfamily.iskalib.stage.StageReloadHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Wires the stage_spell loader into the catalog + reload chain (same pattern as
 * {@code StageRecipeBootstrap}): reload command, datapack reload listener, and Kube
 * soft reload all refresh spell rules.
 */
public final class StageSpellBootstrap {
    private static boolean installed;

    private StageSpellBootstrap() {}

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        StageCatalog.addContributor(new StageCatalog.Contributor() {
            @Override
            public java.util.Collection<String> knownStages() {
                return StageSpellHandler.collectReferencedStages();
            }

            @Override
            public java.util.Collection<String> knownStagesForType(String stageType) {
                return StageSpellHandler.collectReferencedStages(stageType);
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
            AnotherStages.LOGGER.info("Another Stages spell provider installed");
        }
    }

    public static void reload(@Nullable ResourceManager rm) {
        net.minecraft.server.MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ResourceManager pending = StageReloadHooks.currentResourceManagerOrNull();
        ResourceManager manager = rm != null ? rm : (pending != null ? pending : (server != null ? server.getResourceManager() : null));
        StageSpellHandler.loadAll(manager);
    }
}

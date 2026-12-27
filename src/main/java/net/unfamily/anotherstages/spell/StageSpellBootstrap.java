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
        MinecraftServerHolder holder = MinecraftServerHolder.current();
        ResourceManager manager = rm != null ? rm : holder.resourceManager();
        StageSpellHandler.loadAll(manager);
    }

    /** Small indirection so tests / tools can stub the server lookup. */
    private static final class MinecraftServerHolder {
        static MinecraftServerHolder current() {
            return new MinecraftServerHolder(ServerLifecycleHooks.getCurrentServer());
        }

        final @Nullable net.minecraft.server.MinecraftServer server;

        MinecraftServerHolder(@Nullable net.minecraft.server.MinecraftServer server) {
            this.server = server;
        }

        @Nullable ResourceManager resourceManager() {
            return server != null ? server.getResourceManager() : null;
        }
    }
}

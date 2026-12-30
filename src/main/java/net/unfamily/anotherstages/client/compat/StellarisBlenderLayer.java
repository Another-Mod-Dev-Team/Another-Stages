package net.unfamily.anotherstages.client.compat;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.exodusstudio.stellaris.client.renderers.blender.BlenderBlockModel;

/**
 * Stellaris 26.1.2 registers {@code BlenderBlockRenderer}, which bakes
 * {@code stellaris:blender#main}, but the NeoForge layer callback never
 * registers that definition ({@code registerEntityModelLayer} is unused on
 * NeoForge). A missing layer fails resource reload and forces pack recovery.
 */
public final class StellarisBlenderLayer {
    private StellarisBlenderLayer() {}

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BlenderBlockModel.LAYER_LOCATION, BlenderBlockModel::createBodyLayer);
    }
}

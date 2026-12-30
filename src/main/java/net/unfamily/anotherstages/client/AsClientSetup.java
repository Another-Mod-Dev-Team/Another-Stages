package net.unfamily.anotherstages.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.client.gui.stagegen.StageGeneratorScreen;
import net.unfamily.anotherstages.client.item.BundleHasReleasableProperty;
import net.unfamily.anotherstages.menu.AsMenus;

/** Client setup: menu screens + conditional item model properties. */
public final class AsClientSetup {
    private AsClientSetup() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(AsClientSetup::onRegisterMenuScreens);
        modEventBus.addListener(AsClientSetup::onRegisterConditionalItemModels);
        modEventBus.addListener(AsClientSetup::onRegisterLayerDefinitions);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AsMenus.STAGE_GENERATOR.get(), StageGeneratorScreen::new);
    }

    /** Registers the {@code another_stages:bundle_has_releasable} conditional property codec. */
    private static void onRegisterConditionalItemModels(
            net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent event) {
        event.register(BundleHasReleasableProperty.ID, BundleHasReleasableProperty.MAP_CODEC);
    }

    /**
     * Soft Stellaris client workaround: register the blender BER layer that
     * Stellaris 2.0.12 omits on NeoForge.
     */
    private static void onRegisterLayerDefinitions(
            net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        if (!net.neoforged.fml.ModList.get().isLoaded("stellaris")) {
            return;
        }
        try {
            Class<?> helper =
                    Class.forName("net.unfamily.anotherstages.client.compat.StellarisBlenderLayer");
            helper.getMethod(
                            "register",
                            net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions
                                    .class)
                    .invoke(null, event);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(
                    "Stellaris is loaded but blender model layer stellaris:blender#main could not be registered",
                    ex);
        }
    }
}

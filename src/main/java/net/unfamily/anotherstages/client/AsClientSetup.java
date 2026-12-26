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
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AsMenus.STAGE_GENERATOR.get(), StageGeneratorScreen::new);
    }

    /** Registers the {@code another_stages:bundle_has_releasable} conditional property codec. */
    private static void onRegisterConditionalItemModels(
            net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent event) {
        event.register(BundleHasReleasableProperty.ID, BundleHasReleasableProperty.MAP_CODEC);
    }
}

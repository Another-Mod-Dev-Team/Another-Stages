package net.unfamily.anotherstages.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.unfamily.anotherstages.client.gui.stagegen.StageGeneratorScreen;
import net.unfamily.anotherstages.client.item.BundleHasReleasableProperty;
import net.unfamily.anotherstages.menu.AsMenus;

/** Client menu screens; registered explicitly on the mod bus (no empty EventBusSubscriber). */
public final class AsClientSetup {
    private AsClientSetup() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(AsClientSetup::onRegisterMenuScreens);
        modEventBus.addListener(AsClientSetup::onClientSetup);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AsMenus.STAGE_GENERATOR.get(), StageGeneratorScreen::new);
    }

    /** Item model property for the bundle overlay; items are bound by client setup. */
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(BundleHasReleasableProperty::register);
    }
}

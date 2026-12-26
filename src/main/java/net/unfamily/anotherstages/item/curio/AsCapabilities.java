package net.unfamily.anotherstages.item.curio;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Capability registration for Another Stages items (26.1.2): exposes the bundle storage
 * through the item {@code ResourceHandler} capability (Curios-independent container access).
 */
public final class AsCapabilities {
    private AsCapabilities() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(AsCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        // Bundle storage capability on the item stack (no context restriction).
        event.registerItem(
                Capabilities.Item.ITEM,
                (stack, context) -> StageBundleStorage.of(stack),
                AsCurioItems.STAGE_BUNDLE.get());
    }
}

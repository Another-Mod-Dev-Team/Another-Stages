package net.unfamily.anotherstages.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.unfamily.anotherstages.AnotherStages;

import java.util.function.Supplier;

/**
 * Data components for Another Stages items (26.1.2).
 * {@link #BUNDLE_CONTENT} holds the unbounded bundle storage on the stack as vanilla
 * {@link ItemContainerContents}.
 */
public final class AsDataComponents {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AnotherStages.MOD_ID);

    /** Bundle contents serialized on the stack as ItemContainerContents. */
    public static final Supplier<DataComponentType<ItemContainerContents>> BUNDLE_CONTENT = DATA_COMPONENTS.register(
            "bundle_content",
            () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .build());

    private AsDataComponents() {}

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}

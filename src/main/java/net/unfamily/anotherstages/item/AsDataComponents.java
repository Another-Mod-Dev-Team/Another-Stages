package net.unfamily.anotherstages.item;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.item.curio.StageBundleStorage;

import java.util.function.Supplier;

/**
 * Data components for Another Stages items.
 * {@link #BUNDLE_CONTENT} stores the unbounded list of parked ItemStacks for the Stage Bundle.
 */
public final class AsDataComponents {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AnotherStages.MOD_ID);

    /** Bundle contents: unbounded list of ItemStacks serialized on the stack. */
    public static final Supplier<DataComponentType<StageBundleStorage>> BUNDLE_CONTENT = DATA_COMPONENTS.register(
            "bundle_content",
            () -> DataComponentType.<StageBundleStorage>builder()
                    .persistent(StageBundleStorage.CODEC)
                    .networkSynchronized(StageBundleStorage.streamCodec())
                    .build());

    private AsDataComponents() {}

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}

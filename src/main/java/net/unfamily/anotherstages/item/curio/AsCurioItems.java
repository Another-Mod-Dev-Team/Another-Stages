package net.unfamily.anotherstages.item.curio;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Curio items for Another Stages (26.1.2):
 * - {@link #STAGE_BUNDLE}: storage curio (any slot) that collects stage-locked items.
 * Stage-granting curios are generic items driven by {@code curio_runtime} rules (no dedicated item).
 */
public final class AsCurioItems {
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AnotherStages.MOD_ID);

    public static final DeferredItem<StageBundleItem> STAGE_BUNDLE =
            ITEMS.registerItem("stage_bundle", StageBundleItem::new,
                    props -> props.stacksTo(1));

    private AsCurioItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static boolean isStageBundle(Item item) {
        return item != null && item == STAGE_BUNDLE.get();
    }
}

package net.unfamily.anotherstages.item.curio;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Curio items for Another Stages: only {@link #STAGE_BUNDLE}.
 * Generic stage-granting curios ("Curio stage runtime") attach rules to any existing item
 * id via {@link CurioRuntimeRules} — no dedicated ring item exists.
 */
public final class AsCurioItems {
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AnotherStages.MOD_ID);

    public static final DeferredItem<StageBundleItem> STAGE_BUNDLE =
            ITEMS.registerItem("stage_bundle", StageBundleItem::new, new Item.Properties().stacksTo(1));

    private AsCurioItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static boolean isStageBundle(Item item) {
        return item != null && item == STAGE_BUNDLE.get();
    }

    /** Convenience: builds the give-command id for logging/errors. */
    public static ResourceLocation idOf(DeferredItem<? extends Item> item) {
        return ResourceLocation.fromNamespaceAndPath(AnotherStages.MOD_ID, item.getId().getPath());
    }
}

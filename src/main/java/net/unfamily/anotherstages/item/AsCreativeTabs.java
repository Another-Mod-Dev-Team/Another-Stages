package net.unfamily.anotherstages.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.item.curio.AsCurioItems;

/**
 * Creative tab for Another Stages items. The Stage Bundle is always listed (even when
 * {@code items.bundle} is false) so recipe viewers can see it. The hardcore placeholder
 * is intentionally omitted.
 */
public final class AsCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AnotherStages.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register(
            "another_stages",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.another_stages"))
                    .icon(() -> new ItemStack(AsCurioItems.STAGE_BUNDLE.get()))
                    .displayItems((params, output) -> output.accept(AsCurioItems.STAGE_BUNDLE.get()))
                    .build());

    private AsCreativeTabs() {}

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}

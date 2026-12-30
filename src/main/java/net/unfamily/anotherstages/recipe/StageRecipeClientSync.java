package net.unfamily.anotherstages.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.unfamily.anotherstages.AnotherStages;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.1.2 no longer ships every recipe holder to the client. JEI overlay / hide
 * needs those holders to recover datapack ids from bare recipe values, so AS
 * requests every registered {@link RecipeType} on datapack sync.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class StageRecipeClientSync {
    private StageRecipeClientSync() {}

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        List<RecipeType<?>> types = new ArrayList<>();
        for (RecipeType<?> type : BuiltInRegistries.RECIPE_TYPE) {
            types.add(type);
        }
        event.sendRecipes(types);
    }
}

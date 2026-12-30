package net.unfamily.anotherstages.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.unfamily.anotherstages.AnotherStages;
import org.jetbrains.annotations.Nullable;

/**
 * Client copy of recipe holders synced by NeoForge on 26.1.2.
 * Vanilla {@code ClientLevel} only exposes {@code RecipeAccess} (property sets),
 * so JEI bare recipe values cannot be reversed through {@code getRecipeManager()}.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID, value = Dist.CLIENT)
public final class ClientSyncedRecipes {
    private static volatile RecipeMap map = RecipeMap.EMPTY;

    private ClientSyncedRecipes() {}

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        map = event.getRecipeMap() != null ? event.getRecipeMap() : RecipeMap.EMPTY;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        map = RecipeMap.EMPTY;
    }

    public static RecipeMap map() {
        return map;
    }

    @Nullable
    public static RecipeHolder<?> byId(@Nullable Identifier recipeId) {
        if (recipeId == null) {
            return null;
        }
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, recipeId);
        RecipeHolder<?> fromSync = map.byKey(key);
        if (fromSync != null) {
            return fromSync;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return mc.getSingleplayerServer().getRecipeManager().byKey(key).orElse(null);
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return null;
    }

    /**
     * Recover the holder for a bare recipe value: synced client map first
     * (same instances JEI unwraps), then the integrated server in SP/dev.
     */
    @Nullable
    public static RecipeHolder<?> holderOfRecipe(@Nullable Recipe<?> recipe) {
        if (recipe == null) {
            return null;
        }
        RecipeHolder<?> fromSync = scanMap(map, recipe);
        if (fromSync != null) {
            return fromSync;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return scanManager(mc.getSingleplayerServer().getRecipeManager().recipeMap(), recipe);
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return null;
    }

    @Nullable
    public static RecipeHolder<?> scanMap(@Nullable RecipeMap recipeMap, Recipe<?> recipe) {
        if (recipeMap == null) {
            return null;
        }
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(holdersOf(recipeMap, type), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(recipeMap.values(), recipe);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(RecipeMap recipeMap, RecipeType<?> type) {
        return recipeMap.byType((RecipeType) type);
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeMap recipeMap, Recipe<?> recipe) {
        return scanMap(recipeMap, recipe);
    }

    @Nullable
    private static RecipeHolder<?> scan(Iterable<? extends RecipeHolder<?>> holders, Recipe<?> recipe) {
        RecipeHolder<?> equal = null;
        for (RecipeHolder<?> holder : holders) {
            if (holder.value() == recipe) {
                return holder;
            }
            if (equal == null && holder.value() != null && holder.value().equals(recipe)) {
                equal = holder;
            }
        }
        return equal;
    }
}

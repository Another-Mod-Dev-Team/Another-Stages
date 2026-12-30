package net.unfamily.anotherstages.compat.delightaddons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Expanded Delight juicer JEI registers bare {@code JuicerRecipe} values.
 * Brewin' And Chewin' keg JEI registers {@code KegFermentingPouringRecipe}
 * wrappers that keep the fermenting datapack id on {@code getId()}.
 */
public final class DelightAddonRecipeIds {
    private DelightAddonRecipeIds() {}

    public static boolean isDelightAddonRecipe(@Nullable Object recipe) {
        if (recipe == null) {
            return false;
        }
        String name = recipe.getClass().getName();
        return name.startsWith("ianm1647.expandeddelight.")
                || name.startsWith("umpaz.brewinandchewin.");
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        if (!isDelightAddonRecipe(recipe)) {
            return null;
        }
        ResourceLocation wrapped = wrapperId(recipe);
        if (wrapped != null) {
            return wrapped;
        }
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder;
        }
        ResourceLocation wrapped = wrapperId(recipe);
        if (wrapped != null) {
            RecipeHolder<?> byId = byKey(wrapped);
            if (byId != null) {
                return byId;
            }
        }
        if (!(recipe instanceof Recipe<?> value)) {
            return null;
        }
        // Cheese aging / cheese fermenting dummies are not datapack recipes.
        String name = recipe.getClass().getName();
        if (name.contains("CheeseAgingRecipe") || name.contains("CheeseFermentingDummy")) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = scanManager(manager, value);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return scanManager(mc.getSingleplayerServer().getRecipeManager(), value);
        }
        return null;
    }

    @Nullable
    private static ResourceLocation wrapperId(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        if (!recipe.getClass().getName().contains("KegFermentingPouringRecipe")) {
            return null;
        }
        try {
            Object id = recipe.getClass().getMethod("getId").invoke(recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> byKey(ResourceLocation recipeId) {
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = manager.byKey(recipeId).orElse(null);
            if (found != null) {
                return found;
            }
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return mc.getSingleplayerServer().getRecipeManager().byKey(recipeId).orElse(null);
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeManager manager, Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(manager.getAllRecipesFor(castType(type)), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(manager.getRecipes(), recipe);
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

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType castType(RecipeType<?> type) {
        return (RecipeType) type;
    }

    private static List<RecipeManager> clientManagers() {
        List<RecipeManager> out = new ArrayList<>(2);
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                out.add(mc.level.getRecipeManager());
            }
            ClientPacketListener connection = mc.getConnection();
            if (connection != null) {
                RecipeManager synced = connection.getRecipeManager();
                if (synced != null && !out.contains(synced)) {
                    out.add(synced);
                }
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return out;
    }
}

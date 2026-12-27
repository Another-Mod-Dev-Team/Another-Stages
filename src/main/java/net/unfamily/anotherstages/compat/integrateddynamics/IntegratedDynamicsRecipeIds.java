package net.unfamily.anotherstages.compat.integrateddynamics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.cyclops.cyclopscore.modcompat.jei.RecipeRegistryJeiRecipeWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Restore Integrated Dynamics machine recipe ids for JEI entries that only carry
 * {@link RecipeRegistryJeiRecipeWrapper} (1.21.1 categories do not use {@code RecipeHolder},
 * and {@code IRecipeCategory.getRegistryName} only unwraps holders).
 */
public final class IntegratedDynamicsRecipeIds {
    public static final String WRAPPER_PREFIX = "org.cyclops.integrateddynamicscompat.modcompat.jei.";

    private IntegratedDynamicsRecipeIds() {}

    public static boolean isJeiWrapper(@Nullable Object recipe) {
        return recipe instanceof RecipeRegistryJeiRecipeWrapper<?, ?, ?>
                || (recipe != null && recipe.getClass().getName().startsWith(WRAPPER_PREFIX));
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        Recipe<?> value = recipeValue(recipe);
        if (value == null) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = findHolder(manager, value);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return findHolder(mc.getSingleplayerServer().getRecipeManager(), value);
        }
        return null;
    }

    @Nullable
    private static Recipe<?> recipeValue(@Nullable Object recipe) {
        if (recipe instanceof RecipeRegistryJeiRecipeWrapper<?, ?, ?> wrapper) {
            Object value = wrapper.getRecipe();
            return value instanceof Recipe<?> r ? r : null;
        }
        if (recipe instanceof Recipe<?> direct) {
            return direct;
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> findHolder(RecipeManager manager, Recipe<?> value) {
        ResourceLocation cached = RecipeInstanceIds.idOf(value, manager, manager.getRecipes(), RecipeHolder::id);
        if (cached != null) {
            return manager.byKey(cached).orElse(null);
        }
        RecipeHolder<?> equal = null;
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            if (holder.value() == value) {
                return holder;
            }
            if (equal == null && holder.value() != null && holder.value().equals(value)) {
                equal = holder;
            }
        }
        return equal;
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

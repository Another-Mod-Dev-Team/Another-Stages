package net.unfamily.anotherstages.compat.stellaris;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.client.ClientSyncedRecipes;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Stellaris 26 JEI registers bare recipe values from custom sync caches, not
 * {@code RecipeHolder}. Restore datapack ids from the synced client
 * {@code RecipeMap} / SP server by identity, {@code equals}, then field match
 * for {@code BlendingRecipe} (that class does not override {@code equals}).
 */
public final class StellarisRecipeIds {
    private StellarisRecipeIds() {}

    public static boolean isStellarisRecipe(@Nullable Object recipe) {
        return recipe != null && recipe.getClass().getName().startsWith("org.exodusstudio.stellaris.");
    }

    @Nullable
    public static Identifier idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe, null);
        return holder != null ? holder.id().identifier() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe, @Nullable Level level) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder;
        }
        if (!(recipe instanceof Recipe<?> value)) {
            return null;
        }
        if (level instanceof ServerLevel server) {
            RecipeHolder<?> found = scanManager(server.recipeAccess().recipeMap(), value);
            if (found != null) {
                return found;
            }
        }
        RecipeHolder<?> fromClient = ClientSyncedRecipes.holderOfRecipe(value);
        if (fromClient != null) {
            return fromClient;
        }
        RecipeHolder<?> blended = scanBlending(ClientSyncedRecipes.map(), value);
        if (blended != null) {
            return blended;
        }
        if (level instanceof ServerLevel server) {
            return scanBlending(server.recipeAccess().recipeMap(), value);
        }
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return scanBlending(mc.getSingleplayerServer().getRecipeManager().recipeMap(), value);
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeManager manager, Recipe<?> recipe) {
        return scanManager(manager.recipeMap(), recipe);
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeMap recipeMap, Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(holdersOf(recipeMap, type), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(recipeMap.values(), recipe);
    }

    @Nullable
    private static RecipeHolder<?> scanBlending(RecipeMap recipeMap, Recipe<?> recipe) {
        if (recipeMap == null || !recipe.getClass().getName().endsWith(".BlendingRecipe")) {
            return null;
        }
        RecipeType<?> type = recipe.getType();
        Iterable<? extends RecipeHolder<?>> holders =
                type != null ? holdersOf(recipeMap, type) : recipeMap.values();
        for (RecipeHolder<?> holder : holders) {
            if (holder.value() != null && blendingSame(holder.value(), recipe)) {
                return holder;
            }
        }
        return null;
    }

    private static boolean blendingSame(Object left, Object right) {
        if (left == right) {
            return true;
        }
        if (left == null || right == null || left.getClass() != right.getClass()) {
            return false;
        }
        return sameCall(left, right, "ingredients")
                && sameCall(left, right, "result")
                && sameCall(left, right, "energy")
                && sameCall(left, right, "duration");
    }

    private static boolean sameCall(Object left, Object right, String method) {
        try {
            Method m = left.getClass().getMethod(method);
            Object a = m.invoke(left);
            Object b = m.invoke(right);
            return a == null ? b == null : a.equals(b);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(RecipeMap recipeMap, RecipeType<?> type) {
        return recipeMap.byType((RecipeType) type);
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

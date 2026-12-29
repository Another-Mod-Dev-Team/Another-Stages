package net.unfamily.anotherstages.compat.apotheosis;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Apotheosis / Apothic Enchanting JEI registers some bare recipe values
 * (infusion, reforging). Restore datapack ids from the integrated server
 * {@code RecipeManager} by identity then {@code equals}.
 */
public final class ApotheosisRecipeIds {
    private ApotheosisRecipeIds() {}

    public static boolean isApotheosisRecipe(@Nullable Object recipe) {
        if (recipe == null) {
            return false;
        }
        String name = recipe.getClass().getName();
        return name.startsWith("dev.shadowsoffire.apotheosis.")
                || name.startsWith("dev.shadowsoffire.apothic_enchanting.");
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
            RecipeHolder<?> found = scanManager(server.recipeAccess(), value);
            if (found != null) {
                return found;
            }
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return scanManager(mc.getSingleplayerServer().getRecipeManager(), value);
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
            RecipeHolder<?> typed = scan(holdersOf(manager, type), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(manager.recipeMap().values(), recipe);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(RecipeManager manager, RecipeType<?> type) {
        return manager.recipeMap().byType((RecipeType) type);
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

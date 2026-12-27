package net.unfamily.anotherstages.compat.oritech;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.init.recipes.OritechRecipe;

/**
 * Recover datapack ids from bare {@link OritechRecipe} instances returned by
 * {@code MachineBlockEntity.findActiveRecipe}.
 */
public final class OritechRecipeIds {
    private OritechRecipeIds() {}

    @Nullable
    public static Identifier idOf(@Nullable OritechRecipe recipe, @Nullable Level level) {
        if (recipe == null || recipe.isEmpty() || !(level instanceof ServerLevel)) {
            return null;
        }
        RecipeType<?> type = recipe.getType();
        if (type == null) {
            return null;
        }
        Iterable<? extends RecipeHolder<?>> holders = holdersOf(level, type);
        return RecipeInstanceIds.idOf(recipe, type, holders, h -> h.id().identifier());
    }

    @Nullable
    public static Identifier idOfHolder(@Nullable RecipeHolder<?> holder, @Nullable Level level) {
        if (holder == null) {
            return null;
        }
        if (holder.value() instanceof OritechRecipe recipe) {
            Identifier recovered = idOf(recipe, level);
            if (recovered != null) {
                return recovered;
            }
        }
        return holder.id().identifier();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(Level level, RecipeType<?> type) {
        return ((ServerLevel) level).recipeAccess().recipeMap().byType((RecipeType) type);
    }
}

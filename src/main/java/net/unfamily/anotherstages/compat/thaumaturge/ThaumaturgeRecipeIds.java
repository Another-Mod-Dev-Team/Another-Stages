package net.unfamily.anotherstages.compat.thaumaturge;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.jetbrains.annotations.Nullable;

/**
 * Recover datapack ids from bare Thaumaturge recipe values
 * ({@code findMatchingCrucibleRecipe} / {@code findMatchingArcaneRecipe} / Infernal cooking).
 */
public final class ThaumaturgeRecipeIds {
    private ThaumaturgeRecipeIds() {}

    @Nullable
    public static Identifier idOf(@Nullable Object recipe, @Nullable Level level) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id().identifier();
        }
        if (!(recipe instanceof Recipe<?> value) || !(level instanceof ServerLevel server)) {
            return null;
        }
        RecipeType<?> type = value.getType();
        if (type == null) {
            return null;
        }
        return RecipeInstanceIds.idOf(recipe, type, holdersOf(server, type), h -> h.id().identifier());
    }

    @Nullable
    public static Identifier idOfHolder(@Nullable RecipeHolder<?> holder) {
        return holder == null ? null : holder.id().identifier();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(ServerLevel level, RecipeType<?> type) {
        return level.recipeAccess().recipeMap().byType((RecipeType) type);
    }
}

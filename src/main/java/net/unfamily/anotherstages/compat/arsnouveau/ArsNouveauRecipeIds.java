package net.unfamily.anotherstages.compat.arsnouveau;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.jetbrains.annotations.Nullable;

/** Recover datapack ids from bare Ars Nouveau recipe values (Apparatus / Wixie crafting). */
public final class ArsNouveauRecipeIds {
    private ArsNouveauRecipeIds() {}

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe, @Nullable Level level) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id();
        }
        if (!(recipe instanceof Recipe<?> value) || level == null) {
            return null;
        }
        RecipeType<?> type = value.getType();
        if (type == null) {
            return null;
        }
        return RecipeInstanceIds.idOf(
                recipe, type, level.getRecipeManager().getAllRecipesFor(castType(type)), RecipeHolder::id);
    }

    @Nullable
    public static ResourceLocation idOfHolder(@Nullable RecipeHolder<?> holder) {
        return holder == null ? null : holder.id();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType castType(RecipeType<?> type) {
        return (RecipeType) type;
    }
}

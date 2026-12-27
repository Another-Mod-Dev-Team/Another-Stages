package net.unfamily.anotherstages.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.init.ModRecipeTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Restore Mystical Agriculture datapack ids from bare recipe instances.
 * 26.x JEI uses {@code RecipeHolder}; machine gates still see the recipe value from Cucumber cache.
 */
public final class MysticalAgricultureRecipeIds {
    private MysticalAgricultureRecipeIds() {}

    @Nullable
    public static Identifier idOf(@Nullable Object recipe, @Nullable Level level) {
        RecipeHolder<?> holder = holderOf(recipe, level);
        return holder != null ? holder.id().identifier() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe, @Nullable Level level) {
        if (!(recipe instanceof Recipe<?> value) || !(level instanceof ServerLevel)) {
            return null;
        }
        RecipeType<?> type = value.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(holdersOf(level, type), value);
            if (typed != null) {
                return typed;
            }
        }
        for (RecipeType<?> extra : machineTypes()) {
            RecipeHolder<?> scanned = scan(holdersOf(level, extra), value);
            if (scanned != null) {
                return scanned;
            }
        }
        return scan(holdersOf(level, RecipeType.SMELTING), value);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(Level level, RecipeType<?> type) {
        return ((ServerLevel) level).recipeAccess().recipeMap().byType((RecipeType) type);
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

    private static List<RecipeType<?>> machineTypes() {
        List<RecipeType<?>> out = new ArrayList<>();
        out.add(ModRecipeTypes.INFUSION.get());
        out.add(ModRecipeTypes.AWAKENING.get());
        out.add(ModRecipeTypes.REPROCESSOR.get());
        out.add(ModRecipeTypes.SOUL_EXTRACTION.get());
        out.add(ModRecipeTypes.SOULIUM_SPAWNER.get());
        out.add(ModRecipeTypes.ENCHANTER.get());
        out.add(ModRecipeTypes.ORE_INFUSION.get());
        return out;
    }
}

package net.unfamily.anotherstages.compat.arsmagicalegacy;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

/**
 * AML JEI lists synthetic skill and altar-material records, not datapack
 * {@code RecipeHolder}s. Skill crafts lock by the skill registry id
 * ({@code arsmagicalegacy:dig} is both the skill and the spell-part id).
 */
public final class ArsMagicaLegacyRecipeIds {
    private ArsMagicaLegacyRecipeIds() {}

    public static boolean isAmlJeiRecipe(@Nullable Object recipe) {
        return recipe != null
                && recipe.getClass().getName().startsWith("at.minecraftschurli.mods.arsmagicalegacy.compat.jei.");
    }

    @Nullable
    public static Identifier idOf(@Nullable Object recipe) {
        if (!isAmlJeiRecipe(recipe)) {
            return null;
        }
        String simple = recipe.getClass().getName();
        if (simple.contains("SkillCategory$Recipe") || simple.endsWith("SkillCategory.Recipe")) {
            return skillId(recipe);
        }
        return null;
    }

    @Nullable
    private static Identifier skillId(Object recipe) {
        try {
            Object skill = recipe.getClass().getMethod("skill").invoke(recipe);
            if (skill instanceof Holder<?> holder) {
                return holder.unwrapKey().map(ResourceKey::identifier).orElse(null);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
        return null;
    }
}

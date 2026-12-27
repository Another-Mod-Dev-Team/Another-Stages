package net.unfamily.anotherstages.compat.oritech;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.init.recipes.OritechRecipe;

import java.util.Optional;

/**
 * Oritech process gate. Insert stays allowed. Returning empty prevents the recipe from starting.
 * No owner still applies world-stage locks. Fake type-id holders are recovered to datapack ids.
 */
public final class OritechStageGate {
    private OritechStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinOritech();
    }

    public static Optional<RecipeHolder<OritechRecipe>> filterHolder(
            Optional<RecipeHolder<OritechRecipe>> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || recipe.isEmpty() || be == null) {
            return recipe == null ? Optional.empty() : recipe;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return recipe;
        }
        ResourceLocation id = OritechRecipeIds.idOfHolder(recipe.get(), level);
        if (id != null && RecipeStageGate.isBlockedForMachine(id, be, level)) {
            return Optional.empty();
        }
        return recipe;
    }

    @Nullable
    public static RecipeHolder<OritechRecipe> filterHolderOrNull(
            @Nullable RecipeHolder<OritechRecipe> holder, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return holder;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return holder;
        }
        ResourceLocation id = OritechRecipeIds.idOfHolder(holder, world);
        if (id != null && RecipeStageGate.isBlockedForMachine(id, be, world)) {
            return null;
        }
        return holder;
    }

    public static boolean holderBlocked(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = OritechRecipeIds.idOfHolder(holder, world);
        if (id == null) {
            id = holder.id();
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }
}

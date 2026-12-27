package net.unfamily.anotherstages.compat.integrateddynamics;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Stage gate for Integrated Dynamics process machines.
 * Returning empty from {@code getCurrentRecipe} prevents the recipe from starting.
 * Insert into slots/tanks stays allowed. No owner still applies world-stage locks.
 * This class must not reference Integrated Crafting types so ID-only installs stay safe.
 */
public final class IntegratedDynamicsStageGate {
    private IntegratedDynamicsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinIntegratedDynamics();
    }

    public static <T extends Recipe<?>> Optional<RecipeHolder<T>> filterHolder(
            Optional<RecipeHolder<T>> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || recipe.isEmpty() || be == null) {
            return recipe == null ? Optional.empty() : recipe;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return recipe;
        }
        if (RecipeStageGate.isBlockedForMachine(recipe.get().id(), be, level)) {
            return Optional.empty();
        }
        return recipe;
    }
}

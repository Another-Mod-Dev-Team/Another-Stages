package net.unfamily.anotherstages.compat.industrialforegoing;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Stage gate for Industrial Foregoing process machines (26.1.2 build).
 * Lookups often return bare recipe values; ids are recovered from the recipe manager.
 * No owner still applies world-stage locks.
 */
public final class IndustrialForegoingStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();

    private IndustrialForegoingStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinIndustrialForegoing();
    }

    public static void push(@Nullable BlockEntity be) {
        MACHINE.set(be);
    }

    public static void pop() {
        MACHINE.remove();
    }

    @Nullable
    public static BlockEntity machine() {
        return MACHINE.get();
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        Identifier id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    @Nullable
    public static <T extends Recipe<?>> T filterOne(@Nullable T recipe, @Nullable BlockEntity be) {
        return recipeBlocked(recipe, be) ? null : recipe;
    }

    public static <T extends Recipe<?>> List<T> filterList(@Nullable List<T> recipes) {
        BlockEntity be = MACHINE.get();
        if (!enabled() || recipes == null || recipes.isEmpty() || be == null) {
            return recipes;
        }
        List<T> allowed = new ArrayList<>(recipes.size());
        for (T recipe : recipes) {
            if (!recipeBlocked(recipe, be)) {
                allowed.add(recipe);
            }
        }
        return allowed;
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Identifier idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide() || level.getServer() == null) {
            return null;
        }
        // 26.1: server-side recipe access is level.getServer().getRecipeManager();
        // lookup is by recipe instance identity, so the full holder collection works.
        // RecipeHolder.id() returns ResourceKey<Recipe<?>> — unwrap to the Identifier.
        return RecipeInstanceIds.idOf(recipe, recipe.getType(), level.getServer().getRecipeManager().getRecipes(),
                holder -> holder.id().identifier());
    }
}

package net.unfamily.anotherstages.compat.pneumaticcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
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
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Stage gate for PneumaticCraft: Repressurized process machines.
 * Machines keep bare recipe values; ids are recovered from the recipe manager.
 * No owner still applies world-stage locks.
 */
public final class PneumaticCraftStageGate {
    private static final ThreadLocal<BlockEntity> ASSEMBLY_CONTROLLER = new ThreadLocal<>();

    private PneumaticCraftStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinPneumaticCraft();
    }

    public static void pushAssemblyController(@Nullable BlockEntity controller) {
        ASSEMBLY_CONTROLLER.set(controller);
    }

    public static void popAssemblyController() {
        ASSEMBLY_CONTROLLER.remove();
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    public static boolean recipeBlockedAt(
            @Nullable Recipe<?> recipe, @Nullable Level level, @Nullable BlockPos pos) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        BlockEntity be = pos != null ? level.getBlockEntity(pos) : null;
        if (be != null) {
            return recipeBlocked(recipe, be);
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForOwner(id, null, level);
    }

    public static boolean recipeBlockedWorld(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForOwner(id, null, level);
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, be.getLevel());
    }

    public static boolean holderBlockedAt(
            @Nullable RecipeHolder<?> holder, @Nullable Level level, @Nullable BlockPos pos) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        BlockEntity be = pos != null ? level.getBlockEntity(pos) : null;
        if (be != null) {
            return holderBlocked(holder, be);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
    }

    public static boolean holderBlockedWorld(@Nullable RecipeHolder<?> holder, @Nullable Level level) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
    }

    public static Optional<RecipeHolder<?>> gateHolder(
            Optional<RecipeHolder<?>> found, @Nullable BlockEntity be) {
        if (found.isPresent() && holderBlocked(found.get(), be)) {
            return Optional.empty();
        }
        return found;
    }

    public static Optional<RecipeHolder<?>> gateHolderAt(
            Optional<RecipeHolder<?>> found, @Nullable Level level, @Nullable BlockPos pos) {
        if (found.isPresent() && holderBlockedAt(found.get(), level, pos)) {
            return Optional.empty();
        }
        return found;
    }

    public static Optional<RecipeHolder<?>> gateHolderWorld(
            Optional<RecipeHolder<?>> found, @Nullable Level level) {
        if (found.isPresent() && holderBlockedWorld(found.get(), level)) {
            return Optional.empty();
        }
        return found;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> Optional<T> gateBareRecipe(
            Optional<T> found, @Nullable BlockEntity be) {
        if (found.isPresent() && recipeBlocked(found.get(), be)) {
            return Optional.empty();
        }
        return found;
    }

    public static <T extends Recipe<?>> Optional<T> gateBareRecipeAt(
            Optional<T> found, @Nullable Level level, @Nullable BlockPos pos) {
        if (found.isPresent() && recipeBlockedAt(found.get(), level, pos)) {
            return Optional.empty();
        }
        return found;
    }

    public static <T extends Recipe<?>> Collection<T> filterRecipes(
            Collection<T> recipes, @Nullable Level level) {
        if (!enabled() || recipes == null || recipes.isEmpty() || level == null) {
            return recipes;
        }
        BlockEntity controller = ASSEMBLY_CONTROLLER.get();
        List<T> kept = new ArrayList<>(recipes.size());
        boolean removed = false;
        for (T recipe : recipes) {
            boolean blocked = controller != null
                    ? recipeBlocked(recipe, controller)
                    : recipeBlockedWorld(recipe, level);
            if (blocked) {
                removed = true;
            } else {
                kept.add(recipe);
            }
        }
        return removed ? kept : recipes;
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide()) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(recipe, type, level.getRecipeManager().getAllRecipesFor(type), RecipeHolder::id);
    }
}

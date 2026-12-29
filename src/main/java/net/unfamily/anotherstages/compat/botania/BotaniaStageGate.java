package net.unfamily.anotherstages.compat.botania;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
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
import java.util.UUID;

/**
 * Stage gate for Botania Revived process machines.
 * No owner still applies world-stage locks. Item thrower UUID is used when present.
 */
public final class BotaniaStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();
    private static final ThreadLocal<UUID> SUBJECT = new ThreadLocal<>();

    private BotaniaStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinBotania();
    }

    public static void push(@Nullable BlockEntity be) {
        MACHINE.set(be);
    }

    public static void push(@Nullable BlockEntity be, @Nullable UUID subject) {
        MACHINE.set(be);
        SUBJECT.set(subject);
    }

    public static void pop() {
        MACHINE.remove();
        SUBJECT.remove();
    }

    @Nullable
    public static UUID throwerOf(@Nullable ItemEntity item) {
        if (item == null) {
            return null;
        }
        Entity owner = item.getOwner();
        return owner instanceof Player player ? player.getUUID() : null;
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        UUID subject = SUBJECT.get();
        Level level = be.getLevel();
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(holder.id(), subject, level);
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        ResourceLocation id = idOf(recipe, level);
        if (id == null) {
            return false;
        }
        UUID subject = SUBJECT.get();
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(id, subject, level);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    public static Optional<RecipeHolder<?>> gateHolder(
            Optional<RecipeHolder<?>> found, @Nullable BlockEntity be) {
        if (found.isPresent() && holderBlocked(found.get(), be)) {
            return Optional.empty();
        }
        return found;
    }

    public static List<RecipeHolder<?>> filterHolders(
            List<RecipeHolder<?>> holders, @Nullable BlockEntity be) {
        if (!enabled() || holders == null || holders.isEmpty() || be == null) {
            return holders;
        }
        List<RecipeHolder<?>> kept = new ArrayList<>(holders.size());
        boolean removed = false;
        for (RecipeHolder<?> holder : holders) {
            if (holderBlocked(holder, be)) {
                removed = true;
            } else {
                kept.add(holder);
            }
        }
        return removed ? kept : holders;
    }

    public static <T extends Recipe<?>> Collection<T> filterRecipes(
            Collection<T> recipes, @Nullable BlockEntity be) {
        if (!enabled() || recipes == null || recipes.isEmpty() || be == null) {
            return recipes;
        }
        List<T> kept = new ArrayList<>(recipes.size());
        boolean removed = false;
        for (T recipe : recipes) {
            if (recipeBlocked(recipe, be)) {
                removed = true;
            } else {
                kept.add(recipe);
            }
        }
        return removed ? kept : recipes;
    }

    @Nullable
    public static <T extends Recipe<?>> T gateBare(@Nullable T recipe, @Nullable BlockEntity be) {
        return recipe != null && recipeBlocked(recipe, be) ? null : recipe;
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

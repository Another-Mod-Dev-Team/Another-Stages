package net.unfamily.anotherstages.compat.justdirethings;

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

import java.util.UUID;

/**
 * Stage gate for Just Dire Things goo spread and fluid drop.
 * Process conversions must not start. No owner still applies world-stage locks.
 * Fluid drop uses the item thrower UUID when the owner is a player.
 */
public final class JustDireThingsStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();
    private static final ThreadLocal<UUID> SUBJECT = new ThreadLocal<>();
    private static final ThreadLocal<Level> LEVEL = new ThreadLocal<>();

    private JustDireThingsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinJustDireThings();
    }

    public static void pushMachine(@Nullable BlockEntity be) {
        MACHINE.set(be);
        LEVEL.set(be != null ? be.getLevel() : null);
        SUBJECT.remove();
    }

    public static void pushItem(@Nullable ItemEntity item) {
        MACHINE.remove();
        LEVEL.set(item != null ? item.level() : null);
        SUBJECT.set(throwerOf(item));
    }

    public static void pop() {
        MACHINE.remove();
        SUBJECT.remove();
        LEVEL.remove();
    }

    @Nullable
    public static UUID throwerOf(@Nullable ItemEntity item) {
        if (item == null) {
            return null;
        }
        Entity owner = item.getOwner();
        return owner instanceof Player player ? player.getUUID() : null;
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable BlockEntity be) {
        if (be != null) {
            return recipeBlocked(recipe, be.getLevel(), be, null);
        }
        return recipeBlocked(recipe, LEVEL.get(), MACHINE.get(), SUBJECT.get());
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable Level level) {
        return recipeBlocked(recipe, level, MACHINE.get(), SUBJECT.get());
    }

    public static boolean boundRecipeBlocked(@Nullable Recipe<?> recipe) {
        return recipeBlocked(recipe, LEVEL.get());
    }

    private static boolean recipeBlocked(
            @Nullable Recipe<?> recipe,
            @Nullable Level level,
            @Nullable BlockEntity be,
            @Nullable UUID subject) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        if (id == null) {
            return false;
        }
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(id, subject, level);
        }
        if (be != null) {
            return RecipeStageGate.isBlockedForMachine(id, be, level);
        }
        return RecipeStageGate.isBlockedForOwner(id, null, level);
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable Level level) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        UUID subject = SUBJECT.get();
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(holder.id(), subject, level);
        }
        BlockEntity be = MACHINE.get();
        if (be != null) {
            return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide()) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(
                recipe, type, level.getRecipeManager().getAllRecipesFor(type), RecipeHolder::id);
    }
}

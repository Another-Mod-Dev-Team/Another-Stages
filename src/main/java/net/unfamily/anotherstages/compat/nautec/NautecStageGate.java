package net.unfamily.anotherstages.compat.nautec;

import net.minecraft.resources.ResourceLocation;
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
 * Stage gate for NauTec 2 process machines (mod id {@code nautec}).
 * Many machines keep bare recipe values; ids are recovered from the recipe manager.
 * No owner still applies world-stage locks.
 */
public final class NautecStageGate {
    private NautecStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinNautec();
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

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, be.getLevel());
    }

    public static boolean recipeBlockedForPlayer(
            @Nullable Recipe<?> recipe, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || recipe == null || player == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForPlayer(id, player, level);
    }

    public static boolean recipeBlockedForOwner(
            @Nullable Recipe<?> recipe, @Nullable UUID owner, @Nullable Level level) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForOwner(id, owner, level);
    }

    public static boolean holderBlockedForOwner(
            @Nullable RecipeHolder<?> holder, @Nullable UUID owner, @Nullable Level level) {
        if (!enabled() || holder == null || level == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), owner, level);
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

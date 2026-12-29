package net.unfamily.anotherstages.compat.apotheosis;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Stage gate for Apotheosis player-interactive stations.
 * Salvaging / reforging / gem cutting / infusion use the interacting player.
 */
public final class ApotheosisStageGate {
    private static final ThreadLocal<Player> PLAYER = new ThreadLocal<>();

    private ApotheosisStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinApotheosis();
    }

    public static void pushPlayer(@Nullable Player player) {
        PLAYER.set(player);
    }

    public static void popPlayer() {
        PLAYER.remove();
    }

    @Nullable
    public static Player currentPlayer() {
        return PLAYER.get();
    }

    public static boolean holderBlockedForPlayer(
            @Nullable RecipeHolder<?> holder, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || holder == null || player == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(holder.id(), player, level);
    }

    public static boolean recipeBlockedForPlayer(
            @Nullable Recipe<?> recipe, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || recipe == null || player == null) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForPlayer(id, player, level);
    }

    public static <T extends Recipe<?>> List<RecipeHolder<T>> filterHolders(
            @Nullable List<RecipeHolder<T>> holders, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || holders == null || holders.isEmpty() || player == null) {
            return holders == null ? List.of() : holders;
        }
        List<RecipeHolder<T>> kept = new ArrayList<>(holders.size());
        boolean removed = false;
        for (RecipeHolder<T> holder : holders) {
            if (holderBlockedForPlayer(holder, player, level)) {
                removed = true;
            } else {
                kept.add(holder);
            }
        }
        return removed ? kept : holders;
    }

    public static <T extends Recipe<?>> Collection<RecipeHolder<T>> filterHolders(
            @Nullable Collection<RecipeHolder<T>> holders, @Nullable Player player, @Nullable Level level) {
        if (holders instanceof List<RecipeHolder<T>> list) {
            return filterHolders(list, player, level);
        }
        if (!enabled() || holders == null || holders.isEmpty() || player == null) {
            return holders == null ? List.of() : holders;
        }
        List<RecipeHolder<T>> kept = new ArrayList<>(holders.size());
        boolean removed = false;
        for (RecipeHolder<T> holder : holders) {
            if (holderBlockedForPlayer(holder, player, level)) {
                removed = true;
            } else {
                kept.add(holder);
            }
        }
        return removed ? kept : holders;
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

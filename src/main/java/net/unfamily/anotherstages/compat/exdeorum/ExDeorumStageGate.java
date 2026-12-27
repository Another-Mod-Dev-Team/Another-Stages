package net.unfamily.anotherstages.compat.exdeorum;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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

/**
 * Stage gate for Ex Deorum sieve / hammer / crucible / barrel recipes.
 * Lookups return bare recipe values; ids are recovered from the recipe map.
 * No owner still applies world-stage locks.
 */
public final class ExDeorumStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();
    private static final ThreadLocal<Player> PLAYER = new ThreadLocal<>();

    private ExDeorumStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinExDeorum();
    }

    public static void pushMachine(@Nullable BlockEntity be) {
        MACHINE.set(be);
    }

    public static void popMachine() {
        MACHINE.remove();
    }

    public static void pushPlayer(@Nullable Player player) {
        PLAYER.set(player);
    }

    public static void popPlayer() {
        PLAYER.remove();
    }

    @Nullable
    public static BlockEntity machine() {
        return MACHINE.get();
    }

    @Nullable
    public static Level contextLevel() {
        BlockEntity be = MACHINE.get();
        if (be != null && be.getLevel() != null) {
            return be.getLevel();
        }
        Player player = PLAYER.get();
        return player == null ? null : player.level();
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        Identifier id = idOf(recipe, level);
        if (id == null) {
            return false;
        }
        Player player = PLAYER.get();
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, level);
        }
        return RecipeStageGate.isBlockedForMachine(id, MACHINE.get(), level);
    }

    @Nullable
    public static <T extends Recipe<?>> T filterOne(@Nullable T recipe, @Nullable Level level) {
        return recipeBlocked(recipe, level) ? null : recipe;
    }

    public static <T extends Recipe<?>> List<T> filterList(@Nullable List<T> recipes, @Nullable Level level) {
        if (!enabled() || recipes == null || recipes.isEmpty() || level == null || level.isClientSide()) {
            return recipes;
        }
        if (MACHINE.get() == null && PLAYER.get() == null) {
            return recipes;
        }
        List<T> allowed = new ArrayList<>(recipes.size());
        for (T recipe : recipes) {
            if (!recipeBlocked(recipe, level)) {
                allowed.add(recipe);
            }
        }
        return allowed;
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Identifier idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || !(level instanceof ServerLevel server)) {
            return null;
        }
        RecipeType type = recipe.getType();
        Collection<? extends RecipeHolder<?>> holders = server.recipeAccess().recipeMap().byType(type);
        return RecipeInstanceIds.idOf(recipe, type, holders, holder -> holder.id().identifier());
    }
}

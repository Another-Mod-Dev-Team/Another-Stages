package net.unfamily.anotherstages.compat.letsdo;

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

/**
 * Let's Do suite gates (Vinery, Bakery, Brewery, Candlelight, Meadow, Farm & Charm).
 * Process machines must not start a locked recipe. Insert stays allowed.
 * Cutting Board, Woodcutter, Felting, and Blank Cake use the interacting player.
 */
public final class LetsDoStageGate {
    private LetsDoStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinLetsDo();
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    public static boolean holderBlockedForPlayer(
            @Nullable RecipeHolder<?> holder, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || holder == null || player == null) {
            return false;
        }
        if (level != null && level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(holder.id(), player, level);
    }

    public static boolean bareBlocked(@Nullable Object recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide() || !(recipe instanceof Recipe<?> value)) {
            return false;
        }
        RecipeType<?> type = value.getType();
        if (type == null) {
            return false;
        }
        var id = RecipeInstanceIds.idOf(
                recipe, type, level.getRecipeManager().getAllRecipesFor(cast(type)), RecipeHolder::id);
        return id != null && RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    public static boolean bareBlockedForPlayer(
            @Nullable Object recipe, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || recipe == null || player == null || level == null || level.isClientSide()) {
            return false;
        }
        if (!(recipe instanceof Recipe<?> value)) {
            return false;
        }
        RecipeType<?> type = value.getType();
        if (type == null) {
            return false;
        }
        var id = RecipeInstanceIds.idOf(
                recipe, type, level.getRecipeManager().getAllRecipesFor(cast(type)), RecipeHolder::id);
        return id != null && RecipeStageGate.isBlockedForPlayer(id, player, level);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType cast(RecipeType<?> type) {
        return (RecipeType) type;
    }
}

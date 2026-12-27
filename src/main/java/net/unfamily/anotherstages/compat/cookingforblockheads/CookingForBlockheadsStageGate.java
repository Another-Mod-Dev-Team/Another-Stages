package net.unfamily.anotherstages.compat.cookingforblockheads;

import net.blay09.mods.cookingforblockheads.recipe.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate for Cooking for Blockheads.
 * Cooking Table craft is player-interactive. Oven uses vanilla smelting ids.
 * Toaster uses {@code cookingforblockheads:toaster} ids. Insert stays allowed.
 */
public final class CookingForBlockheadsStageGate {
    private CookingForBlockheadsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinCookingForBlockheads();
    }

    public static boolean craftBlocked(@Nullable ResourceLocation recipeId, @Nullable Player player) {
        if (!enabled() || recipeId == null || player == null) {
            return false;
        }
        Level level = player.level();
        if (level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(recipeId, player, level);
    }

    public static boolean smeltingBlocked(@Nullable ItemStack stack, @Nullable BlockEntity oven) {
        return cookingBlocked(stack, oven, RecipeType.SMELTING)
                || cookingBlocked(stack, oven, RecipeType.SMOKING)
                || cookingBlocked(stack, oven, ModRecipes.ovenRecipeType);
    }

    public static boolean cookingBlocked(
            @Nullable ItemStack stack, @Nullable BlockEntity oven, @Nullable RecipeType<?> type) {
        if (!enabled() || stack == null || stack.isEmpty() || oven == null || type == null) {
            return false;
        }
        Level level = oven.getLevel();
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        return lookupBlocked(server, oven, stack, type);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean lookupBlocked(
            ServerLevel server, BlockEntity oven, ItemStack stack, RecipeType<?> type) {
        RecipeHolder<?> holder = (RecipeHolder<?>) server.getRecipeManager()
                .getRecipeFor((RecipeType) type, new SingleRecipeInput(stack), server)
                .orElse(null);
        return holder != null && RecipeStageGate.isBlockedForMachine(holder.id(), oven, server);
    }

    public static boolean toasterBlocked(@Nullable ItemStack stack, @Nullable BlockEntity toaster) {
        if (!enabled() || stack == null || stack.isEmpty() || toaster == null) {
            return false;
        }
        Level level = toaster.getLevel();
        if (!(level instanceof ServerLevel server) || ModRecipes.toasterRecipeType == null) {
            return false;
        }
        return server.getRecipeManager()
                .getRecipeFor(ModRecipes.toasterRecipeType, new SingleRecipeInput(stack), server)
                .map(holder -> RecipeStageGate.isBlockedForMachine(holder.id(), toaster, server))
                .orElse(false);
    }
}

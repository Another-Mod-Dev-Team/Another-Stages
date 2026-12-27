package net.unfamily.anotherstages.compat.farmersdelight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;

import java.util.Optional;

/**
 * Stage gate for Farmer's Delight process blocks.
 * Cooking Pot insert stays allowed; cooking does not start while locked.
 * Skillet insert stays allowed ({@code addItemToCook} still matches); {@code cookingTick}
 * is skipped while the campfire recipe is locked.
 * Cutting Board is player-interactive: the interacting player is the subject.
 * Dispenser cuts pass a null player and fall back to {@code MachineOwners} / world stages.
 */
public final class FarmersDelightStageGate {
    private FarmersDelightStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinFarmersDelight();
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

    /**
     * Delight addon BEs (My Nether's Delight Blazier, Expanded Delight Juicer) that do
     * not extend FD block entities: gated by {@code mixins.delight_addons} instead of
     * the base FD toggle.
     */
    public static boolean addonHolderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!AsConfig.mixinDelightAddons() || holder == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    public static boolean cuttingBlocked(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Player player) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(holder.id(), player, level);
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    public static boolean skilletCookBlocked(
            Level level, BlockPos pos, BlockState state, SkilletBlockEntity skillet) {
        if (!enabled() || skillet == null || level == null || level.isClientSide()) {
            return false;
        }
        ItemStack stored = skillet.getStoredStack();
        if (stored == null || stored.isEmpty()) {
            return false;
        }
        Optional<RecipeHolder<CampfireCookingRecipe>> recipe = level.getRecipeManager()
                .getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stored), level);
        return recipe.isPresent()
                && RecipeStageGate.isBlockedForMachine(recipe.get().id(), skillet, level);
    }
}

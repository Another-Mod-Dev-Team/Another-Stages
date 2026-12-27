package net.unfamily.anotherstages.compat.occultism;

import com.klikli_dev.occultism.common.blockentity.DimensionalMineshaftBlockEntity;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.crafting.recipe.MinerRecipe;
import com.klikli_dev.occultism.crafting.recipe.SpiritFireRecipe;
import com.klikli_dev.occultism.crafting.recipe.input.ItemHandlerRecipeInput;
import com.klikli_dev.occultism.registry.OccultismRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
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

import java.util.UUID;

/**
 * Occultism gates. Ritual start uses the casting player.
 * Spirit Fire uses the item thrower when present. Crusher / Crystallizer / Smelter
 * spirits use the tamed owner UUID. Miner uses {@code MachineOwners} on the mineshaft.
 * Insert stays allowed. No owner still applies world-stage locks.
 */
public final class OccultismStageGate {
    private OccultismStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinOccultism();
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

    public static boolean holderBlockedForMachine(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, world);
    }

    public static boolean holderBlockedForOwner(
            @Nullable RecipeHolder<?> holder, @Nullable UUID owner, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return false;
        }
        if (level != null && level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), owner, level);
    }

    @Nullable
    public static UUID spiritOwner(@Nullable SpiritEntity spirit) {
        return spirit == null ? null : spirit.getOwnerUUID();
    }

    @Nullable
    public static UUID thrower(@Nullable ItemEntity item) {
        if (item == null) {
            return null;
        }
        Entity owner = item.getOwner();
        return owner == null ? null : owner.getUUID();
    }

    public static boolean spiritFireBlocked(ItemEntity item, Level level) {
        if (!enabled() || item == null || level == null || level.isClientSide()) {
            return false;
        }
        ItemStack stack = item.getItem();
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        RecipeType<SpiritFireRecipe> type = OccultismRecipes.SPIRIT_FIRE_TYPE.get();
        return level.getRecipeManager()
                .getRecipeFor(type, new SingleRecipeInput(stack), level)
                .map(holder -> holderBlockedForOwner(holder, thrower(item), level))
                .orElse(false);
    }

    public static boolean minerBlocked(DimensionalMineshaftBlockEntity be) {
        if (!enabled() || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        ItemStack input = be.inputHandler.getStackInSlot(0);
        if (input == null || input.isEmpty()) {
            return false;
        }
        RecipeType<MinerRecipe> type = OccultismRecipes.MINER_TYPE.get();
        ItemHandlerRecipeInput recipeInput = new ItemHandlerRecipeInput(be.inputHandler);
        for (RecipeHolder<MinerRecipe> holder : level.getRecipeManager().getRecipesFor(type, recipeInput, level)) {
            if (holderBlockedForMachine(holder, be, level)) {
                return true;
            }
        }
        return false;
    }

    public static boolean idBlockedForPlayer(@Nullable ResourceLocation id, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || id == null || player == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(id, player, level);
    }
}

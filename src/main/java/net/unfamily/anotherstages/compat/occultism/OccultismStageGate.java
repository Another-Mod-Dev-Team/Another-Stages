package net.unfamily.anotherstages.compat.occultism;

import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.crafting.recipe.MinerRecipe;
import com.klikli_dev.occultism.registry.OccultismRecipes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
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
            @Nullable RecipeHolder<?> holder, @Nullable LivingEntity player, @Nullable Level level) {
        if (!enabled() || holder == null || player == null) {
            return false;
        }
        if (level != null && level.isClientSide()) {
            return false;
        }
        if (player instanceof net.minecraft.world.entity.player.Player p) {
            return RecipeStageGate.isBlockedForPlayer(holder.id(), p, level);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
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
        return RecipeStageGate.isBlockedForOwner(holder.id().identifier(), owner, level);
    }

    @Nullable
    public static UUID spiritOwner(@Nullable SpiritEntity spirit) {
        if (spirit == null) {
            return null;
        }
        EntityReference<LivingEntity> ref = spirit.getOwnerReference();
        return ref == null ? null : ref.getUUID();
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
        RecipeType<com.klikli_dev.occultism.crafting.recipe.SpiritFireRecipe> type =
                OccultismRecipes.SPIRIT_FIRE_TYPE.get();
        return level instanceof net.minecraft.server.level.ServerLevel server
                && server.recipeAccess()
                        .getRecipeFor(type, new SingleRecipeInput(stack), server)
                        .map(holder -> holderBlockedForOwner(holder, thrower(item), server))
                        .orElse(false);
    }

    public static boolean minerBlocked(BlockEntity be, ItemStack input) {
        if (!enabled() || be == null || input == null || input.isEmpty()) {
            return false;
        }
        Level level = be.getLevel();
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)) {
            return false;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        RecipeType<MinerRecipe> type = OccultismRecipes.MINER_TYPE.get();
        for (RecipeHolder<MinerRecipe> holder : server.recipeAccess().recipeMap().byType(type)) {
            if (holder.value().matches(recipeInput, server) && holderBlockedForMachine(holder, be, server)) {
                return true;
            }
        }
        return false;
    }

    public static boolean idBlockedForPlayer(@Nullable Identifier id, @Nullable net.minecraft.world.entity.player.Player player, @Nullable Level level) {
        if (!enabled() || id == null || player == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(id, player, level);
    }
}

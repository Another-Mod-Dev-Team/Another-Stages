package net.unfamily.anotherstages.compat.mysticalagriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Mystical Agriculture process machines: returning null from {@code getActiveRecipe}
 * prevents progress. Insert stays allowed. No owner still applies world-stage locks.
 * Enchanter is a player GUI: subject is the interacting player when known, else the
 * claimed {@code MachineOwners} UUID on the Enchanter block.
 */
public final class MysticalAgricultureStageGate {
    private MysticalAgricultureStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinMysticalAgriculture();
    }

    @Nullable
    public static <T> T filterActive(@Nullable T recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return recipe;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return recipe;
        }
        ResourceLocation id = MysticalAgricultureRecipeIds.idOf(recipe, level);
        if (id != null && RecipeStageGate.isBlockedForMachine(id, be, level)) {
            return null;
        }
        return recipe;
    }

    public static boolean enchanterBlocked(@Nullable RecipeHolder<?> holder, @Nullable Level level, @Nullable BlockPos pos) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        BlockEntity be = pos != null ? level.getBlockEntity(pos) : null;
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    public static boolean enchanterBlockedForPlayer(
            @Nullable RecipeHolder<?> holder, @Nullable Player player, @Nullable Level level, @Nullable BlockPos pos) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        if (player != null && RecipeStageGate.isBlockedForPlayer(holder.id(), player, level)) {
            return true;
        }
        BlockEntity be = pos != null ? level.getBlockEntity(pos) : null;
        UUID owner = MachineOwners.get(be);
        return RecipeStageGate.isBlockedForOwner(holder.id(), owner, level);
    }
}

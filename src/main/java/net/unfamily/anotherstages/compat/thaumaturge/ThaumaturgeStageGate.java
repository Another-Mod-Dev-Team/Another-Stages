package net.unfamily.anotherstages.compat.thaumaturge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Thaumaturge gates. Insert stays allowed. Process machines must not start a locked recipe.
 * Arcane Workbench / Infusion start / Salis Mundus dust use the interacting player.
 * Crucible uses the throwing player when present, else {@code MachineOwners} / world stages.
 * No owner still applies world-stage locks.
 */
public final class ThaumaturgeStageGate {
    private ThaumaturgeStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinThaumaturge();
    }

    public static boolean blockedRecipe(
            @Nullable Object recipe, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || recipe == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = ThaumaturgeRecipeIds.idOf(recipe, world);
        if (id == null) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, world);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }

    public static boolean blockedHolder(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = ThaumaturgeRecipeIds.idOfHolder(holder);
        if (id == null) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, world);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }

    public static boolean blockedId(
            @Nullable ResourceLocation id, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || id == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, world);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }
}

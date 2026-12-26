package net.unfamily.anotherstages.compat.forestry;

import forestry.api.core.machines.IFabricatorSmeltingRecipe;
import forestry.api.core.machines.IForestryRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import forestry.core.platform.util.RecipeUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import net.unfamily.anotherstages.recipe.StageRecipeHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Shared Forestry CE stage checks. Worktable uses vanilla crafting holders and the
 * interacting player. Process machines recover the {@code RecipeHolder} id from the
 * bare Forestry recipe and use {@link RecipeStageGate#isBlockedForMachine}
 * (no owner still applies locks).
 *
 * <p>Worktable result slots recompute on the client. Server-only
 * {@code RecipeBlockBridge} cannot resolve a {@code RecipeHolder} on the client,
 * so {@code outputs} / {@code inputs} / {@code recipe_types} would never match.
 * Client preview therefore uses {@link StageRecipeHandler#findActiveRulesClient}
 * with the selected holder.</p>
 */
public final class ForestryStageGate {
    private ForestryStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinForestry();
    }

    public static boolean blockedRecipe(@Nullable IForestryRecipe recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        RecipeHolder<?> holder = ForestryRecipeIds.holderOn(level, recipe);
        if (holder == null || holder.id() == null) {
            return true;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }

    /**
     * Thermionic Fabricator melt gate. {@code trySmelting} runs from {@code serverTick}
     * and never goes through {@code getRecipe}. Match the same first melting recipe
     * Forestry uses, then lock on the {@code RecipeHolder} id. JEI has no
     * fabricator-smelting category; the machine lock still applies.
     */
    public static boolean blockedMelting(@Nullable ItemStack input, @Nullable BlockEntity be) {
        if (!enabled() || input == null || input.isEmpty() || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null) {
            return false;
        }
        RecipeManager manager = level.getRecipeManager();
        IFabricatorSmeltingRecipe melting = RecipeUtils.getFabricatorMeltingRecipe(manager, input);
        if (blockedRecipe(melting, be)) {
            return true;
        }
        RecipeHolder<IFabricatorSmeltingRecipe> holder = firstMeltingHolder(manager, input);
        if (holder == null) {
            return false;
        }
        if (RecipeStageGate.isBlockedForMachine(holder.id(), be, level)) {
            return true;
        }
        return blockedRecipe(holder.value(), be);
    }

    public static boolean blockedHolder(
            @Nullable RecipeHolder<?> holder, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level useLevel = level != null ? level : (player != null ? player.level() : null);
        if (useLevel != null && useLevel.isClientSide()) {
            return blockedHolderClient(holder);
        }
        if (player == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(holder.id(), player, useLevel);
    }

    /**
     * Tile-side Worktable check. Client preview uses the selected holder + client
     * stages; server uses the machine/owner gate (slot pickup still uses the player).
     */
    public static boolean blockedWorktableTile(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level useLevel = level != null ? level : (be != null ? be.getLevel() : null);
        if (useLevel != null && useLevel.isClientSide()) {
            return blockedHolderClient(holder);
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, useLevel);
    }

    private static boolean blockedHolderClient(RecipeHolder<?> holder) {
        ResourceLocation id = holder.id();
        if (id == null) {
            return false;
        }
        return !StageRecipeHandler.findActiveRulesClient(id, holder).isEmpty();
    }

    @Nullable
    private static RecipeHolder<IFabricatorSmeltingRecipe> firstMeltingHolder(
            RecipeManager manager, ItemStack input) {
        for (RecipeHolder<IFabricatorSmeltingRecipe> holder :
                manager.getAllRecipesFor(FactoryRecipeTypes.FABRICATOR_SMELTING.type())) {
            IFabricatorSmeltingRecipe recipe = holder.value();
            if (recipe != null && recipe.ingredient() != null && recipe.ingredient().test(input)) {
                return holder;
            }
        }
        return null;
    }
}

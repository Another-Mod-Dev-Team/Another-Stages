package net.unfamily.anotherstages.compat.createbigcannons;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.mixin.compat.createbigcannons.BlockRecipesManagerAccessor;
import net.unfamily.anotherstages.mixin.compat.createbigcannons.CannonCastRecipesAccessor;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastingRecipe;

import java.util.Map;

/**
 * Stage gate helpers for Create Big Cannons.
 * <p>
 * CBC "block recipes" ({@code createbigcannons/block_recipes/*.json}: cannon casting,
 * built-up heating, drill boring) do not live in the vanilla {@code RecipeManager} —
 * they are loaded by CBC's own reload listener into a private id → recipe map and
 * matched in-world by {@code BlockRecipe#matches(Level, BlockPos)}. The datapack id is
 * recovered by identity-scanning that map (small: &lt;100 entries, cold path).
 * <p>
 * Melting (basin foundry) goes through Create's {@code BasinOperatingBlockEntity}
 * pipeline and is covered by the Create base gate; munition assembly (fuzing, tracer,
 * cartridge, filling, removal) is vanilla crafting / Create deployer and is covered by
 * the vanilla crafting and deployer gates.
 */
public final class CbcStageGate {
    private CbcStageGate() {}

    /**
     * Identity-reverse a CBC block recipe instance to its datapack id.
     */
    @Nullable
    public static ResourceLocation blockRecipeId(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        Map<ResourceLocation, ?> byName = BlockRecipesManagerAccessor.anotherStages$getByName();
        for (Map.Entry<ResourceLocation, ?> entry : byName.entrySet()) {
            if (entry.getValue() == recipe) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Machine gate: true when the block recipe's stage lock applies for this block entity.
     */
    public static boolean isBlockRecipeBlocked(
            @Nullable Object recipe, @Nullable BlockEntity be, @Nullable Level level) {
        if (recipe == null || be == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = blockRecipeId(recipe);
        if (id == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    /**
     * True when the cast's resolved per-layer recipes contain a stage-locked one.
     * The map lives on the controller cast BE (empty on non-controller parts); typed as
     * {@link CannonCastingRecipe} values via the accessor.
     */
    public static boolean anyCastRecipeBlocked(Object cast, @Nullable Level level) {
        if (!(cast instanceof CannonCastRecipesAccessor accessor) || level == null || level.isClientSide()) {
            return false;
        }
        Map<?, CannonCastingRecipe> recipes = accessor.anotherStages$getRecipes();
        if (recipes == null || recipes.isEmpty()) {
            return false;
        }
        BlockEntity be = (BlockEntity) cast;
        for (CannonCastingRecipe recipe : recipes.values()) {
            if (isBlockRecipeBlocked(recipe, be, level)) {
                return true;
            }
        }
        return false;
    }
}

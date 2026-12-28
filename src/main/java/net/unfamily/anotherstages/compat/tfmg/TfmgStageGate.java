package net.unfamily.anotherstages.compat.tfmg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate helpers for Create: The Factory Must Grow (community edition).
 * <p>
 * TFMG machines resolve their own custom recipe types through
 * {@code RecipeManager.CachedCheck} or Create {@code RecipeFinder} and keep the bare
 * recipe value in a {@code currentRecipe} / {@code recipe} field, so ids are recovered
 * through {@link RecipeInstanceIds} on the per-type holder lists — never a full
 * RecipeManager scan.
 * <p>
 * Process machines (coke oven, blast stove, blast furnace, casting basin,
 * distillation tower, winding machine, vat, polarizer) are autonomous: gating prevents
 * the recipe from being acquired, so no cook/progress starts and no output is rolled.
 * No owner is normal — the Library bridge still applies stage locks with
 * {@code ownerUuid == null}.
 */
public final class TfmgStageGate {
    private TfmgStageGate() {}

    /**
     * Resolve a TFMG recipe instance back to its datapack id for the given recipe type.
     */
    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(
            @Nullable Recipe<?> recipe, @Nullable RecipeType<?> type, @Nullable Level level) {
        if (recipe == null || type == null || level == null || level.isClientSide()) {
            return null;
        }
        var manager = level.getRecipeManager();
        return RecipeInstanceIds.idOf(
                recipe, type, manager.getAllRecipesFor((RecipeType) type), RecipeHolder::id);
    }

    /**
     * Machine gate: true when the recipe's stage lock applies for this block entity.
     */
    public static boolean isRecipeBlocked(
            @Nullable Recipe<?> recipe,
            @Nullable RecipeType<?> type,
            @Nullable BlockEntity be,
            @Nullable Level level) {
        if (recipe == null || type == null || be == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, type, level);
        if (id == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(id, be, level);
    }
}

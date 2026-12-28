package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.utils.CraftingUtils;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * StoneWork Factory craft / saw modes resolve vanilla crafting recipes through
 * {@code CraftingUtils.findOutput}: it iterates {@code getRecipesWithSize} and returns
 * the first {@code matches} recipe. Filtering that candidate list while the factory is
 * bound ({@code process} pushed the machine) makes a locked crafting recipe unmatchable,
 * so the process does not start.
 */
@Mixin(value = CraftingUtils.class, remap = false)
public abstract class CraftingUtilsMixin {
    @ModifyExpressionValue(
            method = "findOutput",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/buuz135/industrial/utils/CraftingUtils;getRecipesWithSize(ILnet/minecraft/world/level/Level;)Ljava/util/List;",
                    remap = false))
    private static List<CraftingRecipe> anotherStages$gateRecipes(
            List<CraftingRecipe> recipes, int size, Level level) {
        BlockEntity machine = IndustrialForegoingStageGate.machine();
        if (machine == null || recipes == null || recipes.isEmpty()) {
            return recipes;
        }
        recipes.removeIf(recipe -> IndustrialForegoingStageGate.recipeBlocked(recipe, machine));
        return recipes;
    }
}

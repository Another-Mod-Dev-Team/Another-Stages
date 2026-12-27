package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AutoWorkbenchLogic;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.List;

/** Auto Workbench: hide stage-locked blueprint recipes so crafting does not start. */
@Pseudo
@Mixin(value = AutoWorkbenchLogic.class, remap = false)
public abstract class AutoWorkbenchLogicMixin {
    @WrapMethod(method = "getAvailableRecipes", remap = false)
    private static List<RecipeHolder<BlueprintCraftingRecipe>> anotherStages$gateRecipes(
            Level level, AutoWorkbenchLogic.State state, Operation<List<RecipeHolder<BlueprintCraftingRecipe>>> original) {
        return ImmersiveEngineeringStageGate.filterHolders(original.call(level, state));
    }
}

package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.hrznstudio.titanium.util.RecipeUtil;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.List;

/** Filter stage-locked Industrial Foregoing recipes while a machine context is bound. */
@Pseudo
@Mixin(value = RecipeUtil.class, remap = false)
public abstract class TitaniumRecipeUtilMixin {
    @WrapMethod(method = "getRecipes", remap = false)
    private static <T extends Recipe<?>> List<T> anotherStages$gateRecipes(
            Level level, RecipeType<T> type, Operation<List<T>> original) {
        return IndustrialForegoingStageGate.filterList(original.call(level, type));
    }

    @WrapMethod(method = "getSmelingRecipeFor", remap = false)
    private static SmeltingRecipe anotherStages$gateSmelting(
            Level level, ItemStack stack, Operation<SmeltingRecipe> original) {
        SmeltingRecipe recipe = original.call(level, stack);
        BlockEntity machine = IndustrialForegoingStageGate.machine();
        if (recipe != null && machine != null && IndustrialForegoingStageGate.recipeBlocked(recipe, machine)) {
            return null;
        }
        return recipe;
    }
}

package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.farm_and_charm.core.block.entity.CookingPotBlockEntity;
import net.satisfy.farm_and_charm.core.recipe.CookingPotRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.List;

/** Cooking Pot: a locked recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = CookingPotBlockEntity.class, remap = false)
public abstract class FarmAndCharmCookingPotBlockEntityMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private CookingPotRecipe anotherStages$gate(
            List<RecipeHolder<CookingPotRecipe>> recipes,
            NonNullList<ItemStack> inventory,
            Operation<CookingPotRecipe> original) {
        CookingPotRecipe recipe = original.call(recipes, inventory);
        if (recipe != null && LetsDoStageGate.bareBlocked(recipe, (BlockEntity) (Object) this)) {
            return null;
        }
        return recipe;
    }
}

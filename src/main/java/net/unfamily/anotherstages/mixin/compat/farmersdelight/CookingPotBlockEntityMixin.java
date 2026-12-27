package net.unfamily.anotherstages.mixin.compat.farmersdelight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.inventory.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.Optional;

/** Cooking Pot: hide a stage-locked recipe so cooking does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = CookingPotBlockEntity.class, remap = false)
public abstract class CookingPotBlockEntityMixin {
    @WrapMethod(
            method =
                    "getMatchingRecipe(Lvectorwing/farmersdelight/common/block/entity/inventory/RecipeWrapper;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<CookingPotRecipe>> anotherStages$gateMatching(
            RecipeWrapper inventory, ServerLevel level, Operation<Optional<RecipeHolder<CookingPotRecipe>>> original) {
        Optional<RecipeHolder<CookingPotRecipe>> recipe = original.call(inventory, level);
        if (recipe.isPresent()
                && FarmersDelightStageGate.holderBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

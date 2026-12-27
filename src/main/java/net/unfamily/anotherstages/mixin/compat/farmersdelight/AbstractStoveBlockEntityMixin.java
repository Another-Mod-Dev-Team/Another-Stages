package net.unfamily.anotherstages.mixin.compat.farmersdelight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * FD Abstract Stove (and mod subclasses: End's Delight End Stove, My Nether's Delight
 * Nether Stove): a stage-locked cooking recipe does not cook or output the result.
 * Placing the item on the stove stays allowed; the item just sits there while locked.
 * {@code cookAndOutputItems} only outputs when {@code getCookingRecipe} is present,
 * so returning empty keeps the item in place without ejecting it.
 */
@Pseudo
@Mixin(value = vectorwing.farmersdelight.common.block.entity.AbstractStoveBlockEntity.class, remap = false)
public abstract class AbstractStoveBlockEntityMixin {
    @WrapMethod(
            method =
                    "getCookingRecipe(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<? extends AbstractCookingRecipe>> anotherStages$gateCookingRecipe(
            ItemStack stack, Operation<Optional<RecipeHolder<? extends AbstractCookingRecipe>>> original) {
        Optional<RecipeHolder<? extends AbstractCookingRecipe>> recipe = original.call(stack);
        if (recipe.isPresent()
                && FarmersDelightStageGate.holderBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

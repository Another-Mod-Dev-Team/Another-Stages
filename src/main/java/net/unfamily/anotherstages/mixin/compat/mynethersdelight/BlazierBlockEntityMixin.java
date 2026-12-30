package net.unfamily.anotherstages.mixin.compat.mynethersdelight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.soytutta.mynethersdelight.common.block.BlazierBlock;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * My Nether's Delight Blazier (nether furnace-style cooker): a stage-locked cooking
 * recipe does not cook or consume the input. {@code cookTick} only advances when
 * {@code getRecipeFor} is present, so returning empty keeps the item in place.
 */
@Pseudo
@Mixin(value = com.soytutta.mynethersdelight.common.block.entity.BlazierBlockEntity.class, remap = false)
public abstract class BlazierBlockEntityMixin {
    @WrapMethod(
            method =
                    "getRecipeFor(Lnet/minecraft/world/item/crafting/SingleRecipeInput;Lcom/soytutta/mynethersdelight/common/block/BlazierBlock$HeatLevel;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<? extends AbstractCookingRecipe>> anotherStages$gateRecipeFor(
            SingleRecipeInput input,
            BlazierBlock.HeatLevel heatLevel,
            Level level,
            Operation<Optional<RecipeHolder<? extends AbstractCookingRecipe>>> original) {
        Optional<RecipeHolder<? extends AbstractCookingRecipe>> recipe = original.call(input, heatLevel, level);
        if (recipe.isPresent()
                && FarmersDelightStageGate.addonHolderBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

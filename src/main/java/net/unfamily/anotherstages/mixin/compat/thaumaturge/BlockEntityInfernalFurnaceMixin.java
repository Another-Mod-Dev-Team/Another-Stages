package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Infernal Furnace uses vanilla smelting ids. Locked recipes do not start; insert stays allowed. */
@Pseudo
@Mixin(value = BlockEntityInfernalFurnace.class, remap = false)
public abstract class BlockEntityInfernalFurnaceMixin {
    @WrapMethod(method = "getCookingRecipe", remap = false)
    private Optional<AbstractCookingRecipe> anotherStages$gateCooking(
            ItemStack stack, Operation<Optional<AbstractCookingRecipe>> original) {
        Optional<AbstractCookingRecipe> recipe = original.call(stack);
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe.isPresent()
                && ThaumaturgeStageGate.blockedRecipe(recipe.get(), be, be.getLevel(), null)) {
            return Optional.empty();
        }
        return recipe;
    }
}

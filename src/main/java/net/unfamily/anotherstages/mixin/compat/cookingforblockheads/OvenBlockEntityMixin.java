package net.unfamily.anotherstages.mixin.compat.cookingforblockheads;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.blay09.mods.cookingforblockheads.block.entity.OvenBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.cookingforblockheads.CookingForBlockheadsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Oven: hide a stage-locked smelting result so cooking does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = OvenBlockEntity.class, remap = false)
public abstract class OvenBlockEntityMixin {
    @WrapMethod(method = "getSmeltingResult(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", remap = false)
    private ItemStack anotherStages$gateSmelting(ItemStack stack, Operation<ItemStack> original) {
        if (CookingForBlockheadsStageGate.smeltingBlocked(stack, (BlockEntity) (Object) this)) {
            return ItemStack.EMPTY;
        }
        return original.call(stack);
    }

    @WrapMethod(
            method =
                    "getSmeltingResult(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;)Lnet/minecraft/world/item/ItemStack;",
            remap = false)
    private <T extends RecipeInput> ItemStack anotherStages$gateSmeltingTyped(
            RecipeType<? extends Recipe<T>> type, T input, Operation<ItemStack> original) {
        ItemStack stack = input != null && input.size() > 0 ? input.getItem(0) : ItemStack.EMPTY;
        if (CookingForBlockheadsStageGate.cookingBlocked(stack, (BlockEntity) (Object) this, type)) {
            return ItemStack.EMPTY;
        }
        return original.call(type, input);
    }
}

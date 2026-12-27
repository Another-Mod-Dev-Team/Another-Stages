package net.unfamily.anotherstages.mixin.compat.cookingforblockheads;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.unfamily.anotherstages.compat.cookingforblockheads.CookingForBlockheadsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Cooking Table: refuse a stage-locked craft for the interacting player. */
@Pseudo
@Mixin(value = KitchenMenu.class, remap = false)
public abstract class KitchenMenuMixin {
    @WrapMethod(
            method =
                    "craft(Lnet/minecraft/world/item/crafting/display/RecipeDisplayId;Lnet/minecraft/core/NonNullList;ZZ)V",
            remap = false)
    private void anotherStages$gateCraft(
            RecipeDisplayId recipeId,
            NonNullList<ItemStack> lockedInputs,
            boolean stack,
            boolean usePlayerInventory,
            Operation<Void> original) {
        KitchenMenu self = (KitchenMenu) (Object) this;
        if (CookingForBlockheadsStageGate.craftBlocked(recipeId, self.player)) {
            return;
        }
        original.call(recipeId, lockedInputs, stack, usePlayerInventory);
    }
}

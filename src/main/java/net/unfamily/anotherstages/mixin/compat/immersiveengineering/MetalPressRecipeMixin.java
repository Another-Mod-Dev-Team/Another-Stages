package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked MetalPressRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = MetalPressRecipe.class, remap = false)
public abstract class MetalPressRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/item/crafting/RecipeHolder;", remap = false)
    private static RecipeHolder<MetalPressRecipe> anotherStages$gateFind(ItemStack mold, ItemStack input, Level level, Operation<RecipeHolder<MetalPressRecipe>> original) {
        return ImmersiveEngineeringStageGate.filterHolder(original.call(mold, input, level));
    }
}

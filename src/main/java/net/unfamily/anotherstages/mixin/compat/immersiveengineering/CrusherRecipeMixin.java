package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked CrusherRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = CrusherRecipe.class, remap = false)
public abstract class CrusherRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;", remap = false)
    private static RecipeHolder<CrusherRecipe> anotherStages$gateFind(Level level, ItemStack stack, Operation<RecipeHolder<CrusherRecipe>> original) {
        return ImmersiveEngineeringStageGate.filterHolder(original.call(level, stack));
    }
}

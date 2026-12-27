package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** Drop a stage-locked BottlingMachineRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = BottlingMachineRecipe.class, remap = false)
public abstract class BottlingMachineRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/neoforged/neoforge/fluids/FluidStack;[Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;", remap = false)
    private static RecipeHolder<BottlingMachineRecipe> anotherStages$gateFind(Level level, FluidStack fluid, ItemStack[] items, Operation<RecipeHolder<BottlingMachineRecipe>> original) {
        return ImmersiveEngineeringStageGate.filterHolder(original.call(level, fluid, items));
    }
}

package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.RefineryRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** Drop a stage-locked RefineryRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = RefineryRecipe.class, remap = false)
public abstract class RefineryRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;", remap = false)
    private static RecipeHolder<RefineryRecipe> anotherStages$gateFind(Level level, FluidStack a, FluidStack b, ItemStack catalyst, Operation<RecipeHolder<RefineryRecipe>> original) {
        return ImmersiveEngineeringStageGate.filterHolder(original.call(level, a, b, catalyst));
    }
}

package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked CokeOvenRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = CokeOvenRecipe.class, remap = false)
public abstract class CokeOvenRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lblusunrize/immersiveengineering/api/crafting/CokeOvenRecipe;", remap = false)
    private static CokeOvenRecipe anotherStages$gateFind0(Level level, ItemStack stack, Operation<CokeOvenRecipe> original) {
        return ImmersiveEngineeringStageGate.filterRecipe(original.call(level, stack));
    }
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lblusunrize/immersiveengineering/api/crafting/CokeOvenRecipe;)Lblusunrize/immersiveengineering/api/crafting/CokeOvenRecipe;", remap = false)
    private static CokeOvenRecipe anotherStages$gateFind1(Level level, ItemStack stack, CokeOvenRecipe previous, Operation<CokeOvenRecipe> original) {
        return ImmersiveEngineeringStageGate.filterRecipe(original.call(level, stack, previous));
    }
}

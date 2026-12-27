package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked AlloyRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = AlloyRecipe.class, remap = false)
public abstract class AlloyRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lblusunrize/immersiveengineering/api/crafting/AlloyRecipe;)Lblusunrize/immersiveengineering/api/crafting/AlloyRecipe;", remap = false)
    private static AlloyRecipe anotherStages$gateFind0(Level level, ItemStack a, ItemStack b, AlloyRecipe previous, Operation<AlloyRecipe> original) {
        return ImmersiveEngineeringStageGate.filterRecipe(original.call(level, a, b, previous));
    }
}

package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.SawmillRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked SawmillRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = SawmillRecipe.class, remap = false)
public abstract class SawmillRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lblusunrize/immersiveengineering/api/crafting/SawmillRecipe;", remap = false)
    private static SawmillRecipe anotherStages$gateFind0(Level level, ItemStack stack, Operation<SawmillRecipe> original) {
        return ImmersiveEngineeringStageGate.filterRecipe(original.call(level, stack));
    }
}

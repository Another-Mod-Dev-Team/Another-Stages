package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked ClocheRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = ClocheRecipe.class, remap = false)
public abstract class ClocheRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lblusunrize/immersiveengineering/api/crafting/ClocheRecipe;)Lblusunrize/immersiveengineering/api/crafting/ClocheRecipe;", remap = false)
    private static ClocheRecipe anotherStages$gateFind0(Level level, ItemStack seed, ItemStack soil, ClocheRecipe previous, Operation<ClocheRecipe> original) {
        return ImmersiveEngineeringStageGate.filterRecipe(original.call(level, seed, soil, previous));
    }
}

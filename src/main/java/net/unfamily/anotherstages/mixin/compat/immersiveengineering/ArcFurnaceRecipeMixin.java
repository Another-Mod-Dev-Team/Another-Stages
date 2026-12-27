package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

/** Drop a stage-locked ArcFurnaceRecipe while a machine tick is bound. */
@Pseudo
@Mixin(value = ArcFurnaceRecipe.class, remap = false)
public abstract class ArcFurnaceRecipeMixin {
    @WrapMethod(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/NonNullList;)Lnet/minecraft/world/item/crafting/RecipeHolder;", remap = false)
    private static RecipeHolder<ArcFurnaceRecipe> anotherStages$gateFind(Level level, ItemStack input, NonNullList<ItemStack> additives, Operation<RecipeHolder<ArcFurnaceRecipe>> original) {
        return ImmersiveEngineeringStageGate.filterHolder(original.call(level, input, additives));
    }
}

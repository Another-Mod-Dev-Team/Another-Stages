package net.unfamily.anotherstages.mixin.compat.justdirethings;

import com.direwolf20.justdirethings.datagen.recipes.FluidDropRecipe;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.justdirethings.JustDireThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fluid drop match. The caller (item tick or Dyna fluid mixer) binds the subject
 * before this runs. A locked recipe does not convert.
 */
@Pseudo
@Mixin(value = FluidDropRecipe.class, remap = false)
public abstract class FluidDropRecipeMixin {
    @ModifyReturnValue(
            method = "matches(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("RETURN"),
            remap = false)
    private boolean anotherStages$gate(boolean matched, BlockState state, ItemStack stack) {
        if (!matched) {
            return false;
        }
        return !JustDireThingsStageGate.boundRecipeBlocked((FluidDropRecipe) (Object) this);
    }
}

package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.PressureForgeBlockEntity;
import com.breakinblocks.nautec.content.recipes.PressureForgingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Pressure Forge: {@code currentRecipe} returns null while locked, so forging
 * never starts and progress resets. Insert stays allowed.
 */
@Pseudo
@Mixin(value = PressureForgeBlockEntity.class, remap = false)
public abstract class PressureForgeBlockEntityMixin {
    @WrapMethod(method = "currentRecipe", remap = false)
    private PressureForgingRecipe anotherStages$gateCurrentRecipe(
            ServerLevel level, Operation<PressureForgingRecipe> original) {
        PressureForgingRecipe recipe = original.call(level);
        return NautecStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this) ? null : recipe;
    }
}

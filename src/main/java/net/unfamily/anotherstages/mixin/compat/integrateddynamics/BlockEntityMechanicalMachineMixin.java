package net.unfamily.anotherstages.mixin.compat.integrateddynamics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.integrateddynamics.IntegratedDynamicsStageGate;
import org.cyclops.integrateddynamics.core.blockentity.BlockEntityMechanicalMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Mechanical Squeezer / Mechanical Drying Basin inherit {@code getCurrentRecipe} from this class.
 * Hide a stage-locked recipe so {@code hasWork} and the ticker do not start the process.
 */
@Pseudo
@Mixin(value = BlockEntityMechanicalMachine.class, remap = false)
public abstract class BlockEntityMechanicalMachineMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    @SuppressWarnings("unchecked")
    private Optional<RecipeHolder<Recipe<?>>> anotherStages$gateCurrentRecipe(
            Operation<Optional<RecipeHolder<Recipe<?>>>> original) {
        return (Optional<RecipeHolder<Recipe<?>>>) (Optional<?>)
                IntegratedDynamicsStageGate.filterHolder(
                        (Optional<RecipeHolder<Recipe<?>>>) (Optional<?>) original.call(),
                        (BlockEntity) (Object) this);
    }
}

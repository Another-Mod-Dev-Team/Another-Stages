package net.unfamily.anotherstages.mixin.compat.integrateddynamics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.integrateddynamics.IntegratedDynamicsStageGate;
import org.cyclops.integrateddynamics.blockentity.BlockEntitySqueezer;
import org.cyclops.integrateddynamics.core.recipe.type.RecipeSqueezer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Manual Squeezer: hide a stage-locked recipe so the squeeze does not start. */
@Pseudo
@Mixin(value = BlockEntitySqueezer.class, remap = false)
public abstract class BlockEntitySqueezerMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    private Optional<RecipeHolder<RecipeSqueezer>> anotherStages$gateCurrentRecipe(
            Operation<Optional<RecipeHolder<RecipeSqueezer>>> original) {
        return IntegratedDynamicsStageGate.filterHolder(original.call(), (BlockEntity) (Object) this);
    }
}

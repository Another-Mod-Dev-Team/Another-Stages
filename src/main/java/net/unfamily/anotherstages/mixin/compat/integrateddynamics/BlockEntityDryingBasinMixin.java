package net.unfamily.anotherstages.mixin.compat.integrateddynamics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.integrateddynamics.IntegratedDynamicsStageGate;
import org.cyclops.integrateddynamics.blockentity.BlockEntityDryingBasin;
import org.cyclops.integrateddynamics.core.recipe.type.RecipeDryingBasin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Drying Basin: refuse process start when the basin recipe is stage-locked. */
@Pseudo
@Mixin(value = BlockEntityDryingBasin.class, remap = false)
public abstract class BlockEntityDryingBasinMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    private Optional<RecipeHolder<RecipeDryingBasin>> anotherStages$gateCurrentRecipe(
            Operation<Optional<RecipeHolder<RecipeDryingBasin>>> original) {
        return IntegratedDynamicsStageGate.filterHolder(original.call(), (BlockEntity) (Object) this);
    }
}

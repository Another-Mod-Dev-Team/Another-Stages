package net.unfamily.anotherstages.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.oritech.OritechStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rearth.oritech.block.base.entity.FluidMultiblockGeneratorBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;

import java.util.Optional;

/** Fluid generators override {@code getRecipe()} and are not covered by the parent mixin. */
@Pseudo
@Mixin(value = FluidMultiblockGeneratorBlockEntity.class, remap = false)
public abstract class FluidMultiblockGeneratorBlockEntityMixin {
    @WrapMethod(method = "getRecipe()Ljava/util/Optional;", remap = false)
    private Optional<RecipeHolder<OritechRecipe>> anotherStages$gateGetRecipe(
            Operation<Optional<RecipeHolder<OritechRecipe>>> original) {
        return OritechStageGate.filterHolder(original.call(), (BlockEntity) (Object) this);
    }
}

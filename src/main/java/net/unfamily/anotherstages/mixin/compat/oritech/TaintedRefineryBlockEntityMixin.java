package net.unfamily.anotherstages.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.oritech.OritechStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rearth.oritech.block.entity.processing.TaintedRefineryBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;

import java.util.Optional;

/** Override of {@code getRecipe()} is not covered by the parent mixin. */
@Pseudo
@Mixin(value = TaintedRefineryBlockEntity.class, remap = false)
public abstract class TaintedRefineryBlockEntityMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private Optional<RecipeHolder<OritechRecipe>> anotherStages$gateGetRecipe(
            Operation<Optional<RecipeHolder<OritechRecipe>>> original) {
        return OritechStageGate.filterHolder(original.call(), (BlockEntity) (Object) this);
    }
}

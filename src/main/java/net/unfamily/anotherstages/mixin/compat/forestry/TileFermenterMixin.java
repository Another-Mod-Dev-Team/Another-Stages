package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.api.core.machines.IFermenterRecipe;
import forestry.core.content.machines.tiles.FermenterBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Forestry Fermenter: refuse process start when the fermenter recipe is stage-locked. */
@Pseudo
@Mixin(value = FermenterBlockEntity.class, remap = false)
public abstract class TileFermenterMixin {
    @Shadow(remap = false)
    private IFermenterRecipe currentRecipe;

    @WrapMethod(method = "hasWork", remap = false)
    private boolean anotherStages$gateHasWork(Operation<Boolean> original) {
        boolean work = original.call();
        return work && !ForestryStageGate.blockedRecipe(currentRecipe, (BlockEntity) (Object) this);
    }

    @WrapMethod(method = "workCycle", remap = false)
    private boolean anotherStages$gateWorkCycle(Operation<Boolean> original) {
        if (ForestryStageGate.blockedRecipe(currentRecipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call();
    }
}

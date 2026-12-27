package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CokeOvenLogic;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Coke Oven: hide a stage-locked recipe so processing does not start. */
@Pseudo
@Mixin(value = CokeOvenLogic.class, remap = false)
public abstract class CokeOvenLogicMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private CokeOvenRecipe anotherStages$gateRecipe(
            IMultiblockContext<CokeOvenLogic.State> ctx, Operation<CokeOvenRecipe> original) {
        ImmersiveEngineeringStageGate.push(ctx);
        try {
            return ImmersiveEngineeringStageGate.filterRecipe(original.call(ctx));
        } finally {
            ImmersiveEngineeringStageGate.pop();
        }
    }
}

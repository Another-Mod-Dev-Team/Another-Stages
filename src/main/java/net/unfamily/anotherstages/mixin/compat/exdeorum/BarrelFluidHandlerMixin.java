package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import thedarkcolour.exdeorum.blockentity.BarrelBlockEntity;

/**
 * Bind the barrel when the fluid handler changes. Fill runs in-world mixing
 * and fluid transformation outside the ticker.
 */
@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.BarrelBlockEntity$FluidHandler", remap = false)
public abstract class BarrelFluidHandlerMixin {
    @Shadow(remap = false)
    @Final
    BarrelBlockEntity this$0;

    @WrapMethod(method = "onContentsChanged", remap = false)
    private void anotherStages$bindFluidChange(Operation<Void> original) {
        ExDeorumStageGate.pushMachine(this$0);
        try {
            original.call();
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }
}

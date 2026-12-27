package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.blockentity.DimensionalMineshaftBlockEntity;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Miner: a locked miner recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = DimensionalMineshaftBlockEntity.class, remap = false)
public abstract class DimensionalMineshaftBlockEntityMixin {
    @Inject(method = "mine", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateMine(CallbackInfo ci) {
        if (OccultismStageGate.minerBlocked((DimensionalMineshaftBlockEntity) (Object) this)) {
            ci.cancel();
        }
    }
}

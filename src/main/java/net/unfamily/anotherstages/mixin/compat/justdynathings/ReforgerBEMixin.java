package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.devdyna.justdynathings.registry.builders.reforger.ReforgerBE;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the reforger while it looks up a reforger recipe. */
@Pseudo
@Mixin(value = ReforgerBE.class, remap = false)
public abstract class ReforgerBEMixin {
    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        JustDynaThingsStageGate.pushMachine((BlockEntity) (Object) this);
    }

    @Inject(method = "tickServer", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(CallbackInfo ci) {
        JustDynaThingsStageGate.pop();
    }
}

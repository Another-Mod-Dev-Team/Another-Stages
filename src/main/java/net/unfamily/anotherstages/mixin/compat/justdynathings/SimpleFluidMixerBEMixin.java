package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.devdyna.justdynathings.init.builder.fluid_mixer.SimpleFluidMixerBE;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.justdirethings.JustDireThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the fluid mixer while it matches Just Dire Things fluid-drop recipes. */
@Pseudo
@Mixin(value = SimpleFluidMixerBE.class, remap = false)
public abstract class SimpleFluidMixerBEMixin {
    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        JustDireThingsStageGate.pushMachine((BlockEntity) (Object) this);
    }

    @Inject(method = "tickServer", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(CallbackInfo ci) {
        JustDireThingsStageGate.pop();
    }
}

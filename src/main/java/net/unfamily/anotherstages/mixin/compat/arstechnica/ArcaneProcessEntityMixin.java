package net.unfamily.anotherstages.mixin.compat.arstechnica;

import net.minecraft.world.entity.Entity;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the stored caster while Press / Pack / Compact / Polish entities process. */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.entity.ArcaneProcessEntity", remap = false)
public abstract class ArcaneProcessEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        ArsTechnicaStageGate.pushEntity((Entity) (Object) this);
    }

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(CallbackInfo ci) {
        ArsTechnicaStageGate.pop();
    }
}

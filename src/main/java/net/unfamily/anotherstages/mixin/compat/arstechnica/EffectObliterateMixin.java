package net.unfamily.anotherstages.mixin.compat.arstechnica;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the casting player while EffectObliterate runs Create lookups. */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.glyphs.EffectObliterate", remap = false)
public abstract class EffectObliterateMixin {
    @Inject(method = "onResolveEntity", at = @At("HEAD"), remap = false)
    private void anotherStages$push0(net.minecraft.world.phys.EntityHitResult hit, Level level, LivingEntity shooter, CallbackInfo ci) {
        ArsTechnicaStageGate.push(shooter, level);
    }

    @Inject(method = "onResolveEntity", at = @At("RETURN"), remap = false)
    private void anotherStages$pop0(net.minecraft.world.phys.EntityHitResult hit, Level level, LivingEntity shooter, CallbackInfo ci) {
        ArsTechnicaStageGate.pop();
    }
    @Inject(method = "onResolveBlock", at = @At("HEAD"), remap = false)
    private void anotherStages$push1(net.minecraft.world.phys.BlockHitResult hit, Level level, LivingEntity shooter, CallbackInfo ci) {
        ArsTechnicaStageGate.push(shooter, level);
    }

    @Inject(method = "onResolveBlock", at = @At("RETURN"), remap = false)
    private void anotherStages$pop1(net.minecraft.world.phys.BlockHitResult hit, Level level, LivingEntity shooter, CallbackInfo ci) {
        ArsTechnicaStageGate.pop();
    }
}

package net.unfamily.anotherstages.mixin.compat.arstechnica;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the casting player while EffectPolish runs Create lookups. */
@Pseudo
@Mixin(targets = "com.zeroregard.ars_technica.glyphs.EffectPolish", remap = false)
public abstract class EffectPolishMixin {
    @Inject(method = "onResolve", at = @At("HEAD"), remap = false)
    private void anotherStages$push0(
            HitResult hit,
            Level level,
            LivingEntity shooter,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver,
            CallbackInfo ci) {
        ArsTechnicaStageGate.push(shooter, level);
    }

    @Inject(method = "onResolve", at = @At("RETURN"), remap = false)
    private void anotherStages$pop0(
            HitResult hit,
            Level level,
            LivingEntity shooter,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver,
            CallbackInfo ci) {
        ArsTechnicaStageGate.pop();
    }

    @Inject(method = "onResolveEntities", at = @At("HEAD"), remap = false)
    private void anotherStages$push1(
            java.util.List<?> items,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.Vec3 vec,
            Level level,
            LivingEntity shooter,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver,
            CallbackInfo ci) {
        ArsTechnicaStageGate.push(shooter, level);
    }

    @Inject(method = "onResolveEntities", at = @At("RETURN"), remap = false)
    private void anotherStages$pop1(
            java.util.List<?> items,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.Vec3 vec,
            Level level,
            LivingEntity shooter,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver,
            CallbackInfo ci) {
        ArsTechnicaStageGate.pop();
    }
}

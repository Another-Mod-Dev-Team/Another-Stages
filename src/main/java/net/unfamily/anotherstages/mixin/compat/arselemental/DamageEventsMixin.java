package net.unfamily.anotherstages.mixin.compat.arselemental;

import alexthw.ars_elemental.event.DamageEvents;
import com.hollingsworth.arsnouveau.api.event.SpellDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.compat.arselemental.ArsElementalStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Head Cut: a locked {@code ars_elemental:head_cut} recipe does not drop the head. */
@Pseudo
@Mixin(value = DamageEvents.class, remap = false)
public abstract class DamageEventsMixin {
    @Inject(method = "vorpalCut", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateHeadCut(SpellDamageEvent.Post event, CallbackInfo ci) {
        if (event == null || !(event.target instanceof LivingEntity living)) {
            return;
        }
        Player player = event.caster instanceof Player p ? p : null;
        if (ArsElementalStageGate.headCutBlocked(living.level(), living.getType(), player)) {
            ci.cancel();
        }
    }
}

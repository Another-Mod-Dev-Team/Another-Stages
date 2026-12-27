package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.ritual.Ritual;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ritual perform: a locked ritual id does not apply effects. */
@Pseudo
@Mixin(value = Ritual.class, remap = false)
public abstract class RitualMixin {
    @Inject(method = "perform(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gatePerform(Player player, Level level, Vec3 pos, Object context, CallbackInfo ci) {
        if (ArsMagicaLegacyStageGate.ritualBlocked((Ritual<?>) (Object) this, player, level)) {
            ci.cancel();
        }
    }
}

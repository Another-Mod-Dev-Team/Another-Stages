package net.unfamily.anotherstages.mixin.compat.arstechnica;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Remember the casting player on Ars Technica spell entities spawned while a glyph
 * is resolving, so later process ticks still use that player as the stage subject.
 * {@code addFreshEntity} lives on {@link ServerLevel}, not {@code Level}.
 */
@Mixin(ServerLevel.class)
public abstract class LevelSpawnMixin {
    @Inject(method = "addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), remap = false)
    private void anotherStages$bindArsEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.getClass().getName().startsWith("com.zeroregard.ars_technica.")) {
            ArsTechnicaStageGate.bindSpawned(entity);
        }
    }
}

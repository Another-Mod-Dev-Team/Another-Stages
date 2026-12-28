package net.unfamily.anotherstages.mixin.compat.magnets;

import artifacts.effect.MagnetismMobEffect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Artifacts Magnetism (Universal Attraction Charm and the magnetism mob effect):
 * {@code applyEffectTick(ServerLevel, LivingEntity, int)} scans ItemEntities in range
 * ({@code getEntitiesOfClass(ItemEntity.class, ...)}) and accelerates them toward the
 * effect holder via {@code setDeltaMovement}. Filtering the scan result stops the
 * attraction for stage-locked items; the walk-over pickup gate still applies when the
 * player reaches them normally.
 */
@Mixin(value = MagnetismMobEffect.class, remap = false)
public abstract class MagnetismMobEffectMixin {

    @ModifyExpressionValue(
            method = "applyEffectTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;",
                    remap = true))
    private List<ItemEntity> anotherStages$filterBlocked(List<ItemEntity> entities, ServerLevel level, LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player)) {
            return entities;
        }
        entities.removeIf(itemEntity -> MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity));
        return entities;
    }
}

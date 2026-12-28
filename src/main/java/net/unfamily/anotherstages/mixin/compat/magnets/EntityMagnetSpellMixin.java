package net.unfamily.anotherstages.mixin.compat.magnets;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.unfamily.anotherstages.item.MagnetStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.function.Predicate;

/**
 * Ars Elemental Linger Magnet spell: {@code EntityMagnetSpell.tick} scans entities
 * around the spell emitter ({@code level.getEntities(this, aoe, null)}) and
 * accelerates all of them — including ItemEntities — toward the spell via
 * {@code setDeltaMovement}. Filtering the scan result for the spell owner keeps
 * stage-locked items still.
 */
@Mixin(value = alexthw.ars_elemental.common.entity.spells.EntityMagnetSpell.class, remap = false)
public abstract class EntityMagnetSpellMixin {

    @ModifyExpressionValue(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;",
                    remap = true))
    private List<? extends Entity> anotherStages$filterBlocked(List<? extends Entity> entities) {
        alexthw.ars_elemental.common.entity.spells.EntityMagnetSpell self =
                (alexthw.ars_elemental.common.entity.spells.EntityMagnetSpell) (Object) this;
        if (self.getOwner() instanceof Player player) {
            entities.removeIf(entity -> entity instanceof ItemEntity itemEntity
                    && MagnetStageGate.isMagnetAttractionBlocked(player, itemEntity));
        }
        return entities;
    }
}

package net.unfamily.anotherstages.mixin.compat.justdirethings;

import com.direwolf20.justdirethings.common.events.EntityEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.justdirethings.JustDireThingsStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bind the fluid-drop item and drop the static craft cache so a stage unlock
 * rematches on the next item tick.
 */
@Pseudo
@Mixin(value = EntityEvents.class, remap = false)
public abstract class EntityEventsMixin {
    @Inject(
            method = "findRecipe(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/item/ItemEntity;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("HEAD"),
            remap = false)
    private static void anotherStages$push(BlockState state, ItemEntity item, CallbackInfoReturnable<BlockState> cir) {
        if (!AsConfig.mixinJustDireThings()) {
            return;
        }
        EntityEventsAccessor.anotherStages$fluidCraftCache().clear();
        JustDireThingsStageGate.pushItem(item);
    }

    @Inject(
            method = "findRecipe(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/item/ItemEntity;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("RETURN"),
            remap = false)
    private static void anotherStages$pop(BlockState state, ItemEntity item, CallbackInfoReturnable<BlockState> cir) {
        JustDireThingsStageGate.pop();
    }
}

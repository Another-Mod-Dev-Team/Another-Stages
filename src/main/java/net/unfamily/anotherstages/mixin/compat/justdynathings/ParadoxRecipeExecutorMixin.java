package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.devdyna.justdynathings.common.events.ParadoxRecipeExecutor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the dropped item while paradox infusion looks up its recipe. */
@Pseudo
@Mixin(value = ParadoxRecipeExecutor.class, remap = false)
public abstract class ParadoxRecipeExecutorMixin {
    @Inject(method = "paradoxConversion", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(EntityTickEvent.Post event, CallbackInfo ci) {
        Entity entity = event.getEntity();
        if (entity instanceof ItemEntity item) {
            JustDynaThingsStageGate.pushItem(item);
        }
    }

    @Inject(method = "paradoxConversion", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(EntityTickEvent.Post event, CallbackInfo ci) {
        JustDynaThingsStageGate.pop();
    }
}

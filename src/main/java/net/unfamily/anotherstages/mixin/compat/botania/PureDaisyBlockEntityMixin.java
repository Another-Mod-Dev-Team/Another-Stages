package net.unfamily.anotherstages.mixin.compat.botania;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.common.block.flower.PureDaisyBlockEntity;

/** Bind the Pure Daisy during recipe matching. */
@Pseudo
@Mixin(value = PureDaisyBlockEntity.class, remap = false)
public abstract class PureDaisyBlockEntityMixin {
    @Inject(method = "tickFlower", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) (Object) this);
    }

    @Inject(method = "tickFlower", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(CallbackInfo ci) {
        BotaniaStageGate.pop();
    }
}

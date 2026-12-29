package net.unfamily.anotherstages.mixin.compat.botania;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.module.botaniaextras.block.DendricSuffuserBlockEntity;

/** Bind the Dendric Suffuser during tree suffusion matching. */
@Pseudo
@Mixin(value = DendricSuffuserBlockEntity.class, remap = false)
public abstract class DendricSuffuserBlockEntityMixin {
    @Inject(method = "findRecipe", at = @At("HEAD"), remap = false)
    private void anotherStages$push(Object input, CallbackInfoReturnable<?> cir) {
        BotaniaStageGate.push((BlockEntity) (Object) this);
    }

    @Inject(method = "findRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(Object input, CallbackInfoReturnable<?> cir) {
        BotaniaStageGate.pop();
    }
}

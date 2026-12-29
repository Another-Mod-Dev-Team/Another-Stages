package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.api.recipe.OrechidRecipe;
import velrondevs.botania.common.block.flower.functional.OrechidBlockEntity;

/** Orechid / Ignem / Marimorphosis: a locked conversion does not start. */
@Pseudo
@Mixin(value = OrechidBlockEntity.class, remap = false)
public abstract class OrechidBlockEntityMixin {
    @Inject(method = "tickFlower", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) (Object) this);
    }

    @Inject(method = "tickFlower", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(CallbackInfo ci) {
        BotaniaStageGate.pop();
    }

    @ModifyReturnValue(method = "findMatchingRecipe", at = @At("RETURN"), remap = false)
    private OrechidRecipe anotherStages$gate(OrechidRecipe recipe, BlockPos pos) {
        BlockEntity be = (BlockEntity) (Object) this;
        return BotaniaStageGate.gateBare(recipe, be.getLevel());
    }
}

package net.unfamily.anotherstages.mixin.compat.botania;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.common.block.block_entity.PetalApothecaryBlockEntity;

/** Bind the petal apothecary while a thrown item is matched. */
@Pseudo
@Mixin(value = PetalApothecaryBlockEntity.class, remap = false)
public abstract class PetalApothecaryBlockEntityMixin {
    @Inject(method = "collideEntityItem", at = @At("HEAD"), remap = false)
    private void anotherStages$push(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.push((BlockEntity) (Object) this, BotaniaStageGate.throwerOf(item));
    }

    @Inject(method = "collideEntityItem", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.pop();
    }
}

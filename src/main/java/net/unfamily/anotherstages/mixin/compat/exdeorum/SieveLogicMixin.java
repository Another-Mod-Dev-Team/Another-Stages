package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import thedarkcolour.exdeorum.blockentity.logic.SieveLogic;

/** Bind the sieve block entity while sifting so recipe lookups can apply stage locks. */
@Pseudo
@Mixin(value = SieveLogic.class, remap = false)
public abstract class SieveLogicMixin {
    @Shadow
    @Final
    protected SieveLogic.Owner owner;

    @WrapMethod(method = "startSifting(Lnet/minecraft/world/item/ItemStack;)V", remap = false)
    private void anotherStages$gateStart(ItemStack stack, Operation<Void> original) {
        push();
        try {
            original.call(stack);
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }

    @WrapMethod(method = "sift(FJ)V", remap = false)
    private void anotherStages$gateSift(float efficiency, long ticks, Operation<Void> original) {
        push();
        try {
            original.call(efficiency, ticks);
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }

    private void push() {
        if (this.owner instanceof BlockEntity be) {
            ExDeorumStageGate.pushMachine(be);
        } else {
            ExDeorumStageGate.pushMachine(null);
        }
    }
}

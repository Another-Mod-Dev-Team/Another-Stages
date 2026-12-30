package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import thedarkcolour.exdeorum.blockentity.BarrelBlockEntity;

/**
 * Bind the barrel during capability / hopper insert. {@code insertItem} runs
 * compost and mixing immediately, outside the ticker.
 */
@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.BarrelBlockEntity$ItemHandler", remap = false)
public abstract class BarrelItemHandlerMixin {
    @Shadow(remap = false)
    @Final
    BarrelBlockEntity this$0;

    @WrapMethod(method = "insertItem", remap = false)
    private ItemStack anotherStages$bindInsert(
            int slot, ItemStack stack, boolean simulate, Operation<ItemStack> original) {
        ExDeorumStageGate.pushMachine(this$0);
        try {
            return original.call(slot, stack, simulate);
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }
}

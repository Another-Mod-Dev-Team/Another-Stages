package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.blockentity.DimensionalMineshaftBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Miner: a locked miner recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = DimensionalMineshaftBlockEntity.class, remap = false)
public abstract class DimensionalMineshaftBlockEntityMixin {
    @Shadow(remap = false)
    public DimensionalMineshaftBlockEntity.MineshaftInventory inputHandler;

    @Inject(method = "mine", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateMine(CallbackInfo ci) {
        ItemStack input = this.inputHandler == null ? ItemStack.EMPTY : this.inputHandler.getStackInSlot(0);
        if (OccultismStageGate.minerBlocked((BlockEntity) (Object) this, input)) {
            ci.cancel();
        }
    }
}

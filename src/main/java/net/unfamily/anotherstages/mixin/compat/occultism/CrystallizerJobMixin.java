package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.entity.job.CrystallizerJob;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

/** Spirit job: a locked recipe does not start. Pickup stays allowed. */
@Pseudo
@Mixin(value = CrystallizerJob.class, remap = false)
public abstract class CrystallizerJobMixin {
    @Shadow(remap = false)
    protected Optional currentRecipe;

    @Shadow(remap = false)
    protected int crystallizeTimer;

    @WrapMethod(method = "update", remap = false)
    private void anotherStages$gateUpdate(Operation<Void> original) {
        if (blocked()) {
            clear();
            return;
        }
        original.call();
        if (blocked()) {
            clear();
        }
    }

    private boolean blocked() {
        SpiritEntity entity = ((SpiritJobAccessor) this).anotherStages$entity();
        if (this.currentRecipe == null || this.currentRecipe.isEmpty() || entity == null) {
            return false;
        }
        Object value = this.currentRecipe.get();
        if (!(value instanceof RecipeHolder<?> holder)) {
            return false;
        }
        return OccultismStageGate.holderBlockedForOwner(
                holder, OccultismStageGate.spiritOwner(entity), entity.level());
    }

    @SuppressWarnings("unchecked")
    private void clear() {
        this.currentRecipe = Optional.empty();
        this.crystallizeTimer = 0;
    }
}

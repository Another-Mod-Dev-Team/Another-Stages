package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.core.tile.DissolutionChamberTile;
import com.buuz135.industrial.recipe.DissolutionChamberRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dissolution Chamber: clear a stage-locked recipe so processing does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = DissolutionChamberTile.class, remap = false)
public abstract class DissolutionChamberTileMixin {
    @Shadow
    private DissolutionChamberRecipe currentRecipe;

    @Inject(method = "checkForRecipe", at = @At("HEAD"), remap = false)
    private void anotherStages$push(CallbackInfo ci) {
        IndustrialForegoingStageGate.push((BlockEntity) (Object) this);
    }

    @Inject(method = "checkForRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gate(CallbackInfo ci) {
        try {
            if (IndustrialForegoingStageGate.recipeBlocked(this.currentRecipe, (BlockEntity) (Object) this)) {
                this.currentRecipe = null;
            }
        } finally {
            IndustrialForegoingStageGate.pop();
        }
    }
}

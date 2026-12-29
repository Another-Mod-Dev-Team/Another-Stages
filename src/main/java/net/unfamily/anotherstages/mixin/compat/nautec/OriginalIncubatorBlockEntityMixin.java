package net.unfamily.anotherstages.mixin.compat.nautec;

import com.portingdeadmods.nautec.content.blockentities.IncubatorBlockEntity;
import com.portingdeadmods.nautec.content.recipes.BacteriaIncubationRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Original NauTec incubator: after {@code checkRecipe}, a locked incubation
 * recipe is cleared so {@code commonTick} never advances progress.
 */
@Pseudo
@Mixin(value = IncubatorBlockEntity.class, remap = false)
public abstract class OriginalIncubatorBlockEntityMixin {
    @Shadow
    private BacteriaIncubationRecipe recipe;

    @Shadow
    private int progress;

    @Inject(method = "checkRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gateCheckRecipe(CallbackInfo ci) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
        }
    }

    @Inject(method = "commonTick", at = @At("HEAD"), remap = false)
    private void anotherStages$abortLocked(CallbackInfo ci) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
        }
    }
}

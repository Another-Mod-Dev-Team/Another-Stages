package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.IncubatorBlockEntity;
import com.breakinblocks.nautec.content.recipes.BacteriaIncubationRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Incubator: after {@code checkRecipe}, a locked incubation recipe is cleared so
 * {@code commonTick} never advances progress. {@code grow} is a mid-cycle guard.
 */
@Pseudo
@Mixin(value = IncubatorBlockEntity.class, remap = false)
public abstract class IncubatorBlockEntityMixin {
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

    @WrapMethod(method = "grow", remap = false)
    private void anotherStages$gateGrow(Operation<Void> original) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
            return;
        }
        original.call();
    }
}

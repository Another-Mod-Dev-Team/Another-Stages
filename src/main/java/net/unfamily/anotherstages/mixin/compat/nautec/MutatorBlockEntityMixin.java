package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.MutatorBlockEntity;
import com.breakinblocks.nautec.content.recipes.BacteriaMutationRecipe;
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
 * Mutator: after {@code checkRecipe}, a locked mutation recipe is cleared so
 * mutation never starts. {@code mutate} is a mid-cycle guard.
 */
@Pseudo
@Mixin(value = MutatorBlockEntity.class, remap = false)
public abstract class MutatorBlockEntityMixin {
    @Shadow
    private BacteriaMutationRecipe recipe;

    @Shadow
    private int progress;

    @Inject(method = "checkRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gateCheckRecipe(CallbackInfo ci) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
        }
    }

    @WrapMethod(method = "mutate", remap = false)
    private void anotherStages$gateMutate(Operation<Void> original) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
            return;
        }
        original.call();
    }
}

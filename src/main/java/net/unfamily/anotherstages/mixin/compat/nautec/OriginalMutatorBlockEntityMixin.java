package net.unfamily.anotherstages.mixin.compat.nautec;

import com.portingdeadmods.nautec.content.blockentities.MutatorBlockEntity;
import com.portingdeadmods.nautec.content.recipes.BacteriaMutationRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Original NauTec mutator: after {@code checkRecipe}, a locked mutation recipe
 * is cleared so mutation never starts.
 */
@Pseudo
@Mixin(value = MutatorBlockEntity.class, remap = false)
public abstract class OriginalMutatorBlockEntityMixin {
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

    @Inject(method = "commonTick", at = @At("HEAD"), remap = false)
    private void anotherStages$abortLocked(CallbackInfo ci) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            this.progress = 0;
        }
    }
}

package net.unfamily.anotherstages.mixin.compat.nautec;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.portingdeadmods.nautec.content.blockentities.MixerBlockEntity;
import com.portingdeadmods.nautec.content.recipes.MixingRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

/**
 * Original NauTec mixer ({@code com.portingdeadmods.nautec}): {@code getRecipe}
 * returns empty while locked so the mix never starts. {@code performRecipe}
 * clears a recipe that became locked after acquisition.
 */
@Pseudo
@Mixin(value = MixerBlockEntity.class, remap = false)
public abstract class OriginalMixerBlockEntityMixin {
    @Shadow
    private MixingRecipe recipe;

    @WrapMethod(method = "getRecipe", remap = false)
    private Optional<MixingRecipe> anotherStages$gateGetRecipe(Operation<Optional<MixingRecipe>> original) {
        Optional<MixingRecipe> found = original.call();
        if (found.isPresent() && NautecStageGate.recipeBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }

    @WrapMethod(method = "performRecipe", remap = false)
    private void anotherStages$gatePerform(Operation<Void> original) {
        if (NautecStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            return;
        }
        original.call();
    }
}

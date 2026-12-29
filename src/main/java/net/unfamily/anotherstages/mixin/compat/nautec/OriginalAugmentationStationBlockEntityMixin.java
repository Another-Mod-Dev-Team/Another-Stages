package net.unfamily.anotherstages.mixin.compat.nautec;

import com.portingdeadmods.nautec.api.augments.AugmentSlot;
import com.portingdeadmods.nautec.content.blockentities.multiblock.controller.AugmentationStationBlockEntity;
import com.portingdeadmods.nautec.content.recipes.AugmentationRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * Original NauTec augmentation station is player-interactive:
 * {@code startAugmentation} is cancelled when the matching recipe is locked for
 * the operating player. Insert stays allowed.
 */
@Pseudo
@Mixin(value = AugmentationStationBlockEntity.class, remap = false)
public abstract class OriginalAugmentationStationBlockEntityMixin {
    @Inject(method = "startAugmentation", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateStart(Player player, AugmentSlot slot, CallbackInfo ci) {
        Optional<AugmentationRecipe> recipe = ((AugmentationStationBlockEntity) (Object) this).getRecipe();
        if (recipe.isEmpty()) {
            return;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        if (NautecStageGate.recipeBlockedForPlayer(recipe.get(), player, self.getLevel())) {
            ci.cancel();
        }
    }
}

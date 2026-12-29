package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.multiblock.controller.AbstractBioReactorBlockEntity;
import com.breakinblocks.nautec.content.recipes.ColonyFeedingRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Bio Reactor / Industrial Bio Reactor colony feeding: a locked
 * {@code nautec:colony_feeding} recipe resolves as unmatched, so the nutrient
 * is not consumed. Insert stays allowed.
 */
@Pseudo
@Mixin(value = AbstractBioReactorBlockEntity.class, remap = false)
public abstract class AbstractBioReactorBlockEntityMixin {
    @ModifyExpressionValue(
            method = "tryFeed",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/breakinblocks/nautec/content/recipes/ColonyFeedingRecipe;find(Lnet/minecraft/world/level/Level;Lcom/breakinblocks/nautec/api/bacteria/BacteriaInstance;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<ColonyFeedingRecipe> anotherStages$gateFeed(Optional<ColonyFeedingRecipe> found) {
        if (found.isPresent() && NautecStageGate.recipeBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }
}

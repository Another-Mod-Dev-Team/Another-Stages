package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.generators.CombustionDynamoBlockEntity;
import com.breakinblocks.nautec.content.recipes.CombustionAdditiveRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Combustion Dynamo additive: a locked {@code nautec:combustion_additive} holder
 * is treated as unmatched, so the additive is not consumed.
 */
@Pseudo
@Mixin(value = CombustionDynamoBlockEntity.class, remap = false)
public abstract class CombustionDynamoBlockEntityMixin {
    @ModifyExpressionValue(
            method = "loadAdditive",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/breakinblocks/nautec/content/blockentities/generators/CombustionDynamoBlockEntity;findAdditive(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<CombustionAdditiveRecipe>> anotherStages$gateAdditive(
            Optional<RecipeHolder<CombustionAdditiveRecipe>> found) {
        if (found.isPresent() && NautecStageGate.holderBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }
}

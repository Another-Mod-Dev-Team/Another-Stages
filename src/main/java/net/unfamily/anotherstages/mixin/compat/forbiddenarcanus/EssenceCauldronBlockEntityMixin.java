package net.unfamily.anotherstages.mixin.compat.forbiddenarcanus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stal111.forbidden_arcanus.common.block.entity.EssenceCauldronBlockEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Essence Cauldron {@code essence_transform}: a locked holder resolves as
 * unmatched, so the item is not converted. Insert stays allowed.
 */
@Pseudo
@Mixin(value = EssenceCauldronBlockEntity.class, remap = false)
public abstract class EssenceCauldronBlockEntityMixin {
    @ModifyExpressionValue(
            method = "tryTransformItem",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateTransform(Optional<RecipeHolder<?>> found) {
        return ForbiddenArcanusStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

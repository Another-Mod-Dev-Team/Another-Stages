package net.unfamily.anotherstages.mixin.compat.forbiddenarcanus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Clibano melting / alloying: a locked holder resolves as unmatched, so the
 * recipe never starts. Insert stays allowed. No owner still applies.
 */
@Pseudo
@Mixin(value = ClibanoMainBlockEntity.class, remap = false)
public abstract class ClibanoMainBlockEntityMixin {
    @ModifyExpressionValue(
            method = "updateRecipe",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateUpdate(Optional<RecipeHolder<?>> found) {
        return ForbiddenArcanusStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }

    @ModifyExpressionValue(
            method = "finishRecipe",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateFinish(Optional<RecipeHolder<?>> found) {
        return ForbiddenArcanusStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }

    @ModifyExpressionValue(
            method = "tryCreateAlloy",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateAlloy(Optional<RecipeHolder<?>> found) {
        return ForbiddenArcanusStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.desht.pneumaticcraft.api.crafting.recipe.RefineryRecipe;
import me.desht.pneumaticcraft.common.block.entity.processing.RefineryControllerBlockEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * Refinery: a locked {@code pneumaticcraft:refinery} holder resolves as unmatched,
 * so refining never starts. Mid-cycle locks clear the active recipe. Insert stays
 * allowed.
 */
@Pseudo
@Mixin(value = RefineryControllerBlockEntity.class, remap = false)
public abstract class RefineryControllerBlockEntityMixin {
    @Shadow
    private RefineryRecipe currentRecipe;

    @Shadow
    private String currentRecipeIdSynced;

    @Shadow
    private int lastProgress;

    @Shadow
    private boolean searchForRecipe;

    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private void anotherStages$abortLocked(CallbackInfo ci) {
        if (PneumaticCraftStageGate.recipeBlocked(currentRecipe, (BlockEntity) (Object) this)) {
            currentRecipe = null;
            currentRecipeIdSynced = "";
            lastProgress = 0;
            searchForRecipe = true;
        }
    }

    @ModifyExpressionValue(
            method = "tickServer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lme/desht/pneumaticcraft/common/recipes/RecipeCache;getCachedRecipe(Ljava/util/function/Supplier;Ljava/util/function/IntSupplier;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateCached(Optional<RecipeHolder<?>> found) {
        return PneumaticCraftStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

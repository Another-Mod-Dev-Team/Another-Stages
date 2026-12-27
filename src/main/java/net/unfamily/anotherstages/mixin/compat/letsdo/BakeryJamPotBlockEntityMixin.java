package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.bakery.core.block.entity.SmallCookingPotBlockEntity;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Jam pot: a locked jam recipe does not cook. {@code addIngredient} stays allowed
 * so insert is not rejected.
 */
@Pseudo
@Mixin(value = SmallCookingPotBlockEntity.class, remap = false)
public abstract class BakeryJamPotBlockEntityMixin {
    @Shadow(remap = false)
    private ResourceLocation recipeId;

    @Inject(method = "stepCooking", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateCook(Level level, CallbackInfo ci) {
        if (!LetsDoStageGate.enabled() || this.recipeId == null || level == null || level.isClientSide()) {
            return;
        }
        if (RecipeStageGate.isBlockedForMachine(this.recipeId, (BlockEntity) (Object) this, level)) {
            ci.cancel();
        }
    }
}

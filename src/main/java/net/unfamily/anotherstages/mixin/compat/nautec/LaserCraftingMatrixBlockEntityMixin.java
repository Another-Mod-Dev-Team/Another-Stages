package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.LaserCraftingMatrixBlockEntity;
import com.breakinblocks.nautec.content.recipes.LaserCraftingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Laser Crafting Matrix: a locked {@code nautec:laser_crafting} holder is cleared
 * after {@code refreshRecipe}, and {@code craft} is a mid-cycle guard.
 */
@Pseudo
@Mixin(value = LaserCraftingMatrixBlockEntity.class, remap = false)
public abstract class LaserCraftingMatrixBlockEntityMixin {
    @Shadow
    private RecipeHolder<LaserCraftingRecipe> recipe;

    @Inject(method = "refreshRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gateRefresh(ServerLevel level, CallbackInfo ci) {
        if (NautecStageGate.holderBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
        }
    }

    @WrapMethod(method = "craft", remap = false)
    private void anotherStages$gateCraft(Operation<Void> original) {
        if (NautecStageGate.holderBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            return;
        }
        original.call();
    }
}

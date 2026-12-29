package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.enchanter.AbyssalEnchanterBlockEntity;
import com.breakinblocks.nautec.content.recipes.LaserEnchantingRecipe;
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
 * Abyssal Enchanter: a locked {@code nautec:laser_enchanting} holder is cleared
 * after {@code refresh}, and {@code finish} is a mid-cycle guard.
 */
@Pseudo
@Mixin(value = AbyssalEnchanterBlockEntity.class, remap = false)
public abstract class AbyssalEnchanterBlockEntityMixin {
    @Shadow
    private RecipeHolder<LaserEnchantingRecipe> recipe;

    @Inject(method = "refresh", at = @At("RETURN"), remap = false)
    private void anotherStages$gateRefresh(ServerLevel level, CallbackInfo ci) {
        if (NautecStageGate.holderBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
        }
    }

    @WrapMethod(method = "finish", remap = false)
    private void anotherStages$gateFinish(ServerLevel level, Operation<Void> original) {
        if (NautecStageGate.holderBlocked(this.recipe, (BlockEntity) (Object) this)) {
            this.recipe = null;
            return;
        }
        original.call(level);
    }
}

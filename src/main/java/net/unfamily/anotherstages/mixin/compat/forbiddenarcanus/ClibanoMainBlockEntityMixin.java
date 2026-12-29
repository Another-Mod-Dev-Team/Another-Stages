package net.unfamily.anotherstages.mixin.compat.forbiddenarcanus;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoInputSlot;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Clibano combustion: a locked {@code clibano_combustion} holder cannot smelt,
 * so progress never starts. Insert stays allowed. No owner still applies.
 */
@Pseudo
@Mixin(value = ClibanoMainBlockEntity.class, remap = false)
public abstract class ClibanoMainBlockEntityMixin {
    @ModifyReturnValue(method = "canSmelt", at = @At("RETURN"), remap = false)
    private boolean anotherStages$gateCanSmelt(
            boolean canSmelt, RecipeHolder<ClibanoRecipe> recipe, ClibanoInputSlot slot) {
        if (canSmelt && ForbiddenArcanusStageGate.holderBlocked(recipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return canSmelt;
    }
}

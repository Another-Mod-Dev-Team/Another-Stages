package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.api.recipe.TerrestrialAgglomerationRecipe;
import velrondevs.botania.common.block.block_entity.TerrestrialAgglomerationPlateBlockEntity;

/** Terra Plate: a locked recipe resolves as unmatched. */
@Pseudo
@Mixin(value = TerrestrialAgglomerationPlateBlockEntity.class, remap = false)
public abstract class TerrestrialAgglomerationPlateBlockEntityMixin {
    @ModifyReturnValue(method = "getCurrentRecipeHolder", at = @At("RETURN"), remap = false)
    private RecipeHolder<TerrestrialAgglomerationRecipe> anotherStages$gate(
            RecipeHolder<TerrestrialAgglomerationRecipe> holder, SimpleContainer container) {
        return BotaniaStageGate.holderBlocked(holder, (BlockEntity) (Object) this) ? null : holder;
    }
}

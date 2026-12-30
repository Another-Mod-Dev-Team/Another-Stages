package net.unfamily.anotherstages.mixin.compat.brewinandchewin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import umpaz.brewinandchewin.common.utility.KegRecipeWrapper;

import java.util.Optional;

/**
 * Brewin' And Chewin' Keg: a stage-locked fermenting recipe does not start.
 * Insert stays allowed; the keg re-scans after a stage grant without moving items.
 * Keg pouring ({@code keg_pouring} ids) is a drink-serving interaction, not a craft:
 * only fermentation is gated here.
 */
@Pseudo
@Mixin(value = umpaz.brewinandchewin.common.block.entity.KegBlockEntity.class, remap = false)
public abstract class KegBlockEntityMixin {
    @WrapMethod(
            method =
                    "getMatchingRecipe(Lumpaz/brewinandchewin/common/utility/KegRecipeWrapper;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateMatching(
            KegRecipeWrapper wrapper, Operation<Optional<RecipeHolder<?>>> original) {
        Optional<RecipeHolder<?>> recipe = original.call(wrapper);
        if (!AsConfig.mixinBrewinChewin() || recipe.isEmpty()) {
            return recipe;
        }
        BlockEntity be = (BlockEntity) (Object) this;
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return recipe;
        }
        if (RecipeStageGate.isBlockedForMachine(recipe.get().id(), be, level)) {
            return Optional.empty();
        }
        return recipe;
    }
}

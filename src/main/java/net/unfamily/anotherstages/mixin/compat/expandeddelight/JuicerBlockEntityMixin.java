package net.unfamily.anotherstages.mixin.compat.expandeddelight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Expanded Delight Juicer: a stage-locked juice recipe does not start.
 * Insert stays allowed; the juicer re-scans after a stage grant without moving items.
 */
@Pseudo
@Mixin(value = ianm1647.expandeddelight.common.block.entity.JuicerBlockEntity.class, remap = false)
public abstract class JuicerBlockEntityMixin {
    @WrapMethod(
            method =
                    "getMatchingRecipe(Lnet/neoforged/neoforge/items/wrapper/RecipeWrapper;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateMatching(
            RecipeWrapper inventory, Operation<Optional<RecipeHolder<?>>> original) {
        Optional<RecipeHolder<?>> recipe = original.call(inventory);
        if (recipe.isPresent()
                && FarmersDelightStageGate.addonHolderBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

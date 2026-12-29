package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.ellpeck.actuallyadditions.mod.crafting.ColorChangeRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Color lens: a locked color-change recipe resolves as unmatched while the reconstructor ticks. */
@Pseudo
@Mixin(value = ColorChangeRecipe.class, remap = false)
public abstract class ColorChangeRecipeMixin {
    @ModifyReturnValue(method = "getRecipeForStack", at = @At("RETURN"), remap = false)
    private static Optional<RecipeHolder<ColorChangeRecipe>> anotherStages$gate(
            Optional<RecipeHolder<ColorChangeRecipe>> found, ItemStack stack) {
        if (found.isPresent() && ActuallyAdditionsStageGate.holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }
}

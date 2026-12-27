package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.common.recipe.meteor.MeteorRecipe;
import com.breakinblocks.neovitae.common.recipe.meteor.MeteorRecipeHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Meteor catalyst lookup has no machine owner. A locked meteor recipe does not resolve,
 * so the meteor entity / ritual path does not start that craft. World stages still apply.
 */
@Pseudo
@Mixin(value = MeteorRecipeHelper.class, remap = false)
public abstract class MeteorRecipeHelperMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private static MeteorRecipe anotherStages$gateFind(
            Level level, ItemStack catalyst, Operation<MeteorRecipe> original) {
        MeteorRecipe recipe = original.call(level, catalyst);
        if (recipe != null && NeoVitaeStageGate.blockedRecipe(recipe, null, level, null)) {
            return null;
        }
        return recipe;
    }
}

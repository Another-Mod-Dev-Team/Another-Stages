package net.unfamily.anotherstages.mixin.compat.arsadditions;

import com.hollingsworth.arsnouveau.api.recipe.MultiRecipeWrapper;
import com.hollingsworth.arsnouveau.api.recipe.SingleRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsadditions.ArsAdditionsStageGate;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Iterator;

/**
 * Ars Additions Enchanting Wixie Cauldron overrides {@code getRecipesForStack}, so the
 * base Ars Nouveau Wixie Cauldron mixin does not apply to its override. Locked vanilla
 * crafting ids are removed from the wrapper here the same way.
 */
@Pseudo
@Mixin(value = com.github.jarva.arsadditions.common.block.tile.EnchantingWixieCauldronTile.class, remap = false)
public abstract class EnchantingWixieCauldronTileMixin {
    @WrapMethod(method = "getRecipesForStack", remap = false)
    private MultiRecipeWrapper anotherStages$gateRecipes(
            ItemStack stack, Operation<MultiRecipeWrapper> original) {
        MultiRecipeWrapper wrapper = original.call(stack);
        if (!ArsAdditionsStageGate.enabled()
                || wrapper == null || wrapper.recipes == null || wrapper.recipes.isEmpty()) {
            return wrapper;
        }
        BlockEntity be = (BlockEntity) (Object) this;
        Iterator<SingleRecipe> it = wrapper.recipes.iterator();
        while (it.hasNext()) {
            SingleRecipe recipe = it.next();
            if (recipe != null
                    && recipe.iRecipe != null
                    && ArsNouveauStageGate.blockedRecipe(recipe.iRecipe, be, be.getLevel(), null)) {
                it.remove();
            }
        }
        return wrapper;
    }
}

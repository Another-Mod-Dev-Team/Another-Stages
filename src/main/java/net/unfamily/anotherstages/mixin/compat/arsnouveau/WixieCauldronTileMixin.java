package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.recipe.MultiRecipeWrapper;
import com.hollingsworth.arsnouveau.api.recipe.SingleRecipe;
import com.hollingsworth.arsnouveau.common.block.tile.WixieCauldronTile;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Iterator;

/** Wixie Cauldron autocrafts vanilla crafting recipes. Locked ids are removed from the wrapper. */
@Pseudo
@Mixin(value = WixieCauldronTile.class, remap = false)
public abstract class WixieCauldronTileMixin {
    @WrapMethod(method = "getRecipesForStack", remap = false)
    private MultiRecipeWrapper anotherStages$gateRecipes(
            ItemStack stack, Operation<MultiRecipeWrapper> original) {
        MultiRecipeWrapper wrapper = original.call(stack);
        if (wrapper == null || wrapper.recipes == null || wrapper.recipes.isEmpty()) {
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

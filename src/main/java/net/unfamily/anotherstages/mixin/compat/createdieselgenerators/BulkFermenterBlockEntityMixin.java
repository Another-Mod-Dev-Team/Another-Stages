package net.unfamily.anotherstages.mixin.compat.createdieselgenerators;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.List;

/**
 * Create: Diesel Generators Bulk Fermenter (multiblock barrel): locked fermenting
 * recipes are stripped from {@code getMatchingRecipes}, so the fermenter never starts
 * or keeps processing a locked craft. Insert stays allowed; the fermenter re-scans
 * after a stage grant without moving items or fluids.
 */
@Pseudo
@Mixin(value = com.jesz.createdieselgenerators.content.bulk_fermenter.BulkFermenterBlockEntity.class, remap = false)
public abstract class BulkFermenterBlockEntityMixin {
    @WrapMethod(method = "getMatchingRecipes", remap = false)
    private List<Recipe<?>> anotherStages$gateMatching(Operation<List<Recipe<?>>> original) {
        List<Recipe<?>> recipes = original.call();
        if (!AsConfig.mixinCreateDieselGenerators() || recipes == null || recipes.isEmpty()) {
            return recipes;
        }
        BlockEntity be = (BlockEntity) (Object) this;
        return recipes.stream()
                .filter(recipe -> !anotherStages$blocked(recipe, be))
                .collect(java.util.stream.Collectors.toList());
    }

    private static boolean anotherStages$blocked(Recipe<?> recipe, BlockEntity be) {
        var holderId = com.jesz.createdieselgenerators.CDGRecipes.BULK_FERMENTING.getType();
        net.minecraft.resources.ResourceLocation id =
                net.unfamily.anotherstages.recipe.RecipeInstanceIds.idOf(
                        recipe,
                        holderId,
                        be.getLevel() == null
                                ? null
                                : be.getLevel().getRecipeManager().getAllRecipesFor(holderId),
                        net.minecraft.world.item.crafting.RecipeHolder::id);
        if (id == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(id, be, be.getLevel());
    }
}

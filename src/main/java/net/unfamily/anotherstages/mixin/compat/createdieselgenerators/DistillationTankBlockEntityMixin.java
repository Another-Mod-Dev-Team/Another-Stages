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
 * Create: Diesel Generators Distillation Tank (multiblock tower): locked distillation
 * recipes are stripped from {@code getMatchingRecipes}, so {@code checkForRecipes}
 * never starts a craft. Fluid insert stays allowed; the tower re-scans after a stage
 * grant without moving fluids.
 * <p>
 * The recipe list contains bare {@code Recipe} values (RecipeFinder holders stripped),
 * so ids are recovered through {@code RecipeInstanceIds} on the distillation type list.
 */
@Pseudo
@Mixin(value = com.jesz.createdieselgenerators.content.distillation.DistillationTankBlockEntity.class, remap = false)
public abstract class DistillationTankBlockEntityMixin {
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
        var holderId = com.jesz.createdieselgenerators.CDGRecipes.DISTILLATION.getType();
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

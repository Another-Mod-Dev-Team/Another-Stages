package net.unfamily.anotherstages.mixin.compat.mechanicalextruder;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.oierbravo.create_mechanical_extruder.components.extruder.recipe.ExtrudingRecipe;
import net.unfamily.anotherstages.compat.mechanicalextruder.ExtruderStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Create: Mechanical Extruder (andesite + brass share the abstract BE): a stage-locked
 * {@code create_mechanical_extruder:extruding} recipe is not returned by
 * {@code getRecipe}, so the CycleBehavior never actuates — the two side blocks are not
 * consumed and no output is rolled. The machine re-scans after a stage grant without
 * moving the blocks.
 * <p>
 * Wrapping {@code getRecipe} (not {@code tryProcess}) also keeps the requirements
 * behaviour clean while locked, matching the empty-recipe path of the mod itself.
 */
@Pseudo
@Mixin(
        value = com.oierbravo.create_mechanical_extruder.components.extruder.AbstractExtruderBlockEntity.class,
        remap = false)
public abstract class AbstractExtruderBlockEntityMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private Optional<ExtrudingRecipe> anotherStages$gateRecipe(Operation<Optional<ExtrudingRecipe>> original) {
        Optional<ExtrudingRecipe> recipe = original.call();
        if (recipe.isEmpty()) {
            return recipe;
        }
        // Recover the datapack holder id: getRecipe returns the bare recipe value, the
        // holder list comes from ModRecipes.getAllHolders for the extruding type.
        ExtrudingRecipe value = recipe.get();
        var level = ((net.minecraft.world.level.block.entity.BlockEntity) (Object) this).getLevel();
        if (level == null) {
            return recipe;
        }
        for (net.minecraft.world.item.crafting.RecipeHolder<ExtrudingRecipe> holder :
                com.oierbravo.create_mechanical_extruder.register.ModRecipes.getAllHolders()) {
            if (holder.value() == value && ExtruderStageGate.isRecipeBlocked(holder, (net.minecraft.world.level.block.entity.BlockEntity) (Object) this, level)) {
                return Optional.empty();
            }
        }
        return recipe;
    }
}

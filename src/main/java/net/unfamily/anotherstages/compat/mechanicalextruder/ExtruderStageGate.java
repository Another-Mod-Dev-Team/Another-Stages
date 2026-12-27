package net.unfamily.anotherstages.compat.mechanicalextruder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate for Create: Mechanical Extruder.
 * <p>
 * The extruder presses two adjacent blocks (plus optional catalyst) into a new block:
 * recipes are datapack holders of type {@code create_mechanical_extruder:extruding}
 * (e.g. {@code create_mechanical_extruder:extruding/obsidian}), found through
 * {@code ModRecipes.findRecipesWithMatchingIngredients}. Wrapping {@code getRecipe}
 * to empty stops the cycle before the head actuates, so the two blocks are not
 * consumed and no output is produced. Insert / layout stays allowed; after a stage
 * grant the machine re-scans without moving anything.
 */
public final class ExtruderStageGate {
    private ExtruderStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinMechanicalExtruder();
    }

    /** True when the found extruding recipe is locked for this machine. */
    public static boolean isRecipeBlocked(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        Level beLevel = be.getLevel();
        if (beLevel == null || beLevel.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, beLevel);
    }
}

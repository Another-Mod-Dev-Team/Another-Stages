package net.unfamily.anotherstages.compat.powah;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;
import owmii.powah.block.energizing.EnergizingRecipe;

/**
 * Energizing Orb process gate. Insert stays allowed. A locked recipe is cleared
 * after {@code checkRecipe} so rods cannot charge a craft that must not start.
 * Magmator / Reactor / Furnator fuels are data maps, not datapack craft recipes.
 */
public final class PowahStageGate {
    private PowahStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinPowah();
    }

    public static boolean orbRecipeBlocked(
            @Nullable RecipeHolder<EnergizingRecipe> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
    }
}

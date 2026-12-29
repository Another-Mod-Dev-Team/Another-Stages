package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe;
import me.desht.pneumaticcraft.common.recipes.assembly.ProgramDrillLaser;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Collection;

/**
 * Drill + laser program: locked assembly recipes are removed from the combined
 * list, so the platform never starts that craft.
 */
@Pseudo
@Mixin(value = ProgramDrillLaser.class, remap = false)
public abstract class ProgramDrillLaserMixin {
    @WrapMethod(method = "getRecipeList", remap = false)
    private Collection<AssemblyRecipe> anotherStages$gateList(
            Level level, Operation<Collection<AssemblyRecipe>> original) {
        return PneumaticCraftStageGate.filterRecipes(original.call(level), level);
    }
}

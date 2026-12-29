package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe;
import me.desht.pneumaticcraft.common.recipes.assembly.ProgramDrill;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Collection;

/**
 * Drill program: locked {@code pneumaticcraft:assembly_drill} recipes are
 * removed from the program list, so the platform never starts that craft.
 */
@Pseudo
@Mixin(value = ProgramDrill.class, remap = false)
public abstract class ProgramDrillMixin {
    @WrapMethod(method = "getRecipeList", remap = false)
    private Collection<AssemblyRecipe> anotherStages$gateList(
            Level level, Operation<Collection<AssemblyRecipe>> original) {
        return PneumaticCraftStageGate.filterRecipes(original.call(level), level);
    }
}

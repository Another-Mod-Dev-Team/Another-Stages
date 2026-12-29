package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe;
import me.desht.pneumaticcraft.common.block.entity.processing.AssemblyIOUnitBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Collection;

/**
 * Assembly IO import: locked {@code pneumaticcraft:assembly_*} recipes are
 * stripped from the pickup list, so the IO unit does not import a locked input.
 */
@Pseudo
@Mixin(value = AssemblyIOUnitBlockEntity.class, remap = false)
public abstract class AssemblyIOUnitBlockEntityMixin {
    @WrapMethod(method = "pickupItem", remap = false)
    private boolean anotherStages$gatePickup(Collection<AssemblyRecipe> recipes, Operation<Boolean> original) {
        Level level = ((BlockEntity) (Object) this).getLevel();
        return original.call(PneumaticCraftStageGate.filterRecipes(recipes, level));
    }
}

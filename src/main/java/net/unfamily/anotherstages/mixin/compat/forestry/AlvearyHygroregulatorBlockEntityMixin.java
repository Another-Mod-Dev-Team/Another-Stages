package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.api.core.climate.IClimateControlled;
import forestry.api.core.machines.IHygroregulatorRecipe;
import forestry.apiculture.alveary.multiblock.AlvearyHygroregulatorBlockEntity;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Alveary Hygroregulator: refuse starting a stage-locked hygro recipe.
 * Climate ticks already in progress ({@code heatTicks > 0}) still finish.
 */
@Pseudo
@Mixin(value = AlvearyHygroregulatorBlockEntity.class, remap = false)
public abstract class AlvearyHygroregulatorBlockEntityMixin {
    private static final ThreadLocal<BlockEntity> ANOTHER_STAGES$SUBJECT = new ThreadLocal<>();

    @WrapMethod(method = "changeClimate", remap = false)
    private void anotherStages$gateChangeClimate(
            int tickCount, IClimateControlled climate, Operation<Void> original) {
        ANOTHER_STAGES$SUBJECT.set((BlockEntity) (Object) this);
        try {
            original.call(tickCount, climate);
        } finally {
            ANOTHER_STAGES$SUBJECT.remove();
        }
    }

    @WrapMethod(method = "getHygroRegulatorRecipe", remap = false)
    private static IHygroregulatorRecipe anotherStages$gateLookup(
            RecipeManager manager, FluidStack fluid, Operation<IHygroregulatorRecipe> original) {
        IHygroregulatorRecipe recipe = original.call(manager, fluid);
        BlockEntity be = ANOTHER_STAGES$SUBJECT.get();
        if (be != null && ForestryStageGate.blockedRecipe(recipe, be)) {
            return null;
        }
        return recipe;
    }
}

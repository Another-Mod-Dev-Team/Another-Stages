package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.core.tile.FluidExtractorTile;
import com.buuz135.industrial.recipe.FluidExtractorRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Fluid Extractor: hide a stage-locked recipe so extraction does not start. */
@Pseudo
@Mixin(value = FluidExtractorTile.class, remap = false)
public abstract class FluidExtractorTileMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private FluidExtractorRecipe anotherStages$gateFind(
            Level level, BlockPos pos, Operation<FluidExtractorRecipe> original) {
        return IndustrialForegoingStageGate.filterOne(original.call(level, pos), (BlockEntity) (Object) this);
    }
}

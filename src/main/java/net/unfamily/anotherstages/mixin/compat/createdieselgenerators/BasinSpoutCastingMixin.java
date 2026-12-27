package net.unfamily.anotherstages.mixin.compat.createdieselgenerators;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.unfamily.anotherstages.compat.createdieselgenerators.CdgCastLookup;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create: Diesel Generators Basin Spout Casting (molds filled by the spout): a locked
 * casting recipe does not fill the mold. The spout fluid transaction still runs on
 * non-locked targets. Subject is {@code MachineOwners} on the spout block entity.
 */
@Pseudo
@Mixin(value = com.jesz.createdieselgenerators.content.molds.BasinSpoutCasting.class, remap = false)
public abstract class BasinSpoutCastingMixin {
    @Inject(
            method = "fillBlock",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateFillBlock(
            Level level, BlockPos pos, SpoutBlockEntity spout, FluidStack fluid, boolean simulate,
            CallbackInfoReturnable<Integer> cir) {
        if (!AsConfig.mixinCreateDieselGenerators() || level == null || level.isClientSide()) {
            return;
        }
        var holder = CdgCastLookup.findCastingHolder(level, pos, fluid);
        if (holder != null
                && RecipeStageGate.isBlockedForMachine(holder.id(), spout, level)) {
            cir.setReturnValue(0);
        }
    }
}

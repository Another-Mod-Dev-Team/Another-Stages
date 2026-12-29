package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import me.desht.pneumaticcraft.api.crafting.recipe.PressureChamberRecipe;
import me.desht.pneumaticcraft.common.block.entity.processing.PressureChamberValveBlockEntity;
import me.desht.pneumaticcraft.common.util.SizeLimitedItemHandlerWrapper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pressure Chamber: a locked {@code pneumaticcraft:pressure_chamber} recipe
 * (including disenchanting / enchanting variants) is never added to the
 * applicable list, so the chamber does not craft it. Recalc runs each cycle, so
 * a stage grant resumes without moving items. Insert stays allowed.
 */
@Pseudo
@Mixin(value = PressureChamberValveBlockEntity.class, remap = false)
public abstract class PressureChamberValveBlockEntityMixin {
    @Inject(
            method = "lambda$checkForRecipeRecalc$0",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateRecipe(
            SizeLimitedItemHandlerWrapper handler, PressureChamberRecipe recipe, CallbackInfo ci) {
        if (PneumaticCraftStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this)) {
            ci.cancel();
        }
    }
}

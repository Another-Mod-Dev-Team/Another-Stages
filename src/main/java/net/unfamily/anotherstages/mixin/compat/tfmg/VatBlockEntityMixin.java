package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.VatMachineRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Vat (multiblock with machine attachments — compressor, mixer, electrode,
 * freezer): a stage-locked {@code tfmg:vat} recipe is never returned by
 * {@code getMatchingRecipe}, so the vat never starts a locked reaction — no fluid
 * consumption, no machine operation, no output. The vat re-scans after a stage grant
 * without moving fluids.
 * <p>
 * The mid-cycle wrap on {@code handleRecipe} clears {@code recipe} when the active
 * recipe got stage-locked after acquisition.
 */
@Pseudo
@Mixin(value = com.drmangotea.tfmg.content.machinery.vat.base.VatBlockEntity.class, remap = false)
public abstract class VatBlockEntityMixin {
    @Shadow(remap = false)
    public VatMachineRecipe recipe;

    @WrapMethod(method = "getMatchingRecipe", remap = false)
    private VatMachineRecipe anotherStages$gateMatching(Operation<VatMachineRecipe> original) {
        VatMachineRecipe recipe = original.call();
        if (!AsConfig.mixinTfmg() || recipe == null) {
            return recipe;
        }
        var be = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        return TfmgStageGate.isRecipeBlocked(
                        recipe,
                        com.drmangotea.tfmg.registry.TFMGRecipeTypes.VAT.getType(),
                        be,
                        be.getLevel())
                ? null
                : recipe;
    }

    @WrapMethod(method = "handleRecipe", remap = false)
    private void anotherStages$gateHandle(Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedRecipe(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.VAT.getType())) {
            return;
        }
        original.call();
    }

    /** Clears {@code recipe} when it is stage-locked; true when cleared. */
    protected boolean anotherStages$clearLockedRecipe(RecipeType<?> type) {
        if (this.recipe == null) {
            return false;
        }
        var be = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        if (TfmgStageGate.isRecipeBlocked(this.recipe, type, be, be.getLevel())) {
            this.recipe = null;
            return true;
        }
        return false;
    }
}

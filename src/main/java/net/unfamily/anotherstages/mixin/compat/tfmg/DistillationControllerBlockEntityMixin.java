package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.DistillationRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Distillation Tower (multiblock controller): a stage-locked
 * {@code tfmg:distillation} recipe is never returned by {@code findRecipe}, so the
 * tower never starts distilling locked crude oil fractions. Fluid insert stays
 * allowed; the tower re-scans after a stage grant without moving fluids.
 * <p>
 * The mid-cycle wrap on {@code manageRecipe(SteelTankBlockEntity)} clears
 * {@code currentRecipe} when the active recipe got stage-locked after acquisition.
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.machinery.oil_processing.distillation_tower.controller.DistillationControllerBlockEntity.class,
        remap = false)
public abstract class DistillationControllerBlockEntityMixin {
    @Shadow(remap = false)
    public DistillationRecipe currentRecipe;

    @WrapMethod(method = "findRecipe", remap = false)
    private DistillationRecipe anotherStages$gateFind(Operation<DistillationRecipe> original) {
        DistillationRecipe recipe = original.call();
        if (!AsConfig.mixinTfmg() || recipe == null) {
            return recipe;
        }
        var self = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        return TfmgStageGate.isRecipeBlocked(
                        recipe,
                        com.drmangotea.tfmg.registry.TFMGRecipeTypes.DISTILLATION.getType(),
                        self,
                        self.getLevel())
                ? null
                : recipe;
    }

    @WrapMethod(
            method = "manageRecipe(Lcom/drmangotea/tfmg/content/decoration/tanks/steel/SteelTankBlockEntity;)V",
            remap = false)
    private void anotherStages$gateManage(
            com.drmangotea.tfmg.content.decoration.tanks.steel.SteelTankBlockEntity tank,
            Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedCurrent(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.DISTILLATION.getType())) {
            return;
        }
        original.call(tank);
    }

    /** Clears {@code currentRecipe} when it is stage-locked; true when cleared. */
    protected boolean anotherStages$clearLockedCurrent(RecipeType<?> type) {
        if (currentRecipe == null) {
            return false;
        }
        var be = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        if (TfmgStageGate.isRecipeBlocked(currentRecipe, type, be, be.getLevel())) {
            currentRecipe = null;
            return true;
        }
        return false;
    }
}

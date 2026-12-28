package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.IndustrialBlastingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Blast Furnace (output hatch of the multiblock, industrial blasting): a
 * stage-locked {@code tfmg:industrial_blasting} recipe is never returned by
 * {@code findRecipe}, so the furnace never starts smelting locked ores — no flux or
 * hot-air consumption, no output. The furnace re-scans after a stage grant.
 * <p>
 * The mid-cycle wrap on {@code manageRecipe} clears {@code currentRecipe} when the
 * active recipe got stage-locked after acquisition.
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.machinery.metallurgy.blast_furnace.BlastFurnaceOutputBlockEntity.class,
        remap = false)
public abstract class BlastFurnaceOutputBlockEntityMixin {
    @Shadow(remap = false)
    public IndustrialBlastingRecipe currentRecipe;

    @WrapMethod(method = "findRecipe", remap = false)
    private IndustrialBlastingRecipe anotherStages$gateFind(Operation<IndustrialBlastingRecipe> original) {
        IndustrialBlastingRecipe recipe = original.call();
        if (!AsConfig.mixinTfmg() || recipe == null) {
            return recipe;
        }
        var self = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        return TfmgStageGate.isRecipeBlocked(
                        recipe,
                        com.drmangotea.tfmg.registry.TFMGRecipeTypes.INDUSTRIAL_BLASTING.getType(),
                        self,
                        self.getLevel())
                ? null
                : recipe;
    }

    @WrapMethod(method = "manageRecipe", remap = false)
    private void anotherStages$gateManage(Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedCurrent(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.INDUSTRIAL_BLASTING.getType())) {
            return;
        }
        original.call();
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

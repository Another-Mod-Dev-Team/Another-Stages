package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.HotBlastRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Blast Stove (hot blast): a stage-locked {@code tfmg:hot_blast} recipe is never
 * returned by {@code findRecipe}, so no hot air is produced from locked fuels. The
 * stove re-scans after a stage grant without draining the input tanks.
 * <p>
 * The mid-cycle wrap on {@code manageRecipe} clears {@code currentRecipe} when the
 * active recipe got stage-locked after acquisition — the partial tank state stays
 * consistent (drain and fill happen atomically at cycle end).
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.machinery.metallurgy.blast_stove.BlastStoveBlockEntity.class,
        remap = false)
public abstract class BlastStoveBlockEntityMixin {
    @Shadow(remap = false)
    public HotBlastRecipe currentRecipe;

    @WrapMethod(method = "findRecipe", remap = false)
    private HotBlastRecipe anotherStages$gateFind(Operation<HotBlastRecipe> original) {
        HotBlastRecipe recipe = original.call();
        if (!AsConfig.mixinTfmg() || recipe == null) {
            return recipe;
        }
        var self = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        return TfmgStageGate.isRecipeBlocked(
                        recipe,
                        com.drmangotea.tfmg.registry.TFMGRecipeTypes.HOT_BLAST.getType(),
                        self,
                        self.getLevel())
                ? null
                : recipe;
    }

    @WrapMethod(method = "manageRecipe", remap = false)
    private void anotherStages$gateManage(Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedCurrent(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.HOT_BLAST.getType())) {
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

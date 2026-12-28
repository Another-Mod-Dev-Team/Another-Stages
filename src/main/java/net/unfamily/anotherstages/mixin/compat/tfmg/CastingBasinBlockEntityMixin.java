package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.CastingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Casting Basin: a stage-locked {@code tfmg:casting} recipe is never returned by
 * {@code findRecipe}, so no cast output is rolled from locked fluids. Fluid insert
 * stays allowed; the basin re-scans after a stage grant without moving fluids.
 * <p>
 * The mid-cycle wrap on {@code manageRecipe} clears {@code currentRecipe} when the
 * active recipe got stage-locked after acquisition, preventing the final drain+roll.
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.machinery.metallurgy.casting_basin.CastingBasinBlockEntity.class,
        remap = false)
public abstract class CastingBasinBlockEntityMixin {
    @Shadow(remap = false)
    public CastingRecipe currentRecipe;

    @WrapMethod(method = "findRecipe", remap = false)
    private CastingRecipe anotherStages$gateFind(Operation<CastingRecipe> original) {
        CastingRecipe recipe = original.call();
        if (!AsConfig.mixinTfmg() || recipe == null) {
            return recipe;
        }
        var self = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        return TfmgStageGate.isRecipeBlocked(
                        recipe,
                        com.drmangotea.tfmg.registry.TFMGRecipeTypes.CASTING.getType(),
                        self,
                        self.getLevel())
                ? null
                : recipe;
    }

    @WrapMethod(method = "manageRecipe", remap = false)
    private void anotherStages$gateManage(Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedCurrent(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.CASTING.getType())) {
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

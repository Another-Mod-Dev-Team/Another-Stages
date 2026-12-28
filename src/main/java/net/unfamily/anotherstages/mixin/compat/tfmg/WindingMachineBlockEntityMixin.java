package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.WindingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Winding Machine: a stage-locked {@code tfmg:winding} recipe is never acquired
 * by {@code findRecipe} and never applied by {@code performRecipe} — no spool turns,
 * no coil output. The machine re-scans after a stage grant without consuming the
 * input or the spool.
 * <p>
 * {@code findRecipe} may also return a sequenced-assembly sub-recipe; the id lookup
 * uses the winding type holder list, which covers both plain and SA-converted ids.
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.machinery.misc.winding_machine.WindingMachineBlockEntity.class,
        remap = false)
public abstract class WindingMachineBlockEntityMixin {
    @Shadow(remap = false)
    public WindingRecipe recipe;

    @WrapMethod(method = "findRecipe", remap = false)
    private void anotherStages$gateFind(Operation<Void> original) {
        original.call();
        if (!AsConfig.mixinTfmg() || this.recipe == null) {
            return;
        }
        var be = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
        if (TfmgStageGate.isRecipeBlocked(
                this.recipe,
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.WINDING.getType(),
                be,
                be.getLevel())) {
            this.recipe = null;
        }
    }

    @WrapMethod(method = "performRecipe", remap = false)
    private void anotherStages$gatePerform(Operation<Void> original) {
        if (AsConfig.mixinTfmg() && anotherStages$clearLockedRecipe(
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.WINDING.getType())) {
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

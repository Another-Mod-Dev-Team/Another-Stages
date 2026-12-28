package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.PolarizingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Polarizer block entity: mid-cycle guard clearing {@code recipe} when the
 * active {@code tfmg:polarizing} recipe got stage-locked after acquisition, so the
 * capacitors never finish a locked charge cycle. Acquisition itself is gated in
 * {@code PolarizerCommonsMixin} (static lookup shared with the lightning conversion).
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.electricity.utilities.polarizer.PolarizerBlockEntity.class,
        remap = false)
public abstract class PolarizerBlockEntityMixin {
    @Shadow(remap = false)
    public PolarizingRecipe recipe;

    @WrapMethod(method = "performRecipe", remap = false)
    private void anotherStages$gatePerform(
            PolarizingRecipe recipe, Operation<Void> original) {
        if (AsConfig.mixinTfmg() && recipe != null) {
            var be = (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
            if (TfmgStageGate.isRecipeBlocked(
                    recipe,
                    com.drmangotea.tfmg.registry.TFMGRecipeTypes.POLARIZING.getType(),
                    be,
                    be.getLevel())) {
                this.recipe = null;
                return;
            }
        }
        original.call();
    }
}

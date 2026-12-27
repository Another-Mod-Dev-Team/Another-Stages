package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import thedarkcolour.exdeorum.blockentity.MechanicalHammerBlockEntity;
import thedarkcolour.exdeorum.recipe.hammer.HammerRecipe;

/** Mechanical Hammer: refuse a stage-locked hammer recipe so the crush does not start. */
@Pseudo
@Mixin(value = MechanicalHammerBlockEntity.class, remap = false)
public abstract class MechanicalHammerBlockEntityMixin {
    @WrapMethod(method = "canFitResultIntoOutput", remap = false)
    private HammerRecipe anotherStages$gateRecipe(ItemStack input, Operation<HammerRecipe> original) {
        ExDeorumStageGate.pushMachine((BlockEntity) (Object) this);
        try {
            HammerRecipe recipe = original.call(input);
            return ExDeorumStageGate.filterOne(recipe, ExDeorumStageGate.contextLevel());
        } finally {
            ExDeorumStageGate.popMachine();
        }
    }
}

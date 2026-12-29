package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.devdyna.justdynathings.common.recipes.anvils.eclipsealloy.RepairEclipseAlloyAnvilRecipe;
import com.devdyna.justdynathings.init.builder.repair_anvils.eclipsealloy.EclipseAlloyAnvilBE;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Pseudo
@Mixin(value = EclipseAlloyAnvilBE.class, remap = false)
public abstract class EclipseAlloyAnvilBEMixin {
    @ModifyReturnValue(method = "getRecipe", at = @At("RETURN"), remap = false)
    private Optional<RecipeHolder<RepairEclipseAlloyAnvilRecipe>> anotherStages$gate(
            Optional<RecipeHolder<RepairEclipseAlloyAnvilRecipe>> found) {
        JustDynaThingsStageGate.pushMachine((BlockEntity) (Object) this);
        try {
            @SuppressWarnings("unchecked")
            Optional<RecipeHolder<?>> gated = JustDynaThingsStageGate.gateHolder((Optional) found);
            return (Optional) gated;
        } finally {
            JustDynaThingsStageGate.pop();
        }
    }
}

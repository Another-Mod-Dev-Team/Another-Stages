package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.ClocheBlockEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Garden Cloche: skip growth while the cached recipe is stage-locked. Insert stays allowed. */
@Pseudo
@Mixin(value = ClocheBlockEntity.class, remap = false)
public abstract class ClocheBlockEntityMixin {
    @Shadow
    public java.util.function.Supplier<ClocheRecipe> cachedRecipe;

    @WrapMethod(method = "tickServer", remap = false)
    private void anotherStages$gateTick(Operation<Void> original) {
        ImmersiveEngineeringStageGate.push((BlockEntity) (Object) this);
        try {
            ClocheRecipe recipe = this.cachedRecipe == null ? null : this.cachedRecipe.get();
            if (ImmersiveEngineeringStageGate.filterRecipe(recipe) == null && recipe != null) {
                return;
            }
            original.call();
        } finally {
            ImmersiveEngineeringStageGate.pop();
        }
    }
}

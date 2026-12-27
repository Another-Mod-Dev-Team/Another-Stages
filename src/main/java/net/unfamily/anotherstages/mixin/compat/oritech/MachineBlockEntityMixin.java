package net.unfamily.anotherstages.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.oritech.OritechStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rearth.oritech.block.base.entity.MachineBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;

/** Process machines / generators: locked recipe becomes EMPTY so work does not start. */
@Pseudo
@Mixin(value = MachineBlockEntity.class, remap = false)
public abstract class MachineBlockEntityMixin {
    @WrapMethod(method = "findActiveRecipe", remap = false)
    private OritechRecipe anotherStages$gateFindActive(Operation<OritechRecipe> original) {
        return OritechStageGate.filterRecipe(original.call(), (BlockEntity) (Object) this);
    }
}

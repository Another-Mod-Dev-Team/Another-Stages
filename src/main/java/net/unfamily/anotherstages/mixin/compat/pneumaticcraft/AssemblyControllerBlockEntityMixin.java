package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.desht.pneumaticcraft.common.block.entity.processing.AssemblyControllerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Assembly Controller: binds this BE as the assembly subject so program recipe
 * lists can apply {@code MachineOwners} and world-stage locks for this machine.
 */
@Pseudo
@Mixin(value = AssemblyControllerBlockEntity.class, remap = false)
public abstract class AssemblyControllerBlockEntityMixin {
    @WrapMethod(method = "tickServer", remap = false)
    private void anotherStages$bindController(Operation<Void> original) {
        PneumaticCraftStageGate.pushAssemblyController((BlockEntity) (Object) this);
        try {
            original.call();
        } finally {
            PneumaticCraftStageGate.popAssemblyController();
        }
    }
}

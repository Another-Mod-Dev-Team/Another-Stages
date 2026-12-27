package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.FluidLaserBaseTile;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Fluid Laser Base: bind the machine while working so locked drill recipes are skipped. */
@Pseudo
@Mixin(value = FluidLaserBaseTile.class, remap = false)
public abstract class FluidLaserBaseTileMixin {
    @WrapMethod(method = "onWork", remap = false)
    private void anotherStages$gateWork(Operation<Void> original) {
        IndustrialForegoingStageGate.push((BlockEntity) (Object) this);
        try {
            original.call();
        } finally {
            IndustrialForegoingStageGate.pop();
        }
    }
}

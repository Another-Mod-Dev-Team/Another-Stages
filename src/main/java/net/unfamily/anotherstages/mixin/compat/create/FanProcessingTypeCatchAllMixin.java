package net.unfamily.anotherstages.mixin.compat.create;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.create.CreateFanSubject;
import net.unfamily.anotherstages.compat.create.CreateFanTypeGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Collections;
import java.util.List;

/**
 * Catch-all fan processing gate: wraps {@link FanProcessingType} {@code canProcess} /
 * {@code process} on the interface so <strong>every</strong> registered addon type is
 * gated (Garnished dye blowing / freezing, Dreams n' Desires seething / sanding /
 * freezing / dragon breathing, Create Dragons Plus ending / freezing, …) without a
 * per-type mixin. The four vanilla Create types keep their dedicated per-type mixins
 * and are skipped inside {@link CreateFanTypeGate}.
 * Subject is the ItemEntity thrower via {@link CreateFanSubject}.
 */
@Pseudo
@Mixin(value = FanProcessingType.class, remap = false)
public interface FanProcessingTypeCatchAllMixin {
    @WrapMethod(method = "canProcess", remap = false)
    private boolean anotherStages$gateCanProcess(ItemStack stack, Level level, Operation<Boolean> original) {
        boolean originalResult = original.call(stack, level);
        if (!AsConfig.mixinCreateFanTypes() || !originalResult) {
            return originalResult;
        }
        return !CreateFanTypeGate.isBlocked((FanProcessingType) (Object) this, stack, level);
    }

    @WrapMethod(method = "process", remap = false)
    private List<ItemStack> anotherStages$gateProcess(ItemStack stack, Level level, Operation<List<ItemStack>> original) {
        List<ItemStack> result = original.call(stack, level);
        if (!AsConfig.mixinCreateFanTypes() || result == null || result.isEmpty()) {
            return result;
        }
        if (CreateFanTypeGate.isBlocked((FanProcessingType) (Object) this, stack, level)) {
            return Collections.emptyList();
        }
        return result;
    }
}

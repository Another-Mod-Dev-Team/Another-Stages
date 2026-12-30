package net.unfamily.anotherstages.mixin.compat.create;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.create.CreateFanSubject;
import net.unfamily.anotherstages.compat.create.CreateFanTypeGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Push ItemEntity thrower/owner into {@link CreateFanSubject} around fan entity processing.
 * Catch-all addon fan gating wraps {@link FanProcessingType} call sites here: Mixin cannot
 * {@code @WrapMethod} interface methods, and every registered type is invoked from
 * {@link FanProcessing}.
 */
@Mixin(value = FanProcessing.class, remap = false)
public abstract class FanProcessingMixin {
    @WrapMethod(
            method = "canProcess(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z",
            remap = false)
    private static boolean anotherStages$withSubjectCanProcess(
            ItemEntity entity, FanProcessingType type, Operation<Boolean> original) {
        return withSubject(entity, () -> original.call(entity, type));
    }

    @WrapMethod(
            method = "applyProcessing(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z",
            remap = false)
    private static boolean anotherStages$withSubjectApply(
            ItemEntity entity, FanProcessingType type, Operation<Boolean> original) {
        return withSubject(entity, () -> original.call(entity, type));
    }

    @WrapOperation(
            method = "canProcess(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;canProcess(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Z",
                            remap = false),
            remap = false)
    private static boolean anotherStages$gateEntityCanProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<Boolean> original) {
        return gateCanProcess(type, stack, level, original);
    }

    @WrapOperation(
            method = "applyProcessing(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;process(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Ljava/util/List;",
                            remap = false),
            remap = false)
    private static List<ItemStack> anotherStages$gateEntityProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<List<ItemStack>> original) {
        return gateProcess(type, stack, level, original);
    }

    @WrapOperation(
            method =
                    "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;canProcess(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Z",
                            remap = false),
            remap = false)
    private static boolean anotherStages$gateBeltCanProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<Boolean> original) {
        return gateCanProcess(type, stack, level, original);
    }

    @WrapOperation(
            method =
                    "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;process(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Ljava/util/List;",
                            remap = false),
            remap = false)
    private static List<ItemStack> anotherStages$gateBeltProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<List<ItemStack>> original) {
        return gateProcess(type, stack, level, original);
    }

    private static boolean gateCanProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<Boolean> original) {
        boolean originalResult = original.call(type, stack, level);
        if (!AsConfig.mixinCreateFanTypes() || !originalResult) {
            return originalResult;
        }
        return !CreateFanTypeGate.isBlocked(type, stack, level);
    }

    private static List<ItemStack> gateProcess(
            FanProcessingType type, ItemStack stack, Level level, Operation<List<ItemStack>> original) {
        List<ItemStack> result = original.call(type, stack, level);
        if (!AsConfig.mixinCreateFanTypes() || result == null || result.isEmpty()) {
            return result;
        }
        if (CreateFanTypeGate.isBlocked(type, stack, level)) {
            return Collections.emptyList();
        }
        return result;
    }

    private static boolean withSubject(ItemEntity entity, java.util.function.BooleanSupplier call) {
        if (!AsConfig.mixinCreate() || entity == null) {
            return call.getAsBoolean();
        }
        UUID owner = null;
        Entity thrower = entity.getOwner();
        if (thrower != null) {
            owner = thrower.getUUID();
        }
        CreateFanSubject.push(owner);
        try {
            return call.getAsBoolean();
        } finally {
            CreateFanSubject.clear();
        }
    }
}

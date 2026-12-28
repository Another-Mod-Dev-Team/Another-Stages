package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.OreLaserBaseTile;
import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;

/** Ore Laser Base: skip a stage-locked drill recipe so mining does not start. */
@Mixin(value = OreLaserBaseTile.class, remap = false)
public abstract class OreLaserBaseTileMixin {
    @WrapMethod(method = "processRecipe", remap = false)
    private Weighted<ItemStack> anotherStages$gateProcess(
            LaserDrillOreRecipe recipe, VoxelShape shape, Operation<Weighted<ItemStack>> original) {
        if (IndustrialForegoingStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this)) {
            return new Weighted<>(ItemStack.EMPTY, 1);
        }
        return original.call(recipe, shape);
    }

    @WrapMethod(method = "executeRecipe", remap = false)
    private Weighted<ItemStack> anotherStages$gateExecute(
            LaserDrillOreRecipe recipe, Operation<Weighted<ItemStack>> original) {
        if (IndustrialForegoingStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this)) {
            return new Weighted<>(ItemStack.EMPTY, 1);
        }
        return original.call(recipe);
    }
}

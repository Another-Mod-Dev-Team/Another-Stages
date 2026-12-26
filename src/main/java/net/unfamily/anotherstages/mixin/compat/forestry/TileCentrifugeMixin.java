package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.api.core.machines.ICentrifugeRecipe;
import forestry.core.content.machines.tiles.CentrifugeBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayDeque;

/**
 * Forestry Centrifuge: refuse a new locked cycle. Already-produced pending
 * outputs may still drain into the inventory.
 */
@Pseudo
@Mixin(value = CentrifugeBlockEntity.class, remap = false)
public abstract class TileCentrifugeMixin {
    @Shadow(remap = false)
    private ICentrifugeRecipe currentRecipe;

    @Shadow(remap = false)
    private ArrayDeque<ItemStack> pendingProducts;

    @WrapMethod(method = "hasWork", remap = false)
    private boolean anotherStages$gateHasWork(Operation<Boolean> original) {
        boolean work = original.call();
        if (!work) {
            return false;
        }
        if (pendingProducts != null && !pendingProducts.isEmpty()) {
            return true;
        }
        return !ForestryStageGate.blockedRecipe(currentRecipe, (BlockEntity) (Object) this);
    }

    @WrapMethod(method = "workCycle", remap = false)
    private boolean anotherStages$gateWorkCycle(Operation<Boolean> original) {
        if (pendingProducts != null && !pendingProducts.isEmpty()) {
            return original.call();
        }
        if (ForestryStageGate.blockedRecipe(currentRecipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call();
    }
}

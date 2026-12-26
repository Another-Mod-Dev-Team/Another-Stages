package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.api.core.machines.IMoistenerRecipe;
import forestry.core.content.machines.tiles.MoistenerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Forestry Moistener: drop a stage-locked recipe after lookup so {@code serverTick}
 * does not drain fluid or advance production. Pending outputs may still be inserted.
 */
@Pseudo
@Mixin(value = MoistenerBlockEntity.class, remap = false)
public abstract class TileMoistenerMixin {
    @Shadow(remap = false)
    private IMoistenerRecipe currentRecipe;

    @WrapMethod(method = "checkRecipe", remap = false)
    private void anotherStages$gateCheckRecipe(Operation<Void> original) {
        original.call();
        if (ForestryStageGate.blockedRecipe(currentRecipe, (BlockEntity) (Object) this)) {
            currentRecipe = null;
        }
    }
}

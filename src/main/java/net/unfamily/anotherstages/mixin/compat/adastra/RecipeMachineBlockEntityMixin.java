package net.unfamily.anotherstages.mixin.compat.adastra;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import earth.terrarium.adastra.common.blockentities.base.RecipeMachineBlockEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.adastra.AdAstraStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Compressor / Oxygen Loader / Fuel Refinery / Cryo Freezer: {@code canCraft} false
 * while the active recipe is stage-locked, so cook progress does not start.
 * Insert stays allowed.
 */
@Pseudo
@Mixin(value = RecipeMachineBlockEntity.class, remap = false)
public abstract class RecipeMachineBlockEntityMixin {
    @Shadow
    protected Recipe<?> recipe;

    @WrapMethod(method = "canCraft", remap = false)
    private boolean anotherStages$gateCanCraft(Operation<Boolean> original) {
        if (AdAstraStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call();
    }
}

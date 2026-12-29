package net.unfamily.anotherstages.mixin.compat.adastra;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import earth.terrarium.adastra.common.blockentities.machines.NasaWorkbenchBlockEntity;
import earth.terrarium.adastra.common.recipes.machines.NasaWorkbenchRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.adastra.AdAstraStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * NASA Workbench: a stage-locked rocket recipe never crafts. The 14 input slots
 * stay filled; {@code canCraft} is the start gate used by {@code serverTick}.
 */
@Pseudo
@Mixin(value = NasaWorkbenchBlockEntity.class, remap = false)
public abstract class NasaWorkbenchBlockEntityMixin {
    @Shadow
    protected NasaWorkbenchRecipe recipe;

    @WrapMethod(method = "canCraft", remap = false)
    private boolean anotherStages$gateCanCraft(Operation<Boolean> original) {
        if (AdAstraStageGate.recipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call();
    }
}

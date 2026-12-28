package net.unfamily.anotherstages.mixin.compat.createbigcannons;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.createbigcannons.CbcStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Create Big Cannons built-up cannon heating (layered big cannon BE): the heater
 * resolves {@code createbigcannons:built_up_heating} block recipes through
 * {@code BlockRecipeFinder.get(key, level, this::matchingRecipeCache)}. Wrapping
 * {@code matchingRecipeCache} removes locked recipes from the finder result, so
 * {@code tryFinishHeating} (wand use / heating tick) matches nothing and the layered
 * barrel is never assembled — the fluid/layers stay in place and the wand action is a
 * no-op. The cannon re-resolves after a stage grant and heats normally.
 */
@Pseudo
@Mixin(value = rbasamoyai.createbigcannons.crafting.builtup.LayeredBigCannonBlockEntity.class, remap = false)
public abstract class LayeredBigCannonBlockEntityMixin {
    @WrapMethod(method = "matchingRecipeCache", remap = false)
    private boolean anotherStages$gateCache(
            rbasamoyai.createbigcannons.crafting.BlockRecipe recipe, Operation<Boolean> original) {
        boolean match = original.call(recipe);
        if (!match || !AsConfig.mixinCreateBigCannons()) {
            return match;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        return !CbcStageGate.isBlockRecipeBlocked(recipe, self, self.getLevel());
    }
}

package net.unfamily.anotherstages.mixin.compat.createbigcannons;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.createbigcannons.CbcStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Create Big Cannons cannon cast (multiblock): locked
 * {@code createbigcannons:cannon_casting} recipes are removed from
 * {@code updateRecipes}, so the per-layer {@code recipes} map misses the shape — the
 * cast reports an invalid-casting error instead of starting, and {@code finishCasting}
 * breaks on the missing recipe without assembling the cannon. Molten metal poured in
 * stays stored; the cast starts normally after a stage grant.
 * <p>
 * {@code matchingRecipeCache} filters the shared finder list (acquisition path);
 * {@code finishCasting} is the final assembly guard for recipes locked mid-cast.
 */
@Pseudo
@Mixin(
        value = rbasamoyai.createbigcannons.crafting.casting.AbstractCannonCastBlockEntity.class,
        remap = false)
public abstract class AbstractCannonCastBlockEntityMixin {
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

    @WrapMethod(method = "finishCasting", remap = false)
    private void anotherStages$gateFinish(Operation<Void> original) {
        if (AsConfig.mixinCreateBigCannons()) {
            BlockEntity self = (BlockEntity) (Object) this;
            var level = self.getLevel();
            if (level != null && !level.isClientSide() && CbcStageGate.anyCastRecipeBlocked(this, level)) {
                return;
            }
        }
        original.call();
    }
}

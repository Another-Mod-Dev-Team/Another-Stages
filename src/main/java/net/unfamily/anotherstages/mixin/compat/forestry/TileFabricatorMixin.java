package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.api.core.machines.IFabricatorRecipe;
import forestry.core.content.machines.tiles.FabricatorBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forestry Thermionic Fabricator: refuse locked fabricator crafts and smelting melts.
 * {@code trySmelting} is private and runs from {@code serverTick} independently of
 * {@code hasWork} / {@code getRecipe}. Inject HEAD so a locked melt never consumes
 * the smelting slot (glass, sand, wax, …) or fills the tank.
 */
@Pseudo
@Mixin(value = FabricatorBlockEntity.class, remap = false)
public abstract class TileFabricatorMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private IFabricatorRecipe anotherStages$gateGetRecipe(Operation<IFabricatorRecipe> original) {
        IFabricatorRecipe recipe = original.call();
        if (ForestryStageGate.blockedRecipe(recipe, (BlockEntity) (Object) this)) {
            return null;
        }
        return recipe;
    }

    @Inject(method = "trySmelting", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateTrySmelting(CallbackInfo ci) {
        if (anotherStages$meltingLocked()) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "hasWork", remap = false)
    private boolean anotherStages$gateHasWork(Operation<Boolean> original) {
        boolean work = original.call();
        if (!work || !anotherStages$meltingLocked()) {
            return work;
        }
        FabricatorBlockEntity self = (FabricatorBlockEntity) (Object) this;
        // Keep heating/crafting when a plan is present; craft start is gated by getRecipe.
        ItemStack plan = self.getItem(1);
        return plan != null && !plan.isEmpty();
    }

    private boolean anotherStages$meltingLocked() {
        FabricatorBlockEntity self = (FabricatorBlockEntity) (Object) this;
        Level level = ((BlockEntity) (Object) self).getLevel();
        if (level == null || level.isClientSide() || !ForestryStageGate.enabled()) {
            return false;
        }
        return ForestryStageGate.blockedMelting(self.getItem(0), (BlockEntity) (Object) self);
    }
}


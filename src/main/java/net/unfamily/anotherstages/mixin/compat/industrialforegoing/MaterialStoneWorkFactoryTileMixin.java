package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.MaterialStoneWorkFactoryTile;
import com.buuz135.industrial.recipe.StoneWorkGenerateRecipe;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Material StoneWork Factory: hide a stage-locked generate recipe so work does not start. */
@Pseudo
@Mixin(value = MaterialStoneWorkFactoryTile.class, remap = false)
public abstract class MaterialStoneWorkFactoryTileMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private Optional<StoneWorkGenerateRecipe> anotherStages$gateRecipe(
            Operation<Optional<StoneWorkGenerateRecipe>> original) {
        Optional<StoneWorkGenerateRecipe> recipe = original.call();
        if (recipe.isPresent()
                && IndustrialForegoingStageGate.recipeBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }

    @WrapMethod(
            method =
                    "process(Lcom/hrznstudio/titanium/component/inventory/SidedInventoryComponent;Lcom/hrznstudio/titanium/component/inventory/SidedInventoryComponent;Lcom/buuz135/industrial/block/resourceproduction/tile/MaterialStoneWorkFactoryTile$StoneWorkAction;Z)Z",
            remap = false)
    private boolean anotherStages$gateProcess(
            SidedInventoryComponent<?> from,
            SidedInventoryComponent<?> to,
            MaterialStoneWorkFactoryTile.StoneWorkAction action,
            boolean simulate,
            Operation<Boolean> original) {
        IndustrialForegoingStageGate.push((BlockEntity) (Object) this);
        try {
            return original.call(from, to, action, simulate);
        } finally {
            IndustrialForegoingStageGate.pop();
        }
    }
}

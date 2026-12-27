package net.unfamily.anotherstages.mixin.compat.mysticalagriculture;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.mysticalagriculture.MysticalAgricultureStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;

/** Hide a stage-locked active recipe so the machine does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = SouliumSpawnerTileEntity.class, remap = false)
public abstract class SouliumSpawnerTileEntityMixin {
    @WrapMethod(method = "getActiveRecipe", remap = false)
    private com.blakebr0.mysticalagriculture.api.crafting.ISouliumSpawnerRecipe anotherStages$gateActiveRecipe(Operation<com.blakebr0.mysticalagriculture.api.crafting.ISouliumSpawnerRecipe> original) {
        return MysticalAgricultureStageGate.filterActive(original.call(), (BlockEntity) (Object) this);
    }
}

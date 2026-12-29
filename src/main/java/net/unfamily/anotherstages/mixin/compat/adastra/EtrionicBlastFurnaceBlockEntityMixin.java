package net.unfamily.anotherstages.mixin.compat.adastra;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import earth.terrarium.adastra.common.blockentities.machines.EtrionicBlastFurnaceBlockEntity;
import earth.terrarium.adastra.common.recipes.machines.AlloyingRecipe;
import earth.terrarium.common_storage_lib.storage.base.ValueStorage;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.adastra.AdAstraStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Etrionic Blast Furnace: blasting uses vanilla blasting ids; alloying uses
 * {@code ad_astra:alloying}. Locked slots skip cooking. Insert stays allowed.
 */
@Pseudo
@Mixin(value = EtrionicBlastFurnaceBlockEntity.class, remap = false)
public abstract class EtrionicBlastFurnaceBlockEntityMixin {
    @Shadow
    private AlloyingRecipe alloyingRecipe;

    @WrapMethod(method = "canCraft", remap = false)
    private boolean anotherStages$gateBlasting(
            ValueStorage energy, BlastingRecipe recipe, int slot, Operation<Boolean> original) {
        if (AdAstraStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call(energy, recipe, slot);
    }

    @WrapMethod(method = "canCraftAlloying", remap = false)
    private boolean anotherStages$gateAlloying(Operation<Boolean> original) {
        if (AdAstraStageGate.recipeBlocked(this.alloyingRecipe, (BlockEntity) (Object) this)) {
            return false;
        }
        return original.call();
    }
}

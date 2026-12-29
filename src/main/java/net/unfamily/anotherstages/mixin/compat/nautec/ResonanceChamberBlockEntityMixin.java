package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.ResonanceChamberBlockEntity;
import com.breakinblocks.nautec.content.recipes.ResonanceCraftingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Resonance Chamber: {@code findRecipe} returns null while locked, so
 * {@code tryCraft} never consumes the input. Insert stays allowed.
 */
@Pseudo
@Mixin(value = ResonanceChamberBlockEntity.class, remap = false)
public abstract class ResonanceChamberBlockEntityMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private ResonanceCraftingRecipe anotherStages$gateFindRecipe(
            ItemStack input, Operation<ResonanceCraftingRecipe> original) {
        ResonanceCraftingRecipe recipe = original.call(input);
        return NautecStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this) ? null : recipe;
    }
}

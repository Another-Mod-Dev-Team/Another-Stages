package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.api.blockentities.LaserBlockEntity;
import com.breakinblocks.nautec.content.recipes.ItemTransformationRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * In-world laser item transformation ({@code nautec:item_transformation}):
 * {@code getCurrentRecipe} returns empty while locked, so the beam never starts
 * transforming the dropped item.
 */
@Pseudo
@Mixin(value = LaserBlockEntity.class, remap = false)
public abstract class LaserBlockEntityMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    private Optional<ItemTransformationRecipe> anotherStages$gateTransform(
            ItemStack stack, float purity, int power, Operation<Optional<ItemTransformationRecipe>> original) {
        Optional<ItemTransformationRecipe> found = original.call(stack, purity, power);
        if (found.isPresent() && NautecStageGate.recipeBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }
}

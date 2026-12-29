package net.unfamily.anotherstages.mixin.compat.nautec;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.portingdeadmods.nautec.api.blockentities.LaserBlockEntity;
import com.portingdeadmods.nautec.content.recipes.ItemTransformationRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Original NauTec in-world laser item transformation: {@code getCurrentRecipe}
 * returns empty while locked, so the beam never starts transforming the drop.
 */
@Pseudo
@Mixin(value = LaserBlockEntity.class, remap = false)
public abstract class OriginalLaserBlockEntityMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    private Optional<ItemTransformationRecipe> anotherStages$gateTransform(
            ItemStack stack, Operation<Optional<ItemTransformationRecipe>> original) {
        Optional<ItemTransformationRecipe> found = original.call(stack);
        if (found.isPresent() && NautecStageGate.recipeBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }
}

package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.LaserPurificationSmelterBlockEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Laser Purification Smelter uses vanilla smelting recipes. A locked smelting id
 * yields an empty result so the slot is not smelted. Insert stays allowed.
 */
@Pseudo
@Mixin(value = LaserPurificationSmelterBlockEntity.class, remap = false)
public abstract class LaserPurificationSmelterBlockEntityMixin {
    @WrapMethod(method = "result", remap = false)
    private ItemStack anotherStages$gateResult(
            ServerLevel level, int slot, ItemStack input, Operation<ItemStack> original) {
        ItemStack out = original.call(level, slot, input);
        if (out.isEmpty() || input.isEmpty() || !NautecStageGate.enabled()) {
            return out;
        }
        Optional<RecipeHolder<SmeltingRecipe>> holder = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input.copyWithCount(1)), level);
        if (holder.isPresent()
                && NautecStageGate.holderBlocked(holder.get(), (BlockEntity) (Object) this)) {
            return ItemStack.EMPTY;
        }
        return out;
    }
}

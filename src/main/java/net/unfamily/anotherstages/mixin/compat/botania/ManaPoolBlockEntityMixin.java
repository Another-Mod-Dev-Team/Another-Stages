package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.api.recipe.ManaInfusionRecipe;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/** Mana Pool infusion: a locked recipe resolves as unmatched. */
@Pseudo
@Mixin(value = ManaPoolBlockEntity.class, remap = false)
public abstract class ManaPoolBlockEntityMixin {
    @Inject(method = "collideEntityItem", at = @At("HEAD"), remap = false)
    private void anotherStages$push(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.push((BlockEntity) (Object) this, BotaniaStageGate.throwerOf(item));
    }

    @Inject(method = "collideEntityItem", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.pop();
    }

    @ModifyReturnValue(method = "getMatchingRecipeHolder", at = @At("RETURN"), remap = false)
    private RecipeHolder<ManaInfusionRecipe> anotherStages$gate(
            RecipeHolder<ManaInfusionRecipe> holder, ItemStack stack, BlockState catalyst) {
        return BotaniaStageGate.holderBlocked(holder, (BlockEntity) (Object) this) ? null : holder;
    }
}

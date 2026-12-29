package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.api.recipe.ManaInfusionRecipe;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/** Mana Pool infusion is a process: locked recipes do not start. */
@Pseudo
@Mixin(value = ManaPoolBlockEntity.class, remap = false)
public abstract class ManaPoolBlockEntityMixin {
    @Inject(method = "collideEntityItem", at = @At("HEAD"), remap = false)
    private void anotherStages$pushCollide(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.push((BlockEntity) (Object) this, BotaniaStageGate.throwerOf(item));
    }

    @Inject(method = "collideEntityItem", at = @At("RETURN"), remap = false)
    private void anotherStages$popCollide(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.pop();
    }

    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$pushTick(
            Level level, BlockPos pos, BlockState state, ManaPoolBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$popTick(
            Level level, BlockPos pos, BlockState state, ManaPoolBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.pop();
    }

    @ModifyReturnValue(method = "getMatchingRecipeHolder", at = @At("RETURN"), remap = false)
    private RecipeHolder<ManaInfusionRecipe> anotherStages$gateHolder(
            RecipeHolder<ManaInfusionRecipe> holder, ItemStack stack, BlockState catalyst) {
        BlockEntity be = (BlockEntity) (Object) this;
        return BotaniaStageGate.holderBlocked(holder, be.getLevel()) ? null : holder;
    }
}

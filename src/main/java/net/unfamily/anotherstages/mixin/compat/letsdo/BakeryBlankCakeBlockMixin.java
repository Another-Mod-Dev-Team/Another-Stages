package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.bakery.core.block.BlankCakeBlock;
import net.satisfy.bakery.core.recipe.BlankCakeInteractionInput;
import net.satisfy.bakery.core.recipe.BlankCakeInteractionRecipe;
import net.satisfy.bakery.core.registry.RecipeTypeRegistry;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blank Cake interaction is player-interactive. A locked cake recipe does not apply. */
@Pseudo
@Mixin(value = BlankCakeBlock.class, remap = false)
public abstract class BakeryBlankCakeBlockMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateUse(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level == null || level.isClientSide() || player == null || stack == null) {
            return;
        }
        RecipeHolder<BlankCakeInteractionRecipe> holder = level.getRecipeManager()
                .getRecipeFor(
                        RecipeTypeRegistry.BLANK_CAKE_INTERACTION_TYPE.get(),
                        new BlankCakeInteractionInput(stack),
                        level)
                .orElse(null);
        if (LetsDoStageGate.holderBlockedForPlayer(holder, player, level)) {
            cir.setReturnValue(ItemInteractionResult.FAIL);
        }
    }
}

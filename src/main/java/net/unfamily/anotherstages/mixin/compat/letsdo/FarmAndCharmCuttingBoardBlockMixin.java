package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.satisfy.farm_and_charm.core.block.CuttingBoardBlock;
import net.satisfy.farm_and_charm.core.block.entity.CuttingBoardBlockEntity;
import net.satisfy.farm_and_charm.core.recipe.CuttingBoardAssemblyRecipe;
import net.satisfy.farm_and_charm.core.recipe.CuttingBoardRecipe;
import net.satisfy.farm_and_charm.core.registry.RecipeTypeRegistry;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Cutting Board is player-interactive. A locked cut / assembly does not process. */
@Pseudo
@Mixin(value = CuttingBoardBlock.class, remap = false)
public abstract class FarmAndCharmCuttingBoardBlockMixin {
    @Inject(method = "chop", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateChop(
            ItemStack tool,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            CuttingBoardBlockEntity board,
            CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level == null || level.isClientSide() || board == null || player == null) {
            return;
        }
        List<ItemStack> items = board.getItems();
        if (items == null || items.isEmpty()) {
            return;
        }
        RecipeHolder<CuttingBoardRecipe> cut = level.getRecipeManager()
                .getRecipeFor(
                        RecipeTypeRegistry.CUTTING_BOARD_RECIPE_TYPE.get(),
                        new SingleRecipeInput(items.getFirst()),
                        level)
                .orElse(null);
        if (LetsDoStageGate.holderBlockedForPlayer(cut, player, level)) {
            cir.setReturnValue(ItemInteractionResult.FAIL);
            return;
        }
        RecipeHolder<CuttingBoardAssemblyRecipe> assembly =
                CuttingBoardBlockAccessor.anotherStages$findAssembly(level, items).orElse(null);
        if (LetsDoStageGate.holderBlockedForPlayer(assembly, player, level)) {
            cir.setReturnValue(ItemInteractionResult.FAIL);
        }
    }
}

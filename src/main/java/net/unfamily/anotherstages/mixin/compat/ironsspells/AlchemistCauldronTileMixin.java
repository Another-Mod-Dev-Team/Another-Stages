package net.unfamily.anotherstages.mixin.compat.ironsspells;

import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronRecipeRegistry;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.ironsspells.IronMachineGate;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alchemist Cauldron: refuse brewing interactions when the resolved recipe output is a
 * locked spell container (block_encoding axis). Subject = interacting player;
 * server-side authoritative (fail-closed).
 */
@Pseudo
@Mixin(value = AlchemistCauldronTile.class, remap = false)
public abstract class AlchemistCauldronTileMixin {

    @Inject(
            method = "handleUse",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void anotherStages$gateUse(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level == null || level.isClientSide() || player == null) {
            return;
        }
        AlchemistCauldronTile tile = (AlchemistCauldronTile) (Object) this;
        ItemStack output = previewOutput(tile, level, player.getItemInHand(hand));
        if (!output.isEmpty() && IronMachineGate.brewBlocked(player, level, output)) {
            cir.setReturnValue(ItemInteractionResult.FAIL);
        }
    }

    /** Resolve the recipe output for the current inputs + held item without executing it. */
    @Nullable
    private static ItemStack previewOutput(AlchemistCauldronTile tile, Level level, ItemStack held) {
        try {
            ItemStack input = tile.getItem(0);
            AlchemistCauldronRecipe recipe =
                    AlchemistCauldronRecipeRegistry.getRecipeForInputs(input, held);
            if (recipe == null) {
                return ItemStack.EMPTY;
            }
            return recipe.createOutput(input, held, false, false);
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }
}

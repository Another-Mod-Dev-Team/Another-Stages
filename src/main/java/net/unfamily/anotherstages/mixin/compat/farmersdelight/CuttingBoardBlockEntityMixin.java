package net.unfamily.anotherstages.mixin.compat.farmersdelight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.farmersdelight.FarmersDelightStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import java.util.Optional;

/**
 * Cutting Board: player-interactive. A locked cutting recipe does not process.
 * Dispenser cuts pass a null player and use MachineOwners / world stages.
 */
@Pseudo
@Mixin(value = CuttingBoardBlockEntity.class, remap = false)
public abstract class CuttingBoardBlockEntityMixin {
    @WrapMethod(
            method =
                    "getMatchingRecipe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Ljava/util/Optional;",
            remap = false)
    private Optional<RecipeHolder<CuttingBoardRecipe>> anotherStages$gateMatching(
            ItemStack tool, Player player, Operation<Optional<RecipeHolder<CuttingBoardRecipe>>> original) {
        Optional<RecipeHolder<CuttingBoardRecipe>> recipe = original.call(tool, player);
        if (recipe.isPresent()
                && FarmersDelightStageGate.cuttingBlocked(
                        recipe.get(), (BlockEntity) (Object) this, player)) {
            return Optional.empty();
        }
        return recipe;
    }
}

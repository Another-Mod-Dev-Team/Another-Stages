package net.unfamily.anotherstages.mixin.compat.integratedterminals;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.cyclops.cyclopscore.helper.ICraftingHelpers;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentItemStackCraftingCommon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Integrated Terminals crafting grid: {@code updateCraftingResult} looks up the recipe with
 * {@link ICraftingHelpers#findRecipeCached} and assembles the output itself (not a {@code CraftingMenu}).
 * Returning empty leaves the result slot empty, so preview, click, and shift-click cannot take a
 * stage-locked craft. Subject is the interacting player.
 */
@Pseudo
@Mixin(value = TerminalStorageTabIngredientComponentItemStackCraftingCommon.class, remap = false)
public abstract class TerminalStorageTabIngredientComponentItemStackCraftingCommonMixin {
    @WrapOperation(
            method = "updateCraftingResult",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lorg/cyclops/cyclopscore/helper/ICraftingHelpers;findRecipeCached(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Z)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateFindRecipeCached(
            ICraftingHelpers helpers,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            boolean checkLimitedCrafting,
            Operation<Optional<RecipeHolder<?>>> original,
            @Local(argsOnly = true) Player player) {
        Optional<RecipeHolder<?>> found = original.call(helpers, type, input, level, checkLimitedCrafting);
        if (!AsConfig.mixinIntegratedDynamics() || found.isEmpty() || player == null) {
            return found;
        }
        if (RecipeStageGate.isBlockedForPlayer(found.get().id(), player, level)) {
            return Optional.empty();
        }
        return found;
    }
}

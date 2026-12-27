package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.satisfy.farm_and_charm.core.block.SiloBlock;
import net.satisfy.farm_and_charm.core.recipe.SiloRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/**
 * Silo drying lookup has no block entity. Locked {@code farm_and_charm:drying}
 * recipes do not convert. World stages apply; player-stage rules fail-closed.
 */
@Pseudo
@Mixin(value = SiloBlock.class, remap = false)
public abstract class SiloBlockMixin {
    @WrapMethod(method = "getDryItemRecipe", remap = false)
    private static Optional<RecipeHolder<SiloRecipe>> anotherStages$gateDry(
            Level level, ItemStack stack, Operation<Optional<RecipeHolder<SiloRecipe>>> original) {
        Optional<RecipeHolder<SiloRecipe>> recipe = original.call(level, stack);
        if (recipe.isPresent()
                && LetsDoStageGate.enabled()
                && level != null
                && !level.isClientSide()
                && RecipeStageGate.isBlockedForMachine(recipe.get().id(), null, level)) {
            return Optional.empty();
        }
        return recipe;
    }
}

package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.recipe.ThaumaturgeCraftingManager;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Hide a stage-locked arcane / crucible match so craft / smelt does not start. */
@Pseudo
@Mixin(value = ThaumaturgeCraftingManager.class, remap = false)
public abstract class ThaumaturgeCraftingManagerMixin {
    @WrapMethod(method = "findMatchingArcaneRecipe", remap = false)
    private static ArcaneCraftingRecipe anotherStages$gateArcane(
            Level level, ArcaneCraftingInput input, Player player, Operation<ArcaneCraftingRecipe> original) {
        ArcaneCraftingRecipe recipe = original.call(level, input, player);
        if (recipe != null && ThaumaturgeStageGate.blockedRecipe(recipe, null, level, player)) {
            return null;
        }
        return recipe;
    }

    @WrapMethod(method = "findMatchingCrucibleRecipe", remap = false)
    private static CrucibleRecipe anotherStages$gateCrucible(
            ServerLevel level,
            Player player,
            AspectList aspects,
            ItemStack catalyst,
            Operation<CrucibleRecipe> original) {
        CrucibleRecipe recipe = original.call(level, player, aspects, catalyst);
        if (recipe != null && ThaumaturgeStageGate.blockedRecipe(recipe, null, level, player)) {
            return null;
        }
        return recipe;
    }
}

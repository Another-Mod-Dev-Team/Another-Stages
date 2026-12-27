package net.unfamily.anotherstages.mixin.compat.createcentralkitchen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.create.CreateRecipeIds;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import plus.dragons.createcentralkitchen.integration.farmersdelight.recipe.CuttingBoardRecipeConverters;

import java.util.UUID;

/**
 * Central Kitchen deployer conversion: drop a stage-locked cutting-board recipe.
 * Converted holders use {@code …_using_deployer}; the parent cutting id is also checked
 * so {@code recipe_types} / I/O matchers resolve the real datapack holder.
 */
@Pseudo
@Mixin(value = CuttingBoardRecipeConverters.class, remap = false)
public abstract class CuttingBoardRecipeConvertersMixin {
    @WrapMethod(method = "onDeployerRecipeSearch", remap = false)
    private static void anotherStages$gateDeployer(DeployerRecipeSearchEvent event, Operation<Void> original) {
        original.call(event);
        if (!AsConfig.mixinCreateCentralKitchen() || event == null) {
            return;
        }
        RecipeHolder<?> holder = event.getRecipe();
        DeployerBlockEntity deployer = event.getBlockEntity();
        if (holder == null || deployer == null) {
            return;
        }
        ResourceLocation id = holder.id();
        ResourceLocation parent = CreateRecipeIds.parentOfUsingDeployer(id);
        if (parent == null) {
            return;
        }
        Level level = ((BlockEntity) deployer).getLevel();
        UUID owner = MachineOwners.get(deployer);
        if (RecipeStageGate.isBlockedForOwner(id, owner, level)
                || RecipeStageGate.isBlockedForOwner(parent, owner, level)) {
            event.setCanceled(true);
        }
    }
}

package net.unfamily.anotherstages.mixin.compat.createcentralkitchen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.create.CreateRecipeIds;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Central Kitchen saw conversion: strip stage-locked cutting-board recipes
 * after they are appended to the saw recipe list. Converted holders use
 * {@code …_using_saw}; the parent cutting id is also checked.
 */
@Pseudo
@Mixin(value = SawBlockEntity.class, remap = false)
public abstract class SawCuttingBoardMixin {
    @WrapMethod(method = "getRecipes", remap = false)
    private List<RecipeHolder<? extends Recipe<?>>> anotherStages$gateCutting(
            Operation<List<RecipeHolder<? extends Recipe<?>>>> original) {
        List<RecipeHolder<? extends Recipe<?>>> result = original.call();
        if (!AsConfig.mixinCreateCentralKitchen() || result == null || result.isEmpty()) {
            return result;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        UUID owner = MachineOwners.get(self);
        List<RecipeHolder<? extends Recipe<?>>> allowed = new ArrayList<>(result.size());
        for (RecipeHolder<? extends Recipe<?>> holder : result) {
            ResourceLocation id = holder.id();
            ResourceLocation parent = CreateRecipeIds.parentOfUsingSaw(id);
            if (parent == null) {
                allowed.add(holder);
                continue;
            }
            if (!RecipeStageGate.isBlockedForOwner(id, owner, level)
                    && !RecipeStageGate.isBlockedForOwner(parent, owner, level)) {
                allowed.add(holder);
            }
        }
        return allowed;
    }
}

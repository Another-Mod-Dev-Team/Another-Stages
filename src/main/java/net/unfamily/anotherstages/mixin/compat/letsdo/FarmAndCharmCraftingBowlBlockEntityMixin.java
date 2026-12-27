package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.farm_and_charm.core.block.entity.CraftingBowlBlockEntity;
import net.satisfy.farm_and_charm.core.recipe.CraftingBowlRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Crafting Bowl: locked recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = CraftingBowlBlockEntity.class, remap = false)
public abstract class FarmAndCharmCraftingBowlBlockEntityMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private Optional<CraftingBowlRecipe> anotherStages$gate(Level level, Operation<Optional<CraftingBowlRecipe>> original) {
        Optional<CraftingBowlRecipe> recipe = original.call(level);
        if (recipe.isPresent() && LetsDoStageGate.bareBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

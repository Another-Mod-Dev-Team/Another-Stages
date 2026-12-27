package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.brewery.core.block.entity.BrewstationBlockEntity;
import net.satisfy.brewery.core.recipe.BrewingRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Brewstation: locked brewing recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = BrewstationBlockEntity.class, remap = false)
public abstract class BrewstationBlockEntityMixin {
    @WrapMethod(method = "findActiveRecipe", remap = false)
    private RecipeHolder<BrewingRecipe> anotherStages$gate(
            Level level, Operation<RecipeHolder<BrewingRecipe>> original) {
        RecipeHolder<BrewingRecipe> holder = original.call(level);
        if (LetsDoStageGate.holderBlocked(holder, (BlockEntity) (Object) this)) {
            return null;
        }
        return holder;
    }
}

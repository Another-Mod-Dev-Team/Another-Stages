package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.vinery.core.block.entity.FermentationBarrelBlockEntity;
import net.satisfy.vinery.core.recipe.FermentationBarrelRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Fermentation Barrel: locked wine recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = FermentationBarrelBlockEntity.class, remap = false)
public abstract class FermentationBarrelBlockEntityMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private RecipeHolder<FermentationBarrelRecipe> anotherStages$gate(
            Level level, Operation<RecipeHolder<FermentationBarrelRecipe>> original) {
        RecipeHolder<FermentationBarrelRecipe> holder = original.call(level);
        if (LetsDoStageGate.holderBlocked(holder, (BlockEntity) (Object) this)) {
            return null;
        }
        return holder;
    }
}

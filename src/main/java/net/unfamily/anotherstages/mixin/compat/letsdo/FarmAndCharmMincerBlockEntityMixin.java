package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.farm_and_charm.core.block.entity.MincerBlockEntity;
import net.satisfy.farm_and_charm.core.recipe.MincerRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Mincer: a locked recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = MincerBlockEntity.class, remap = false)
public abstract class FarmAndCharmMincerBlockEntityMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private MincerRecipe anotherStages$gate(Level level, Operation<MincerRecipe> original) {
        MincerRecipe recipe = original.call(level);
        if (recipe != null && LetsDoStageGate.bareBlocked(recipe, (BlockEntity) (Object) this)) {
            return null;
        }
        return recipe;
    }
}

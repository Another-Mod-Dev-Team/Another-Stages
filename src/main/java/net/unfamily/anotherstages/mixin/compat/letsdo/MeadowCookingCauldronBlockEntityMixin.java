package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.meadow.core.block.entity.CookingCauldronBlockEntity;
import net.satisfy.meadow.core.recipes.CookingCauldronRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Cooking Cauldron: a locked recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = CookingCauldronBlockEntity.class, remap = false)
public abstract class MeadowCookingCauldronBlockEntityMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private CookingCauldronRecipe anotherStages$gate(Level level, Operation<CookingCauldronRecipe> original) {
        CookingCauldronRecipe recipe = original.call(level);
        if (recipe != null && LetsDoStageGate.bareBlocked(recipe, (BlockEntity) (Object) this)) {
            return null;
        }
        return recipe;
    }
}

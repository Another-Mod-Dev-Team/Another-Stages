package net.unfamily.anotherstages.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import hellfirepvp.astralsorcery.common.recipe.infusion.InfusionRecipe;
import hellfirepvp.astralsorcery.common.tile.TileInfuser;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Starlight Infuser: a locked infusion recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = TileInfuser.class, remap = false)
public abstract class TileInfuserMixin {
    @WrapMethod(method = "findMatchingRecipe", remap = false)
    private Optional<RecipeHolder<InfusionRecipe>> anotherStages$gateMatch(
            Level level, Operation<Optional<RecipeHolder<InfusionRecipe>>> original) {
        Optional<RecipeHolder<InfusionRecipe>> found = original.call(level);
        if (found.isPresent()
                && AstralSorceryStageGate.blockedHolder(
                        found.get(), (BlockEntity) (Object) this, level, null)) {
            return Optional.empty();
        }
        return found;
    }
}

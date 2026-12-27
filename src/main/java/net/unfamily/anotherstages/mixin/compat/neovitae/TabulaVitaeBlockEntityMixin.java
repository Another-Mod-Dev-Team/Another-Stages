package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.common.blockentity.TabulaVitaeBlockEntity;
import com.breakinblocks.neovitae.common.recipe.flask.FlaskRecipe;
import com.breakinblocks.neovitae.common.recipe.tabulavitae.TabulaVitaeRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Tabula Vitae: locked table / flask recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = TabulaVitaeBlockEntity.class, remap = false)
public abstract class TabulaVitaeBlockEntityMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private Optional<TabulaVitaeRecipe> anotherStages$gateRecipe(Operation<Optional<TabulaVitaeRecipe>> original) {
        Optional<TabulaVitaeRecipe> recipe = original.call();
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe.isPresent() && NeoVitaeStageGate.blockedRecipe(recipe.get(), be, be.getLevel(), null)) {
            return Optional.empty();
        }
        return recipe;
    }

    @WrapMethod(method = "getFlaskRecipe", remap = false)
    private Optional<FlaskRecipe> anotherStages$gateFlask(Operation<Optional<FlaskRecipe>> original) {
        Optional<FlaskRecipe> recipe = original.call();
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe.isPresent() && NeoVitaeStageGate.blockedRecipe(recipe.get(), be, be.getLevel(), null)) {
            return Optional.empty();
        }
        return recipe;
    }
}

package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.common.blockentity.AthanorBlockEntity;
import com.breakinblocks.neovitae.common.recipe.athanor.AthanorRecipe;
import com.breakinblocks.neovitae.util.AthanorOutputHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;

/** Athanor: locked athanor / vanilla cooking recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = AthanorBlockEntity.class, remap = false)
public abstract class AthanorBlockEntityMixin {
    @WrapMethod(method = "canCraft", remap = false)
    private boolean anotherStages$gateAthanor(
            Optional<RecipeHolder<AthanorRecipe>> recipe,
            AthanorOutputHandler outputs,
            Operation<Boolean> original) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe.isPresent() && NeoVitaeStageGate.blockedHolder(recipe.get(), be, be.getLevel(), null)) {
            return false;
        }
        return original.call(recipe, outputs);
    }

    @WrapMethod(method = "canCraftFurnace", remap = false)
    private boolean anotherStages$gateCooking(
            Optional<? extends RecipeHolder<? extends AbstractCookingRecipe>> recipe,
            AthanorOutputHandler outputs,
            Operation<Boolean> original) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe.isPresent() && NeoVitaeStageGate.blockedHolder(recipe.get(), be, be.getLevel(), null)) {
            return false;
        }
        return original.call(recipe, outputs);
    }
}

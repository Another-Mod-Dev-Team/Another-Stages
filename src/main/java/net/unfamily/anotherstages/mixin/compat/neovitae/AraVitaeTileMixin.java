package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.api.recipe.AraVitaeRecipe;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Ara Vitae: hide a locked recipe so blood crafting does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = AraVitaeTile.class, remap = false)
public abstract class AraVitaeTileMixin {
    @WrapMethod(method = "getCurrentRecipe", remap = false)
    private AraVitaeRecipe anotherStages$gateCurrent(Operation<AraVitaeRecipe> original) {
        AraVitaeRecipe recipe = original.call();
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe != null && NeoVitaeStageGate.blockedRecipe(recipe, be, be.getLevel(), null)) {
            return null;
        }
        return recipe;
    }
}

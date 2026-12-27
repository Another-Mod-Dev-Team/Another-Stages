package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.api.recipe.AraVitaeRecipe;
import com.breakinblocks.neovitae.common.blockentity.VitaeLinkBlockEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Vitae Link crafts Ara Vitae recipes on its own lookup. A locked recipe does not start.
 * Insert stays allowed. No owner still applies world-stage locks.
 */
@Pseudo
@Mixin(value = VitaeLinkBlockEntity.class, remap = false)
public abstract class VitaeLinkBlockEntityMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private AraVitaeRecipe anotherStages$gateRecipe(Operation<AraVitaeRecipe> original) {
        AraVitaeRecipe recipe = original.call();
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe != null && NeoVitaeStageGate.blockedRecipe(recipe, be, be.getLevel(), null)) {
            return null;
        }
        return recipe;
    }
}

package net.unfamily.anotherstages.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hellfirepvp.astralsorcery.common.recipe.attunement.AttunementRecipe;
import hellfirepvp.astralsorcery.common.tile.TileAttunementAltar;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Attunement Altar recipes are Java {@code AttunementRecipe} entries with {@code getIdentifier()},
 * not always datapack recipe ids. A locked identifier does not start.
 */
@Pseudo
@Mixin(value = TileAttunementAltar.class, remap = false)
public abstract class TileAttunementAltarMixin {
    @WrapOperation(
            method = "searchActiveRecipe",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lhellfirepvp/astralsorcery/common/recipe/attunement/AttunementRecipe;canStartCrafting(Lhellfirepvp/astralsorcery/common/tile/TileAttunementAltar;)Z"),
            remap = false)
    private boolean anotherStages$gateStart(
            AttunementRecipe<?> recipe,
            TileAttunementAltar altar,
            Operation<Boolean> original) {
        if (recipe != null
                && AstralSorceryStageGate.blockedId(
                        recipe.getIdentifier(), (BlockEntity) (Object) this, altar.getLevel())) {
            return false;
        }
        return original.call(recipe, altar);
    }
}

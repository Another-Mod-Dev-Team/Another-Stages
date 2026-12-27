package net.unfamily.anotherstages.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import hellfirepvp.astralsorcery.common.recipe.altar.AltarRecipe;
import hellfirepvp.astralsorcery.common.tile.TileAltar;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Optional;
import java.util.UUID;

/** Starlight Crafting Altar: a locked recipe does not start. Insert stays allowed. */
@Pseudo
@Mixin(value = TileAltar.class, remap = false)
public abstract class TileAltarMixin {
    @WrapMethod(method = "findMatchingRecipe", remap = false)
    private Optional<RecipeHolder<AltarRecipe>> anotherStages$gateMatch(
            Level level, UUID crafter, Operation<Optional<RecipeHolder<AltarRecipe>>> original) {
        Optional<RecipeHolder<AltarRecipe>> found = original.call(level, crafter);
        if (found.isPresent()
                && AstralSorceryStageGate.blockedHolder(
                        found.get(), (BlockEntity) (Object) this, level, crafter)) {
            return Optional.empty();
        }
        return found;
    }
}

package net.unfamily.anotherstages.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hellfirepvp.astralsorcery.common.recipe.lightwell.LightwellRecipe;
import hellfirepvp.astralsorcery.common.tile.TileLightwell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Lightwell: a locked catalyst recipe does not start production. Insert stays allowed. */
@Pseudo
@Mixin(value = TileLightwell.class, remap = false)
public abstract class TileLightwellMixin {
    @WrapOperation(
            method = "doCraftingCycle",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lhellfirepvp/astralsorcery/common/tile/TileLightwell$Data;findMatchingRecipe(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<LightwellRecipe>> anotherStages$gateMatch(
            TileLightwell.Data data,
            ItemStack stack,
            Operation<Optional<RecipeHolder<LightwellRecipe>>> original,
            ServerLevel level) {
        Optional<RecipeHolder<LightwellRecipe>> found = original.call(data, stack);
        if (found.isPresent()
                && AstralSorceryStageGate.blockedHolder(
                        found.get(), (BlockEntity) (Object) this, level, null)) {
            return Optional.empty();
        }
        return found;
    }
}

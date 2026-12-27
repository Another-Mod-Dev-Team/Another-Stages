package net.unfamily.anotherstages.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hellfirepvp.astralsorcery.common.lumen.Lumen;
import hellfirepvp.astralsorcery.common.recipe.lumen.LumenCrystallizationRecipe;
import hellfirepvp.astralsorcery.common.tile.TileLumenCrystallizer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Lumen Crystallizer: locked crystallization recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = TileLumenCrystallizer.class, remap = false)
public abstract class TileLumenCrystallizerMixin {
    @WrapOperation(
            method = "doCraftingCycle",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lhellfirepvp/astralsorcery/common/tile/TileLumenCrystallizer$Data;findMatchingRecipe(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<LumenCrystallizationRecipe>> anotherStages$gateItem(
            TileLumenCrystallizer.Data data,
            ItemStack stack,
            Operation<Optional<RecipeHolder<LumenCrystallizationRecipe>>> original,
            ServerLevel level) {
        return gate(original.call(data, stack), level);
    }

    @WrapOperation(
            method = "doCraftingCycle",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lhellfirepvp/astralsorcery/common/tile/TileLumenCrystallizer$Data;findMatchingRecipe(Lhellfirepvp/astralsorcery/common/lumen/Lumen;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<LumenCrystallizationRecipe>> anotherStages$gateLumen(
            TileLumenCrystallizer.Data data,
            Lumen lumen,
            Operation<Optional<RecipeHolder<LumenCrystallizationRecipe>>> original,
            ServerLevel level) {
        return gate(original.call(data, lumen), level);
    }

    private Optional<RecipeHolder<LumenCrystallizationRecipe>> gate(
            Optional<RecipeHolder<LumenCrystallizationRecipe>> found, ServerLevel level) {
        if (found.isPresent()
                && AstralSorceryStageGate.blockedHolder(
                        found.get(), (BlockEntity) (Object) this, level, null)) {
            return Optional.empty();
        }
        return found;
    }
}

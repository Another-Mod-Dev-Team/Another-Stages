package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;

/**
 * Paradox mixer scans {@code getAllRecipesFor}; reforger uses {@code getRecipeFor}.
 * Filter only while those machines are ticking.
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @ModifyReturnValue(method = "getAllRecipesFor", at = @At("RETURN"))
    private List<RecipeHolder<?>> anotherStages$filterAll(List<RecipeHolder<?>> found, RecipeType<?> type) {
        if (!JustDynaThingsStageGate.lookupActive()) {
            return found;
        }
        return JustDynaThingsStageGate.filterHolders(found);
    }

    @ModifyReturnValue(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("RETURN"))
    private Optional<RecipeHolder<?>> anotherStages$gateOne(Optional<RecipeHolder<?>> found) {
        if (!JustDynaThingsStageGate.lookupActive()) {
            return found;
        }
        return JustDynaThingsStageGate.gateHolder(found);
    }
}

package net.unfamily.anotherstages.mixin.compat.arstechnica;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;

/**
 * Carve, Pack, and Telefeast look up stonecutting / crafting / filling through
 * {@code RecipeManager}. Hide locked holders only while an Ars Technica glyph or
 * spell entity is resolving.
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @ModifyReturnValue(method = "getAllRecipesFor", at = @At("RETURN"))
    private List<RecipeHolder<?>> anotherStages$filterAll(List<RecipeHolder<?>> found, RecipeType<?> type) {
        if (!ArsTechnicaStageGate.lookupActive()) {
            return found;
        }
        return ArsTechnicaStageGate.filterHolders(found);
    }

    @ModifyReturnValue(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("RETURN"))
    private Optional<RecipeHolder<?>> anotherStages$gateOne(Optional<RecipeHolder<?>> found) {
        if (!ArsTechnicaStageGate.lookupActive()) {
            return found;
        }
        return ArsTechnicaStageGate.gateHolder(found);
    }
}

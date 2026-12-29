package net.unfamily.anotherstages.mixin.compat.arstechnica;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.arstechnica.ArsTechnicaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Polish glyph uses Create sandpaper matching, not the hand-item mixin.
 * Strip locked holders only while the polish entity is processing.
 */
@Pseudo
@Mixin(value = SandPaperPolishingRecipe.class, remap = false)
public abstract class SandPaperPolishingRecipeMixin {
    @ModifyReturnValue(method = "getMatchingRecipes", at = @At("RETURN"), remap = false)
    private static List<RecipeHolder<?>> anotherStages$gate(List<RecipeHolder<?>> found) {
        if (!ArsTechnicaStageGate.lookupActive()) {
            return found;
        }
        return ArsTechnicaStageGate.filterHolders(found);
    }
}

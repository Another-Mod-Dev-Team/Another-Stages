package net.unfamily.anotherstages.mixin.compat.createbigcannons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastingRecipe;

import java.util.Map;

/**
 * Exposes the cast's protected per-layer recipe map so the finish guard can re-check
 * the resolved recipes (controller only) against the stage locks.
 */
@Pseudo
@Mixin(
        value = rbasamoyai.createbigcannons.crafting.casting.AbstractCannonCastBlockEntity.class,
        remap = false)
public interface CannonCastRecipesAccessor {
    /** @return the cast's per-shape resolved {@code cannon_casting} recipes (live map). */
    @org.spongepowered.asm.mixin.gen.Accessor(value = "recipes", remap = false)
    Map<CannonCastShape, CannonCastingRecipe> anotherStages$getRecipes();
}

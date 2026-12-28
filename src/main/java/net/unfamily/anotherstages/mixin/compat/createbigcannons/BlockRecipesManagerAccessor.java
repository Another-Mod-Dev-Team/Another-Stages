package net.unfamily.anotherstages.mixin.compat.createbigcannons;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rbasamoyai.createbigcannons.crafting.BlockRecipesManager;

import java.util.Map;

/**
 * Exposes CBC's private id → block-recipe map so the stage gate can reverse a
 * {@code BlockRecipe} instance back to its datapack id. The map is populated by CBC's
 * reload listener from {@code data/*&#47;createbigcannons/block_recipes/*.json}.
 */
@Pseudo
@Mixin(value = BlockRecipesManager.class, remap = false)
public interface BlockRecipesManagerAccessor {
    /** @return CBC's private {@code BLOCK_RECIPES_BY_NAME} map (live reference). */
    @org.spongepowered.asm.mixin.gen.Accessor(value = "BLOCK_RECIPES_BY_NAME", remap = false)
    static Map<ResourceLocation, Object> anotherStages$getByName() {
        throw new AssertionError("mixin target");
    }
}

package net.unfamily.anotherstages.compat.fluxnetworks;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Flux Networks JEI lists a dummy {@code CreatingFluxRecipe} record for the
 * in-world dust conversion. There is no datapack holder; the lock id is the
 * synthetic {@code fluxnetworks:flux_dust}.
 */
public final class FluxNetworksRecipeIds {
    private FluxNetworksRecipeIds() {}

    public static boolean isFluxJeiRecipe(@Nullable Object recipe) {
        return recipe != null
                && recipe.getClass().getName().startsWith("sonar.fluxnetworks.client.jei.");
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        if (!isFluxJeiRecipe(recipe)) {
            return null;
        }
        if (recipe.getClass().getName().contains("CreatingFluxRecipe")
                && !recipe.getClass().getName().contains("Category")) {
            return FluxStageGate.FLUX_DUST_ID;
        }
        return null;
    }
}

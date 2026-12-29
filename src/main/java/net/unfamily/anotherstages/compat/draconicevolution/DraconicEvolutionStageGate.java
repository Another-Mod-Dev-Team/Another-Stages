package net.unfamily.anotherstages.compat.draconicevolution;

import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate for Draconic Evolution Fusion Crafting.
 * The core resolves the fusion recipe in {@code startCraft()} and commits it as the
 * active recipe before the state machine reaches START; gating there prevents the
 * craft from starting. No owner still applies world-stage locks.
 */
public final class DraconicEvolutionStageGate {
    private DraconicEvolutionStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinDraconicEvolution();
    }

    public static boolean recipeBlocked(
            @Nullable IFusionRecipe recipe, @Nullable ResourceLocation recipeId, @Nullable BlockEntity core) {
        if (!enabled() || recipe == null || recipeId == null || core == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(recipeId, core, core.getLevel());
    }
}

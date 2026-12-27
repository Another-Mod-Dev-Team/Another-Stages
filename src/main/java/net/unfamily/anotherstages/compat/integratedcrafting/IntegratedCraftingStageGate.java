package net.unfamily.anotherstages.compat.integratedcrafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeDefinition;
import org.cyclops.integratedcrafting.api.crafting.CraftingJob;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Stage gate for Integrated Crafting {@code CraftingJobHandler.insertCrafting}.
 * Returning {@code false} from insert (simulate or real) leaves the job pending so it retries
 * after unlock. Subject is the job initiator UUID, else {@link MachineOwners} on the interface
 * cable, else no owner (world stages still apply).
 */
public final class IntegratedCraftingStageGate {
    private IntegratedCraftingStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinIntegratedDynamics();
    }

    public static boolean isBlockedJob(
            @Nullable IRecipeDefinition recipe,
            @Nullable CraftingJob job,
            @Nullable PartPos partPos) {
        if (!enabled() || recipe == null || recipe.getRecipeId() == null) {
            return false;
        }
        Level level = levelOf(partPos);
        UUID owner = initiatorOf(job);
        if (owner == null && level != null && partPos != null && partPos.getPos() != null) {
            BlockPos pos = partPos.getPos().getBlockPos();
            owner = MachineOwners.get(level.getBlockEntity(pos));
        }
        return RecipeStageGate.isBlockedForOwner(recipe.getRecipeId(), owner, level);
    }

    @Nullable
    private static UUID initiatorOf(@Nullable CraftingJob job) {
        if (job == null) {
            return null;
        }
        String raw = job.getInitiatorUuid();
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Nullable
    private static Level levelOf(@Nullable PartPos partPos) {
        if (partPos == null || partPos.getPos() == null) {
            return null;
        }
        Level level = partPos.getPos().getLevel(false);
        if (level == null) {
            level = partPos.getPos().getLevel(true);
        }
        return level;
    }
}

package net.unfamily.anotherstages.compat.stellaris;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Stage gate for Stellaris 1.21.1 process machines.
 * Recipe lookup uses {@code CachedCheck.getRecipeFor}; a locked holder is treated
 * as unmatched so the machine never starts. No owner still applies world-stage locks.
 */
public final class StellarisStageGate {
    private StellarisStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinStellaris();
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, be.getLevel());
    }

    public static Optional<RecipeHolder<?>> gateHolder(
            Optional<RecipeHolder<?>> found, @Nullable BlockEntity be) {
        if (found.isPresent() && holderBlocked(found.get(), be)) {
            return Optional.empty();
        }
        return found;
    }
}

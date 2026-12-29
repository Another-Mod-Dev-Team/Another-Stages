package net.unfamily.anotherstages.compat.actuallyadditions;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Stage gate for Actually Additions 1.21.1 process machines.
 * Static lookups are gated only while a machine tick binds the block entity.
 * No owner still applies world-stage locks.
 */
public final class ActuallyAdditionsStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();

    private ActuallyAdditionsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinActuallyAdditions();
    }

    public static void push(@Nullable BlockEntity be) {
        MACHINE.set(be);
    }

    public static void pop() {
        MACHINE.remove();
    }

    @Nullable
    public static BlockEntity current() {
        return MACHINE.get();
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder) {
        BlockEntity be = MACHINE.get();
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, be.getLevel());
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder, @Nullable BlockEntity be) {
        if (!enabled() || holder == null || be == null) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, be.getLevel());
    }

    public static Optional<RecipeHolder<?>> gateHolder(Optional<RecipeHolder<?>> found) {
        if (found.isPresent() && holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }

    @Nullable
    public static <T extends RecipeHolder<?>> T gateHolder(@Nullable T holder) {
        return holderBlocked(holder) ? null : holder;
    }
}

package net.unfamily.anotherstages.compat.justdynathings;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * Stage gate for Just Dyna Things process machines and paradox infusion.
 * No owner still applies world-stage locks.
 */
public final class JustDynaThingsStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();
    private static final ThreadLocal<UUID> SUBJECT = new ThreadLocal<>();
    private static final ThreadLocal<Level> LEVEL = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> LOOKUP = new ThreadLocal<>();

    private JustDynaThingsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinJustDynaThings();
    }

    public static void pushMachine(@Nullable BlockEntity be) {
        MACHINE.set(be);
        LEVEL.set(be != null ? be.getLevel() : null);
        SUBJECT.remove();
        LOOKUP.set(Boolean.TRUE);
    }

    public static void pushItem(@Nullable ItemEntity item) {
        MACHINE.remove();
        LEVEL.set(item != null ? item.level() : null);
        SUBJECT.set(throwerOf(item));
        LOOKUP.set(Boolean.TRUE);
    }

    public static void pop() {
        MACHINE.remove();
        SUBJECT.remove();
        LEVEL.remove();
        LOOKUP.remove();
    }

    public static boolean lookupActive() {
        return enabled() && Boolean.TRUE.equals(LOOKUP.get());
    }

    @Nullable
    public static UUID throwerOf(@Nullable ItemEntity item) {
        if (item == null) {
            return null;
        }
        Entity owner = item.getOwner();
        return owner instanceof Player player ? player.getUUID() : null;
    }

    public static Optional<RecipeHolder<?>> gateHolder(Optional<RecipeHolder<?>> found) {
        if (found != null && found.isPresent() && holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder) {
        Level level = LEVEL.get();
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        UUID subject = SUBJECT.get();
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(holder.id(), subject, level);
        }
        BlockEntity be = MACHINE.get();
        if (be != null) {
            return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        Identifier id = idOf(recipe, level);
        if (id == null) {
            return false;
        }
        UUID subject = SUBJECT.get();
        if (subject != null) {
            return RecipeStageGate.isBlockedForOwner(id, subject, level);
        }
        BlockEntity be = MACHINE.get();
        if (be != null) {
            return RecipeStageGate.isBlockedForMachine(id, be, level);
        }
        return RecipeStageGate.isBlockedForOwner(id, null, level);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Identifier idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || !(level instanceof ServerLevel server)) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(
                recipe,
                type,
                server.recipeAccess().recipeMap().byType((RecipeType) type),
                holder -> holder.id().identifier());
    }
}

package net.unfamily.anotherstages.compat.justdynathings;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stage gate for Just Dyna Things paradox mixer and reforger.
 * No owner still applies world-stage locks.
 */
public final class JustDynaThingsStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();
    private static final ThreadLocal<Level> LEVEL = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> LOOKUP = new ThreadLocal<>();

    private JustDynaThingsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinJustDynaThings();
    }

    public static void pushMachine(@Nullable BlockEntity be) {
        MACHINE.set(be);
        LEVEL.set(be != null ? be.getLevel() : null);
        LOOKUP.set(Boolean.TRUE);
    }

    public static void pop() {
        MACHINE.remove();
        LEVEL.remove();
        LOOKUP.remove();
    }

    public static boolean lookupActive() {
        return enabled() && Boolean.TRUE.equals(LOOKUP.get());
    }

    public static Optional<RecipeHolder<?>> gateHolder(Optional<RecipeHolder<?>> found) {
        if (found != null && found.isPresent() && holderBlocked(found.get())) {
            return Optional.empty();
        }
        return found;
    }

    public static List<RecipeHolder<?>> filterHolders(List<RecipeHolder<?>> holders) {
        if (!lookupActive() || holders == null || holders.isEmpty()) {
            return holders;
        }
        List<RecipeHolder<?>> kept = new ArrayList<>(holders.size());
        boolean removed = false;
        for (RecipeHolder<?> holder : holders) {
            if (holderBlocked(holder)) {
                removed = true;
            } else {
                kept.add(holder);
            }
        }
        return removed ? kept : holders;
    }

    public static boolean holderBlocked(@Nullable RecipeHolder<?> holder) {
        Level level = LEVEL.get();
        BlockEntity be = MACHINE.get();
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        if (be != null) {
            return RecipeStageGate.isBlockedForMachine(holder.id(), be, level);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide()) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(
                recipe, type, level.getRecipeManager().getAllRecipesFor(type), RecipeHolder::id);
    }
}

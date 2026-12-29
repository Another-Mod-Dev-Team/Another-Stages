package net.unfamily.anotherstages.compat.arstechnica;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.create.CreateRecipeIds;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Stage gate for Ars Technica glyphs that execute Create processing recipes in-world.
 * The casting player is the subject when the caster is a player.
 * Create machine mixins do not see these lookups.
 * Spell entities process on later ticks; the caster UUID is stored on spawn.
 */
public final class ArsTechnicaStageGate {
    private static final ThreadLocal<UUID> CASTER = new ThreadLocal<>();
    private static final ThreadLocal<Level> LEVEL = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> LOOKUP = new ThreadLocal<>();
    private static final Map<Entity, UUID> ENTITY_CASTER = new WeakHashMap<>();

    private ArsTechnicaStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsTechnica();
    }

    public static void push(@Nullable LivingEntity caster, @Nullable Level level) {
        LEVEL.set(level);
        CASTER.set(caster instanceof Player player ? player.getUUID() : null);
        LOOKUP.set(Boolean.TRUE);
    }

    public static void pushEntity(@Nullable Entity entity) {
        LEVEL.set(entity != null ? entity.level() : null);
        CASTER.set(entity != null ? ENTITY_CASTER.get(entity) : null);
        LOOKUP.set(Boolean.TRUE);
    }

    public static void bindSpawned(@Nullable Entity entity) {
        if (entity == null || !Boolean.TRUE.equals(LOOKUP.get())) {
            return;
        }
        UUID caster = CASTER.get();
        if (caster != null) {
            ENTITY_CASTER.put(entity, caster);
        }
    }

    public static void pop() {
        CASTER.remove();
        LEVEL.remove();
        LOOKUP.remove();
    }

    public static boolean lookupActive() {
        return enabled() && Boolean.TRUE.equals(LOOKUP.get());
    }

    public static <T> Optional<T> gateOptional(Optional<T> found) {
        if (found == null || found.isEmpty()) {
            return found;
        }
        T value = found.get();
        if (value instanceof RecipeHolder<?> holder) {
            return holderBlocked(holder) ? Optional.empty() : found;
        }
        if (value instanceof Recipe<?> recipe) {
            return recipeBlocked(recipe) ? Optional.empty() : found;
        }
        return found;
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
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        return blockedId(holder.id(), level);
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe) {
        Level level = LEVEL.get();
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = CreateRecipeIds.idOf(recipe, level);
        return id != null && blockedId(id, level);
    }

    private static boolean blockedId(ResourceLocation id, Level level) {
        UUID caster = CASTER.get();
        if (caster != null) {
            return RecipeStageGate.isBlockedForOwner(id, caster, level);
        }
        return RecipeStageGate.isBlockedForOwner(id, null, level);
    }
}

package net.unfamily.anotherstages.compat.forbiddenarcanus;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Stage gate for Forbidden & Arcanus process machines and Hephaestus rituals.
 * Ritual lock ids are registry ids ({@code forbidden_arcanus:draco_arcanus_boots}),
 * not {@code RecipeHolder}s. No owner still applies world-stage locks.
 */
public final class ForbiddenArcanusStageGate {
    private ForbiddenArcanusStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinForbiddenArcanus();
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

    public static boolean ritualBlockedForPlayer(
            @Nullable Holder<?> ritual, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || ritual == null || player == null) {
            return false;
        }
        ResourceLocation id = ritualId(ritual);
        return id != null && RecipeStageGate.isBlockedForPlayer(id, player, level);
    }

    @Nullable
    public static ResourceLocation ritualId(@Nullable Holder<?> ritual) {
        if (ritual == null) {
            return null;
        }
        return ritual.unwrapKey().map(key -> key.location()).orElse(null);
    }
}

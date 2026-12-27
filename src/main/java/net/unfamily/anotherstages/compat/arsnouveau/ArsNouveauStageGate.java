package net.unfamily.anotherstages.compat.arsnouveau;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Ars Nouveau gates. Apparatus / Scribes / Ritual start use the interacting player when present.
 * Imbuement / Wixie / Crush are process paths. Insert stays allowed. No owner still applies.
 */
public final class ArsNouveauStageGate {
    private ArsNouveauStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsNouveau();
    }

    public static boolean blockedRecipe(
            @Nullable Object recipe, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || recipe == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = ArsNouveauRecipeIds.idOf(recipe, world);
        if (id == null) {
            return false;
        }
        return blockedId(id, be, world, player);
    }

    public static boolean blockedHolder(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || holder == null) {
            return false;
        }
        return blockedId(holder.id(), be, level, player);
    }

    public static boolean blockedId(
            @Nullable ResourceLocation id, @Nullable BlockEntity be, @Nullable Level level, @Nullable Player player) {
        if (!enabled() || id == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, world);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }
}

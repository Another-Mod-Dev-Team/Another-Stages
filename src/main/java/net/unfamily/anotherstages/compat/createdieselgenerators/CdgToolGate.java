package net.unfamily.anotherstages.compat.createdieselgenerators;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import org.jetbrains.annotations.Nullable;

/**
 * Shared gate for the CDG in-world tool crafts (wire cutters / hammer).
 * The tool crafts on item <em>use</em>: the held stack is the recipe input and the
 * using player is the subject (player-interactive world interaction, no owners).
 */
public final class CdgToolGate {
    private CdgToolGate() {}

    /**
     * @param held the stack the recipe matches on ({@code player.getItemInHand(hand)})
     * @return true when the craft must not start
     */
    public static boolean blockedToolUse(
            @Nullable Level level,
            @Nullable Player player,
            @Nullable InteractionHand hand,
            @Nullable RecipeType<?> type) {
        if (!AsConfig.mixinCreateDieselGenerators() || level == null || level.isClientSide()
                || player == null || hand == null || type == null) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return false;
        }
        return CdgStageGate.isToolRecipeBlocked(type, held, level, player.getUUID());
    }

    /** Convenience for the iterate-hands {@code use} implementations. */
    public static boolean anyHandBlocked(Level level, Player player, RecipeType<?> type) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (blockedToolUse(level, player, hand, type)) {
                return true;
            }
        }
        return false;
    }
}

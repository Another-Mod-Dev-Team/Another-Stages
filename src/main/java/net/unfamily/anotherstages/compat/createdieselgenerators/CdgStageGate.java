package net.unfamily.anotherstages.compat.createdieselgenerators;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.unfamily.anotherstages.compat.create.CreateFanSubject;
import net.unfamily.anotherstages.recipe.RecipeStageGate;

import java.util.Optional;
import java.util.UUID;

/**
 * Stage gate helpers for Create: Diesel Generators.
 * The two fermenting / distillation tank BEs resolve their own custom recipe types;
 * spout casting and in-world tool crafting (wire cutters / hammer) resolve their
 * recipes directly from the RecipeManager.
 */
public final class CdgStageGate {
    private CdgStageGate() {}

    /** Wire cutters / hammer in-world crafting: player-interactive, gate on the tool user. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean isToolRecipeBlocked(
            RecipeType<?> type, ItemStack stack, Level level, UUID playerUuid) {
        if (level == null || level.isClientSide() || stack == null || stack.isEmpty() || type == null) {
            return false;
        }
        Optional<? extends net.minecraft.world.item.crafting.RecipeHolder<?>> found =
                level.getRecipeManager().getRecipeFor((RecipeType) type, new SingleRecipeInput(stack), level);
        return found
                .map(holder -> RecipeStageGate.isBlockedForOwner(holder.id(), playerUuid, level))
                .orElse(false);
    }
}

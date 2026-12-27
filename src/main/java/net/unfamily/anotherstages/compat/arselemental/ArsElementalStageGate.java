package net.unfamily.anotherstages.compat.arselemental;

import alexthw.ars_elemental.recipe.HeadCutRecipe;
import alexthw.ars_elemental.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Ars Elemental unique gate: Head Cut drops. Apparatus / Imbuement / rituals inherit
 * the existing Ars Nouveau mixins, including {@code ars_elemental:netherite_upgrade}
 * and Sauce {@code sauce:armor_upgrade} / charm charging.
 */
public final class ArsElementalStageGate {
    private ArsElementalStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsElemental();
    }

    public static boolean headCutBlocked(@Nullable Level level, @Nullable EntityType<?> type, @Nullable Player player) {
        if (!enabled() || level == null || level.isClientSide() || type == null) {
            return false;
        }
        ResourceLocation mob = EntityType.getKey(type);
        for (RecipeHolder<HeadCutRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRegistry.HEAD_CUT.get())) {
            if (holder.value().mob != null && holder.value().mob.equals(mob)) {
                if (player != null) {
                    return RecipeStageGate.isBlockedForPlayer(holder.id(), player, level);
                }
                return RecipeStageGate.isBlockedForOwner(holder.id(), null, level);
            }
        }
        return false;
    }
}

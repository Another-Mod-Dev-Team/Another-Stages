package net.unfamily.anotherstages.compat.neovitae;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.owner.MachineOwners;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Neo Vitae process gates. Insert stays allowed. Locked recipes must not start.
 * No owner still applies world-stage locks. Sanguine Crafter prefers its native owner UUID.
 */
public final class NeoVitaeStageGate {
    private NeoVitaeStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinNeoVitae();
    }

    public static boolean blockedRecipe(
            @Nullable Object recipe, @Nullable BlockEntity be, @Nullable Level level, @Nullable UUID owner) {
        if (!enabled() || recipe == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = NeoVitaeRecipeIds.idOf(recipe, world);
        if (id == null) {
            return false;
        }
        UUID subject = owner != null ? owner : MachineOwners.get(be);
        return RecipeStageGate.isBlockedForOwner(id, subject, world);
    }

    public static boolean blockedHolder(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level, @Nullable UUID owner) {
        if (!enabled() || holder == null) {
            return false;
        }
        ResourceLocation recovered = NeoVitaeRecipeIds.idOfHolder(holder, level != null ? level : (be != null ? be.getLevel() : null));
        if (recovered != null) {
            return blockedId(recovered, be, level, owner);
        }
        return blockedId(holder.id(), be, level, owner);
    }

    public static boolean blockedId(
            @Nullable ResourceLocation id, @Nullable BlockEntity be, @Nullable Level level, @Nullable UUID owner) {
        if (!enabled() || id == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        UUID subject = owner != null ? owner : MachineOwners.get(be);
        return RecipeStageGate.isBlockedForOwner(id, subject, world);
    }
}

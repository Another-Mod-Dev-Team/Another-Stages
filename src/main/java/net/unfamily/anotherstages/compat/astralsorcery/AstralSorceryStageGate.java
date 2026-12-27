package net.unfamily.anotherstages.compat.astralsorcery;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Astral Sorcery process gates. Insert stays allowed. Locked recipes must not start.
 * Altar start passes the crafting player UUID when present. No owner still applies.
 */
public final class AstralSorceryStageGate {
    private AstralSorceryStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinAstralSorcery();
    }

    public static boolean blockedHolder(
            @Nullable RecipeHolder<?> holder, @Nullable BlockEntity be, @Nullable Level level, @Nullable UUID owner) {
        if (!enabled() || holder == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        ResourceLocation id = holder.id();
        if (owner != null) {
            return RecipeStageGate.isBlockedForOwner(id, owner, world);
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }

    public static boolean blockedId(
            @Nullable ResourceLocation id, @Nullable BlockEntity be, @Nullable Level level) {
        if (!enabled() || id == null) {
            return false;
        }
        Level world = level != null ? level : (be != null ? be.getLevel() : null);
        if (world != null && world.isClientSide()) {
            return false;
        }
        return RecipeStageGate.isBlockedForMachine(id, be, world);
    }
}

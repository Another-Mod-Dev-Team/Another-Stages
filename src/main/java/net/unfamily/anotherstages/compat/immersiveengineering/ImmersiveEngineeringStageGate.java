package net.unfamily.anotherstages.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import net.minecraft.core.BlockPos;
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

/**
 * Stage gate for Immersive Engineering process machines.
 * Multiblock ticks bind the master block entity. No owner still applies world-stage locks.
 */
public final class ImmersiveEngineeringStageGate {
    private static final ThreadLocal<BlockEntity> MACHINE = new ThreadLocal<>();

    private ImmersiveEngineeringStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinImmersiveEngineering();
    }

    public static void push(@Nullable IMultiblockContext<?> ctx) {
        MACHINE.set(masterOf(ctx));
    }

    public static void push(@Nullable BlockEntity be) {
        MACHINE.set(be);
    }

    public static void pop() {
        MACHINE.remove();
    }

    @Nullable
    public static BlockEntity machine() {
        return MACHINE.get();
    }

    @Nullable
    public static <T extends Recipe<?>> RecipeHolder<T> filterHolder(@Nullable RecipeHolder<T> holder) {
        if (!enabled() || holder == null) {
            return holder;
        }
        BlockEntity be = MACHINE.get();
        Level level = be == null ? null : be.getLevel();
        if (level == null || level.isClientSide()) {
            return holder;
        }
        return RecipeStageGate.isBlockedForMachine(holder.id(), be, level) ? null : holder;
    }

    @Nullable
    public static <T extends Recipe<?>> T filterRecipe(@Nullable T recipe) {
        if (!enabled() || recipe == null) {
            return recipe;
        }
        BlockEntity be = MACHINE.get();
        Level level = be == null ? null : be.getLevel();
        if (level == null || level.isClientSide()) {
            return recipe;
        }
        ResourceLocation id = idOf(recipe, level);
        if (id != null && RecipeStageGate.isBlockedForMachine(id, be, level)) {
            return null;
        }
        return recipe;
    }

    public static <T extends Recipe<?>> List<RecipeHolder<T>> filterHolders(@Nullable List<RecipeHolder<T>> holders) {
        if (!enabled() || holders == null || holders.isEmpty()) {
            return holders;
        }
        BlockEntity be = MACHINE.get();
        Level level = be == null ? null : be.getLevel();
        if (level == null || level.isClientSide()) {
            return holders;
        }
        List<RecipeHolder<T>> allowed = new ArrayList<>(holders.size());
        for (RecipeHolder<T> holder : holders) {
            if (!RecipeStageGate.isBlockedForMachine(holder.id(), be, level)) {
                allowed.add(holder);
            }
        }
        return allowed;
    }

    public static boolean craftingBlocked(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (!enabled() || recipe == null || level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForMachine(id, MACHINE.get(), level);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide()) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(recipe, type, level.getRecipeManager().getAllRecipesFor(type), RecipeHolder::id);
    }

    @Nullable
    private static BlockEntity masterOf(@Nullable IMultiblockContext<?> ctx) {
        if (ctx == null || ctx.getLevel() == null) {
            return null;
        }
        Level raw = ctx.getLevel().getRawLevel();
        BlockPos origin = ctx.getLevel().getAbsoluteOrigin();
        if (raw == null || origin == null) {
            return null;
        }
        return raw.getBlockEntity(origin);
    }
}

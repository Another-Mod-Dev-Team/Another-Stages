package net.unfamily.anotherstages.compat.createbigcannons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.crafting.BlockRecipe;

import java.util.ArrayList;
import java.util.List;

/**
 * CBC JEI lists block recipes (casting / boring / built-up heating) as
 * {@code BlockRecipe} values, not {@code RecipeHolder}. Melting lists Create
 * basin recipes. Recover ids from CBC's synced block-recipe map or the
 * client {@code RecipeManager}.
 */
public final class CreateBigCannonsRecipeIds {
    private CreateBigCannonsRecipeIds() {}

    public static boolean isCbcJeiRecipe(@Nullable Object recipe) {
        if (recipe == null) {
            return false;
        }
        String name = recipe.getClass().getName();
        return name.startsWith("rbasamoyai.createbigcannons.")
                || recipe instanceof BlockRecipe;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        if (recipe instanceof BlockRecipe) {
            return CbcStageGate.blockRecipeId(recipe);
        }
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder;
        }
        if (!(recipe instanceof Recipe<?> value)) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = scanManager(manager, value);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return scanManager(mc.getSingleplayerServer().getRecipeManager(), value);
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeManager manager, Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(manager.getAllRecipesFor(castType(type)), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(manager.getRecipes(), recipe);
    }

    @Nullable
    private static RecipeHolder<?> scan(Iterable<? extends RecipeHolder<?>> holders, Recipe<?> recipe) {
        RecipeHolder<?> equal = null;
        for (RecipeHolder<?> holder : holders) {
            if (holder.value() == recipe) {
                return holder;
            }
            if (equal == null && holder.value() != null && holder.value().equals(recipe)) {
                equal = holder;
            }
        }
        return equal;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType castType(RecipeType<?> type) {
        return (RecipeType) type;
    }

    private static List<RecipeManager> clientManagers() {
        List<RecipeManager> out = new ArrayList<>(2);
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                out.add(mc.level.getRecipeManager());
            }
            ClientPacketListener connection = mc.getConnection();
            if (connection != null) {
                RecipeManager synced = connection.getRecipeManager();
                if (synced != null && !out.contains(synced)) {
                    out.add(synced);
                }
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return out;
    }
}

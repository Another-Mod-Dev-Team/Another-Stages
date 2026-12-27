package net.unfamily.anotherstages.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.crafting.IAwakeningRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.IEnchanterRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.IInfusionRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.IReprocessorRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.ISoulExtractionRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.ISouliumSpawnerRecipe;
import com.blakebr0.mysticalagriculture.init.ModRecipeTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Restore Mystical Agriculture datapack ids from bare recipe instances.
 * 1.21.1 Cucumber {@code CachedRecipe} stores the recipe value, not the holder.
 * JEI categories also register bare {@code I*Recipe} values.
 */
public final class MysticalAgricultureRecipeIds {
    private MysticalAgricultureRecipeIds() {}

    public static boolean isMaRecipe(@Nullable Object recipe) {
        return recipe instanceof IInfusionRecipe
                || recipe instanceof IAwakeningRecipe
                || recipe instanceof IEnchanterRecipe
                || recipe instanceof IReprocessorRecipe
                || recipe instanceof ISoulExtractionRecipe
                || recipe instanceof ISouliumSpawnerRecipe;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe, @Nullable Level level) {
        RecipeHolder<?> holder = holderOn(level, recipe);
        if (holder != null) {
            return holder.id();
        }
        return idOf(recipe);
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        if (!(recipe instanceof Recipe<?> value)) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = findHolder(manager, value);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return findHolder(mc.getSingleplayerServer().getRecipeManager(), value);
        }
        return null;
    }

    @Nullable
    public static RecipeHolder<?> holderOn(@Nullable Level level, @Nullable Object recipe) {
        if (level == null || !(recipe instanceof Recipe<?> value)) {
            return null;
        }
        return findHolder(level.getRecipeManager(), value);
    }

    @Nullable
    private static RecipeHolder<?> findHolder(RecipeManager manager, Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(manager.getAllRecipesFor(castType(type)), recipe);
            if (typed != null) {
                return typed;
            }
        }
        for (RecipeType<?> extra : machineTypes()) {
            RecipeHolder<?> scanned = scan(manager.getAllRecipesFor(castType(extra)), recipe);
            if (scanned != null) {
                return scanned;
            }
        }
        return scan(manager.getAllRecipesFor(RecipeType.SMELTING), recipe);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType castType(RecipeType<?> type) {
        return (RecipeType) type;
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

    private static List<RecipeType<?>> machineTypes() {
        return List.of(
                ModRecipeTypes.INFUSION.get(),
                ModRecipeTypes.AWAKENING.get(),
                ModRecipeTypes.REPROCESSOR.get(),
                ModRecipeTypes.SOUL_EXTRACTION.get(),
                ModRecipeTypes.SOULIUM_SPAWNER.get(),
                ModRecipeTypes.ENCHANTER.get());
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

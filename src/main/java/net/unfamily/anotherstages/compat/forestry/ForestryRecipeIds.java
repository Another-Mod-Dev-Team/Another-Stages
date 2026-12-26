package net.unfamily.anotherstages.compat.forestry;

import forestry.api.core.machines.IForestryRecipe;
import forestry.apiculture.features.ApicultureRecipeTypes;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import forestry.core.platform.registration.FeatureRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Restore Forestry CE machine recipe ids and holders for JEI entries that only carry
 * the bare {@link IForestryRecipe} value.
 *
 * <p>Current Forestry CE recipes do not expose {@code getId()}. JEI still registers
 * unwrapped recipe objects (no {@code RecipeHolder}, no {@code getRegistryName}).
 * AS recovers the datapack {@link RecipeHolder} by identity, then {@code equals},
 * from the client / synced / integrated-server {@code RecipeManager}.</p>
 */
public final class ForestryRecipeIds {
    public static final String RECIPE_INTERFACE = "forestry.api.core.machines.IForestryRecipe";

    private ForestryRecipeIds() {}

    public static boolean isForestryRecipe(@Nullable Object recipe) {
        return recipe instanceof IForestryRecipe;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        if (!(recipe instanceof IForestryRecipe forestry)) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = findHolder(manager, forestry);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return findHolder(mc.getSingleplayerServer().getRecipeManager(), forestry);
        }
        return null;
    }

    @Nullable
    public static RecipeHolder<?> holderOn(@Nullable RecipeManager manager, @Nullable IForestryRecipe recipe) {
        if (manager == null || recipe == null) {
            return null;
        }
        return findHolder(manager, recipe);
    }

    @Nullable
    public static RecipeHolder<?> holderOn(@Nullable Level level, @Nullable IForestryRecipe recipe) {
        if (level == null || recipe == null) {
            return null;
        }
        return findHolder(level.getRecipeManager(), recipe);
    }

    public static List<ResourceLocation> matchIds(
            @Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder) {
        Set<ResourceLocation> out = new LinkedHashSet<>();
        if (recipeId != null) {
            out.add(recipeId);
        }
        if (holder != null && holder.id() != null) {
            out.add(holder.id());
        }
        return new ArrayList<>(out);
    }

    @Nullable
    private static RecipeHolder<?> findHolder(RecipeManager manager, IForestryRecipe recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(manager.getAllRecipesFor(castType(type)), recipe);
            if (typed != null) {
                return typed;
            }
        }
        for (FeatureRecipeType<?> feature : allMachineTypes()) {
            RecipeHolder<?> scanned = scan(manager.getAllRecipesFor(castType(feature.type())), recipe);
            if (scanned != null) {
                return scanned;
            }
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RecipeType castType(RecipeType<?> type) {
        return (RecipeType) type;
    }

    @Nullable
    private static RecipeHolder<?> scan(Iterable<? extends RecipeHolder<?>> holders, IForestryRecipe recipe) {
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

    private static List<FeatureRecipeType<?>> allMachineTypes() {
        return List.of(
                FactoryRecipeTypes.CARPENTER,
                FactoryRecipeTypes.CENTRIFUGE,
                FactoryRecipeTypes.SQUEEZER,
                FactoryRecipeTypes.SQUEEZER_CONTAINER,
                FactoryRecipeTypes.STILL,
                FactoryRecipeTypes.FERMENTER,
                FactoryRecipeTypes.SMELTER,
                FactoryRecipeTypes.FABRICATOR,
                FactoryRecipeTypes.FABRICATOR_SMELTING,
                FactoryRecipeTypes.MOISTENER,
                ApicultureRecipeTypes.HYGROREGULATOR);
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

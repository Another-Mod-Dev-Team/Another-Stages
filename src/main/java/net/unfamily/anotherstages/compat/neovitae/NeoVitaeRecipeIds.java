package net.unfamily.anotherstages.compat.neovitae;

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
 * Recover datapack ids from bare Neo Vitae recipe values.
 * JEI registers unwrapped recipe objects; Tabula / Ara store recipe values.
 */
public final class NeoVitaeRecipeIds {
    private NeoVitaeRecipeIds() {}

    public static boolean isNeoVitaeRecipe(@Nullable Object recipe) {
        return recipe != null && recipe.getClass().getName().startsWith("com.breakinblocks.neovitae.");
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe, @Nullable Level level) {
        if (level != null && recipe instanceof Recipe<?>) {
            RecipeHolder<?> found = holderOn(level, recipe);
            if (found != null) {
                return found.id();
            }
        }
        return idOf(recipe);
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
    public static RecipeHolder<?> holderOn(@Nullable Level level, @Nullable Object recipe) {
        if (level == null || !(recipe instanceof Recipe<?> value)) {
            return recipe instanceof RecipeHolder<?> holder ? holder : null;
        }
        return scanManager(level.getRecipeManager(), value);
    }

    @Nullable
    public static ResourceLocation idOfHolder(@Nullable RecipeHolder<?> holder, @Nullable Level level) {
        if (holder == null) {
            return null;
        }
        ResourceLocation recovered = idOf(holder.value(), level);
        return recovered != null ? recovered : holder.id();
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

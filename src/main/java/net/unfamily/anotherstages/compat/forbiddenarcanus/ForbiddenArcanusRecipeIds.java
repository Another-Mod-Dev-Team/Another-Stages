package net.unfamily.anotherstages.compat.forbiddenarcanus;

import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Registry;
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
 * Forbidden & Arcanus JEI lists bare Clibano recipes and {@link Ritual} values.
 * Ritual lock ids are Hephaestus registry ids, not datapack recipe holders.
 */
public final class ForbiddenArcanusRecipeIds {
    private ForbiddenArcanusRecipeIds() {}

    public static boolean isForbiddenArcanusObject(@Nullable Object recipe) {
        return recipe != null && recipe.getClass().getName().startsWith("com.stal111.forbidden_arcanus.");
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        if (recipe instanceof Ritual ritual) {
            return ritualId(ritual, null);
        }
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static ResourceLocation ritualId(@Nullable Ritual ritual, @Nullable Level level) {
        if (ritual == null) {
            return null;
        }
        Level resolved = level;
        if (resolved == null) {
            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    resolved = mc.level;
                } else if (mc.getSingleplayerServer() != null) {
                    resolved = mc.getSingleplayerServer().overworld();
                }
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        if (resolved == null) {
            return null;
        }
        try {
            Registry<Ritual> registry = resolved.registryAccess().registryOrThrow(FARegistries.RITUAL);
            return registry.getKey(ritual);
        } catch (RuntimeException ignored) {
            return null;
        }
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

package net.unfamily.anotherstages.compat.oritech;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.init.recipes.OritechRecipe;

import java.util.ArrayList;
import java.util.List;

/**
 * Recover datapack ids from Oritech recipes.
 * 1.21.1 {@code MachineBlockEntity.getRecipe()} sometimes rebuilds a holder whose id is the
 * <em>recipe type</em> id (e.g. {@code oritech:pulverizer}), not the datapack recipe id.
 * JEI 1.21.1 registers bare {@link OritechRecipe} values.
 */
public final class OritechRecipeIds {
    private OritechRecipeIds() {}

    public static boolean isOritechRecipe(@Nullable Object recipe) {
        return recipe instanceof OritechRecipe;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe) {
        RecipeHolder<?> holder = holderOf(recipe);
        return holder != null ? holder.id() : null;
    }

    @Nullable
    public static ResourceLocation idOf(@Nullable Object recipe, @Nullable Level level) {
        if (recipe instanceof OritechRecipe oritech && level != null) {
            ResourceLocation found = idOn(level.getRecipeManager(), oritech);
            if (found != null) {
                return found;
            }
        }
        return idOf(recipe);
    }

    @Nullable
    public static ResourceLocation idOfHolder(@Nullable RecipeHolder<?> holder, @Nullable Level level) {
        if (holder == null) {
            return null;
        }
        if (holder.value() instanceof OritechRecipe recipe && level != null) {
            ResourceLocation recovered = idOn(level.getRecipeManager(), recipe);
            if (recovered != null) {
                return recovered;
            }
        }
        ResourceLocation id = holder.id();
        if (level != null && level.getRecipeManager().byKey(id).isPresent()) {
            return id;
        }
        return id;
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe) {
        if (!(recipe instanceof OritechRecipe oritech)) {
            return null;
        }
        for (RecipeManager manager : clientManagers()) {
            RecipeHolder<?> found = findHolder(manager, oritech);
            if (found != null) {
                return found;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return findHolder(mc.getSingleplayerServer().getRecipeManager(), oritech);
        }
        return null;
    }

    @Nullable
    private static ResourceLocation idOn(RecipeManager manager, OritechRecipe recipe) {
        RecipeType<?> type = recipe.getType();
        if (type == null) {
            return null;
        }
        return RecipeInstanceIds.idOf(
                recipe, type, manager.getAllRecipesFor(castType(type)), RecipeHolder::id);
    }

    @Nullable
    private static RecipeHolder<?> findHolder(RecipeManager manager, OritechRecipe recipe) {
        RecipeType<?> type = recipe.getType();
        if (type == null) {
            return null;
        }
        RecipeHolder<?> equal = null;
        @SuppressWarnings("unchecked")
        Iterable<RecipeHolder<?>> holders =
                (Iterable<RecipeHolder<?>>) (Iterable<?>) manager.getAllRecipesFor(castType(type));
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

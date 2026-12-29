package net.unfamily.anotherstages.compat.forbiddenarcanus;

import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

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
    public static Identifier idOf(@Nullable Object recipe) {
        if (recipe instanceof Ritual ritual) {
            return ritualId(ritual, null);
        }
        RecipeHolder<?> holder = holderOf(recipe, null);
        return holder != null ? holder.id().identifier() : null;
    }

    @Nullable
    public static Identifier ritualId(@Nullable Ritual ritual, @Nullable Level level) {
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
            Registry<Ritual> registry = resolved.registryAccess().lookupOrThrow(FARegistries.RITUAL);
            return registry.getKey(ritual);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    @Nullable
    public static RecipeHolder<?> holderOf(@Nullable Object recipe, @Nullable Level level) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder;
        }
        if (!(recipe instanceof Recipe<?> value)) {
            return null;
        }
        if (level instanceof ServerLevel server) {
            RecipeHolder<?> found = scanManager(server.recipeAccess(), value);
            if (found != null) {
                return found;
            }
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSingleplayerServer() != null) {
                return scanManager(mc.getSingleplayerServer().getRecipeManager(), value);
            }
        } catch (RuntimeException ignored) {
            // dedicated / early init
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> scanManager(RecipeManager manager, Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type != null) {
            RecipeHolder<?> typed = scan(holdersOf(manager, type), recipe);
            if (typed != null) {
                return typed;
            }
        }
        return scan(manager.recipeMap().values(), recipe);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Iterable<? extends RecipeHolder<?>> holdersOf(RecipeManager manager, RecipeType<?> type) {
        return manager.recipeMap().byType((RecipeType) type);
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
}

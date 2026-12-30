package net.unfamily.anotherstages.recipe;

import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.client.StageAprilFools;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Client helpers for JEI presentation of staged recipes. */
public final class StageRecipeRvHelper {
    public enum Mode {
        NONE,
        OVERLAY,
        HIDE
    }

    public enum Corner {
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT
    }

    /** Dedicated 16×16 JEI badges under {@code textures/stage_locking/}. */
    public static final Identifier RECIPE_LOCKED =
            Identifier.fromNamespaceAndPath(AnotherStages.MOD_ID, "textures/stage_locking/recipe_locked.png");
    public static final Identifier RECIPE_LOCKED_FISH =
            Identifier.fromNamespaceAndPath(AnotherStages.MOD_ID, "textures/stage_locking/recipe_locked_fish.png");
    public static final int RECIPE_LOCKED_SIZE = 16;
    public static final int RECIPE_LOCKED_FISH_SIZE = 16;

    /** Slight reddish wash over the whole recipe layout. */
    public static final int OVERLAY_TINT = 0x44AA3030;

    private StageRecipeRvHelper() {}

    public static Mode modeFor(@Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder) {
        return modeFor(recipeId, holder, null);
    }

    public static Mode modeFor(
            @Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
        if (recipeId == null || !StageRecipeHandler.hasLoadedRules()) {
            return Mode.NONE;
        }
        List<StageRecipeRule> active = StageRecipeHandler.findActiveRulesClient(recipeId, holder, recipeView);
        if (active.isEmpty()) {
            return Mode.NONE;
        }
        // Highest priority wins (list already sorted desc); exclusive presentation.
        StageRecipeRule primary = active.getFirst();
        return "hide".equals(StageRecipeHandler.rvMode(primary)) ? Mode.HIDE : Mode.OVERLAY;
    }

    public static Identifier lockTexture() {
        return StageAprilFools.isAprilFools() ? RECIPE_LOCKED_FISH : RECIPE_LOCKED;
    }

    /** Native pixel size of {@link #lockTexture()} (16×16 lock / fish badges). */
    public static int lockTextureSize() {
        return StageAprilFools.isAprilFools() ? RECIPE_LOCKED_FISH_SIZE : RECIPE_LOCKED_SIZE;
    }

    public static List<StageRecipeRule> activeOverlayRules(
            @Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder) {
        return activeOverlayRules(recipeId, holder, null);
    }

    public static List<StageRecipeRule> activeOverlayRules(
            @Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
        List<StageRecipeRule> out = new ArrayList<>();
        if (recipeId == null) {
            return out;
        }
        for (StageRecipeRule rule : StageRecipeHandler.findActiveRulesClient(recipeId, holder, recipeView)) {
            if ("overlay".equals(StageRecipeHandler.rvMode(rule))) {
                out.add(rule);
            }
        }
        return out;
    }

    /** Corner from the first active overlay rule (default top_right). */
    public static Corner overlayCorner(@Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder) {
        return overlayCorner(recipeId, holder, null);
    }

    public static Corner overlayCorner(
            @Nullable Identifier recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
        for (StageRecipeRule rule : activeOverlayRules(recipeId, holder, recipeView)) {
            return toCorner(StageRecipeHandler.overlayCorner(rule));
        }
        return Corner.TOP_RIGHT;
    }

    public static Corner toCorner(String normalized) {
        return switch (StageRecipeHandler.normalizeOverlayCorner(normalized)) {
            case "top_left" -> Corner.TOP_LEFT;
            case "bottom_left" -> Corner.BOTTOM_LEFT;
            case "bottom_right" -> Corner.BOTTOM_RIGHT;
            default -> Corner.TOP_RIGHT;
        };
    }

    /**
     * Badge box [x, y] for a lock icon inside the category layout.
     */
    public static int[] lockBox(int width, int height, int lockSize, int pad, Corner corner) {
        int w = Math.max(lockSize, width);
        int h = Math.max(lockSize, height);
        int x = switch (corner) {
            case TOP_LEFT, BOTTOM_LEFT -> pad;
            case TOP_RIGHT, BOTTOM_RIGHT -> Math.max(0, w - lockSize - pad);
        };
        int y = switch (corner) {
            case TOP_LEFT, TOP_RIGHT -> pad;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> Math.max(0, h - lockSize - pad);
        };
        return new int[]{x, y};
    }

    public static List<String> stageHints(List<StageRecipeRule> rules) {
        Set<String> stages = new LinkedHashSet<>();
        for (StageRecipeRule rule : rules) {
            if (rule.stages == null) {
                continue;
            }
            for (StageCondition c : rule.stages) {
                if (c.stage != null && !c.stage.isBlank()) {
                    stages.add(c.stage.trim());
                }
            }
        }
        return new ArrayList<>(stages);
    }

    public static boolean hasCustomTooltips(StageRecipeRule rule) {
        return rule != null && (
                (rule.tooltips != null && !rule.tooltips.isEmpty())
                        || (rule.componentTooltips != null && !rule.componentTooltips.isEmpty()));
    }

    public static Component resolveTooltip(String raw) {
        if (raw.indexOf(' ') < 0 && raw.indexOf('.') >= 0) {
            return Component.translatable(raw);
        }
        return Component.literal(raw);
    }

    @Nullable
    public static Identifier idOf(Object recipe) {
        return idOf(recipe, null);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Identifier idOf(Object recipe, @Nullable IRecipeCategory<?> category) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id().identifier();
        }
        if (category != null) {
            try {
                // JEI 26+: getIdentifier; older / some mods still override getRegistryName.
                Identifier id = ((IRecipeCategory) category).getIdentifier(recipe);
                if (id != null) {
                    return id;
                }
            } catch (RuntimeException | AbstractMethodError | NoSuchMethodError ignored) {
                // fall through to getRegistryName
            }
            try {
                Identifier id = ((IRecipeCategory) category).getRegistryName(recipe);
                if (id != null) {
                    return id;
                }
            } catch (RuntimeException | AbstractMethodError | NoSuchMethodError ignored) {
                // fall through
            }
        }
        Identifier neoVitaeId = neoVitaeRecipeIdSoft(recipe);
        if (neoVitaeId != null) {
            return neoVitaeId;
        }
        Identifier nautecId = nautecRecipeIdSoft(recipe);
        if (nautecId != null) {
            return nautecId;
        }
        Identifier stellarisId = stellarisRecipeIdSoft(recipe);
        if (stellarisId != null) {
            return stellarisId;
        }
        Identifier pneumaticId = pneumaticCraftRecipeIdSoft(recipe);
        if (pneumaticId != null) {
            return pneumaticId;
        }
        Identifier apotheosisId = apotheosisRecipeIdSoft(recipe);
        if (apotheosisId != null) {
            return apotheosisId;
        }
        Identifier forbiddenId = forbiddenArcanusRecipeIdSoft(recipe);
        if (forbiddenId != null) {
            return forbiddenId;
        }
        Identifier botaniaId = botaniaRecipeIdSoft(recipe);
        if (botaniaId != null) {
            return botaniaId;
        }
        Identifier jdtId = justDireThingsRecipeIdSoft(recipe);
        if (jdtId != null) {
            return jdtId;
        }
        Identifier dynaId = justDynaThingsRecipeIdSoft(recipe);
        if (dynaId != null) {
            return dynaId;
        }
        Identifier amlId = arsMagicaLegacyRecipeIdSoft(recipe);
        if (amlId != null) {
            return amlId;
        }
        return null;
    }

    @Nullable
    public static RecipeHolder<?> asHolder(Object recipe) {
        return asHolder(recipe, null);
    }

    @Nullable
    public static RecipeHolder<?> asHolder(Object recipe, @Nullable Identifier recipeId) {
        if (recipe instanceof RecipeHolder<?> holder) {
            // FTBIC adapted cooking keeps vanilla smelting ids on MachineRecipe wrappers —
            // resolve the vanilla cooking holder so recipe_types / I/O match JEI locks.
            RecipeHolder<?> vanilla = resolveVanillaCookingIfAdapted(holder);
            if (vanilla != null) {
                return vanilla;
            }
            // Ender IO Alloy: keep remapped enderio:smelting/... holder as-is for RV (dual-id in handler).
            return holder;
        }
        RecipeHolder<?> neoVitaeHolder = neoVitaeHolderSoft(recipe);
        if (neoVitaeHolder != null) {
            return neoVitaeHolder;
        }
        RecipeHolder<?> nautecHolder = nautecHolderSoft(recipe);
        if (nautecHolder != null) {
            return nautecHolder;
        }
        RecipeHolder<?> stellarisHolder = stellarisHolderSoft(recipe);
        if (stellarisHolder != null) {
            return stellarisHolder;
        }
        RecipeHolder<?> pneumaticHolder = pneumaticCraftHolderSoft(recipe);
        if (pneumaticHolder != null) {
            return pneumaticHolder;
        }
        RecipeHolder<?> apotheosisHolder = apotheosisHolderSoft(recipe);
        if (apotheosisHolder != null) {
            return apotheosisHolder;
        }
        RecipeHolder<?> forbiddenHolder = forbiddenArcanusHolderSoft(recipe);
        if (forbiddenHolder != null) {
            return forbiddenHolder;
        }
        RecipeHolder<?> botaniaHolder = botaniaHolderSoft(recipe);
        if (botaniaHolder != null) {
            return botaniaHolder;
        }
        RecipeHolder<?> jdtHolder = justDireThingsHolderSoft(recipe);
        if (jdtHolder != null) {
            return jdtHolder;
        }
        RecipeHolder<?> dynaHolder = justDynaThingsHolderSoft(recipe);
        if (dynaHolder != null) {
            return dynaHolder;
        }
        if (recipeId == null) {
            return null;
        }
        // Synced client RecipeMap (dedicated + SP) then integrated server fallback.
        return net.unfamily.anotherstages.client.ClientSyncedRecipes.byId(recipeId);
    }

    /**
     * When JEI shows an FTBIC {@code MachineRecipe} adapted from vanilla cooking, the holder id
     * is the vanilla smelting/blasting/smoking id — prefer that holder for RV matching.
     */
    @Nullable
    private static RecipeHolder<?> resolveVanillaCookingIfAdapted(RecipeHolder<?> holder) {
        if (holder == null) {
            return null;
        }
        Recipe<?> value = holder.value();
        String className = value.getClass().getName();
        if (!className.contains("ftbic") || !className.contains("MachineRecipe")) {
            return null;
        }
        Identifier id = holder.id().identifier();
        if (id == null || !"minecraft".equals(id.getNamespace())) {
            return null;
        }
        return net.unfamily.anotherstages.client.ClientSyncedRecipes.byId(id);
    }

    /**
     * Neo Vitae 26 JEI registers bare recipe values. Soft-reflective so Neo Vitae absence
     * does not break class load. Dedicated clients still get the datapack id from the
     * category {@code getIdentifier}; holder recovery needs the integrated server.
     */
    @Nullable
    private static Identifier neoVitaeRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.breakinblocks.neovitae.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.neovitae.NeoVitaeRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> neoVitaeHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.breakinblocks.neovitae.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.neovitae.NeoVitaeRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * NauTec 2 JEI registers bare recipe values. Soft-reflective so NauTec absence
     * does not break class load.
     */
    @Nullable
    private static Identifier nautecRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.breakinblocks.nautec.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.nautec.NautecRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> nautecHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.breakinblocks.nautec.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.nautec.NautecRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Stellaris 26 JEI registers bare recipe values. Soft-reflective so Stellaris
     * absence does not break class load.
     */
    @Nullable
    private static Identifier stellarisRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("org.exodusstudio.stellaris.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.stellaris.StellarisRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> stellarisHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("org.exodusstudio.stellaris.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.stellaris.StellarisRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * PneumaticCraft JEI registers bare recipe values. Soft-reflective so PNC
     * absence does not break class load.
     */
    @Nullable
    private static Identifier pneumaticCraftRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("me.desht.pneumaticcraft.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> pneumaticCraftHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("me.desht.pneumaticcraft.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier apotheosisRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("dev.shadowsoffire.apotheosis.")
                && !name.startsWith("dev.shadowsoffire.apothic_enchanting.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.apotheosis.ApotheosisRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> apotheosisHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("dev.shadowsoffire.apotheosis.")
                && !name.startsWith("dev.shadowsoffire.apothic_enchanting.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.apotheosis.ApotheosisRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier forbiddenArcanusRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.stal111.forbidden_arcanus.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> forbiddenArcanusHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.stal111.forbidden_arcanus.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier botaniaRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("velrondevs.botania.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.botania.BotaniaRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> botaniaHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("velrondevs.botania.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.botania.BotaniaRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier justDireThingsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.direwolf20.justdirethings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdirethings.JustDireThingsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> justDireThingsHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.direwolf20.justdirethings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdirethings.JustDireThingsRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier justDynaThingsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.devdyna.justdynathings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Identifier arsMagicaLegacyRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null
                || !recipe.getClass().getName().startsWith("at.minecraftschurli.mods.arsmagicalegacy.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName(
                    "net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof Identifier identifier ? identifier : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> justDynaThingsHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.devdyna.justdynathings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class, net.minecraft.world.level.Level.class)
                    .invoke(null, recipe, null);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }
}

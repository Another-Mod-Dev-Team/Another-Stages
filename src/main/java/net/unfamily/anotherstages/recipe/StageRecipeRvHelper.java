package net.unfamily.anotherstages.recipe;

import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
    public static final ResourceLocation RECIPE_LOCKED =
            ResourceLocation.fromNamespaceAndPath(AnotherStages.MOD_ID, "textures/stage_locking/recipe_locked.png");
    public static final ResourceLocation RECIPE_LOCKED_FISH =
            ResourceLocation.fromNamespaceAndPath(AnotherStages.MOD_ID, "textures/stage_locking/recipe_locked_fish.png");
    public static final int RECIPE_LOCKED_SIZE = 16;
    public static final int RECIPE_LOCKED_FISH_SIZE = 16;

    /** Slight reddish wash over the whole recipe layout. */
    public static final int OVERLAY_TINT = 0x44AA3030;

    private StageRecipeRvHelper() {}

    public static Mode modeFor(@Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder) {
        return modeFor(recipeId, holder, null);
    }

    public static Mode modeFor(
            @Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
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

    public static ResourceLocation lockTexture() {
        return StageAprilFools.isAprilFools() ? RECIPE_LOCKED_FISH : RECIPE_LOCKED;
    }

    /** Native pixel size of {@link #lockTexture()} (16×16 lock / fish badges). */
    public static int lockTextureSize() {
        return StageAprilFools.isAprilFools() ? RECIPE_LOCKED_FISH_SIZE : RECIPE_LOCKED_SIZE;
    }

    public static List<StageRecipeRule> activeOverlayRules(
            @Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder) {
        return activeOverlayRules(recipeId, holder, null);
    }

    public static List<StageRecipeRule> activeOverlayRules(
            @Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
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
    public static Corner overlayCorner(@Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder) {
        return overlayCorner(recipeId, holder, null);
    }

    public static Corner overlayCorner(
            @Nullable ResourceLocation recipeId, @Nullable RecipeHolder<?> holder, @Nullable Object recipeView) {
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
    public static ResourceLocation idOf(Object recipe) {
        return idOf(recipe, null);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(Object recipe, @Nullable IRecipeCategory<?> category) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id();
        }
        if (category != null) {
            try {
                ResourceLocation fromCategory = ((IRecipeCategory) category).getRegistryName(recipe);
                if (fromCategory != null) {
                    return fromCategory;
                }
            } catch (RuntimeException | AbstractMethodError | NoSuchMethodError ignored) {
                // fall through
            }
        }
        ResourceLocation forestryId = forestryRecipeIdSoft(recipe);
        if (forestryId != null) {
            return forestryId;
        }
        ResourceLocation idRecipeId = integratedDynamicsRecipeIdSoft(recipe);
        if (idRecipeId != null) {
            return idRecipeId;
        }
        ResourceLocation maId = mysticalAgricultureRecipeIdSoft(recipe);
        if (maId != null) {
            return maId;
        }
        ResourceLocation oritechId = oritechRecipeIdSoft(recipe);
        if (oritechId != null) {
            return oritechId;
        }
        ResourceLocation neoVitaeId = neoVitaeRecipeIdSoft(recipe);
        if (neoVitaeId != null) {
            return neoVitaeId;
        }
        ResourceLocation astralId = astralRecipeIdSoft(recipe);
        if (astralId != null) {
            return astralId;
        }
        ResourceLocation adAstraId = adAstraRecipeIdSoft(recipe);
        if (adAstraId != null) {
            return adAstraId;
        }
        ResourceLocation nautecId = nautecRecipeIdSoft(recipe);
        if (nautecId != null) {
            return nautecId;
        }
        ResourceLocation stellarisId = stellarisRecipeIdSoft(recipe);
        if (stellarisId != null) {
            return stellarisId;
        }
        ResourceLocation pneumaticId = pneumaticCraftRecipeIdSoft(recipe);
        if (pneumaticId != null) {
            return pneumaticId;
        }
        ResourceLocation apotheosisId = apotheosisRecipeIdSoft(recipe);
        if (apotheosisId != null) {
            return apotheosisId;
        }
        ResourceLocation forbiddenId = forbiddenArcanusRecipeIdSoft(recipe);
        if (forbiddenId != null) {
            return forbiddenId;
        }
        ResourceLocation botaniaId = botaniaRecipeIdSoft(recipe);
        if (botaniaId != null) {
            return botaniaId;
        }
        ResourceLocation aaId = actuallyAdditionsRecipeIdSoft(recipe);
        if (aaId != null) {
            return aaId;
        }
        ResourceLocation jdtId = justDireThingsRecipeIdSoft(recipe);
        if (jdtId != null) {
            return jdtId;
        }
        ResourceLocation dynaId = justDynaThingsRecipeIdSoft(recipe);
        if (dynaId != null) {
            return dynaId;
        }
        ResourceLocation letsDoId = letsDoRecipeIdSoft(recipe);
        if (letsDoId != null) {
            return letsDoId;
        }
        ResourceLocation delightId = delightAddonRecipeIdSoft(recipe);
        if (delightId != null) {
            return delightId;
        }
        ResourceLocation cbcId = createBigCannonsRecipeIdSoft(recipe);
        if (cbcId != null) {
            return cbcId;
        }
        ResourceLocation fluxId = fluxNetworksRecipeIdSoft(recipe);
        if (fluxId != null) {
            return fluxId;
        }
        return advAeReactionIdSoft(recipe);
    }

    /**
     * Integrated Dynamics 1.21.1 JEI registers {@code *RecipeJEI} wrappers, not {@code RecipeHolder}.
     * Soft-reflective so Integrated Dynamics absence does not break class load.
     */
    @Nullable
    private static ResourceLocation integratedDynamicsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("org.cyclops.integrateddynamicscompat.modcompat.jei.")
                && !name.startsWith("org.cyclops.cyclopscore.modcompat.jei.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.integrateddynamics.IntegratedDynamicsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Forestry CE JEI registers unwrapped {@code IForestryRecipe} values (no holder, no
     * {@code getRegistryName}, no recipe {@code getId()}). Restore the datapack id from the
     * recovered {@code RecipeHolder}. Soft-reflective so Forestry absence does not break class load.
     */
    @Nullable
    private static Class<?> forestryRecipeInterface;
    private static boolean forestryRecipeInterfaceResolved;

    @Nullable
    private static ResourceLocation forestryRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        Class<?> iface = forestryRecipeInterface();
        if (iface == null || !iface.isInstance(recipe)) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.forestry.ForestryRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static Class<?> forestryRecipeInterface() {
        if (!forestryRecipeInterfaceResolved) {
            forestryRecipeInterfaceResolved = true;
            try {
                forestryRecipeInterface = Class.forName("forestry.api.core.machines.IForestryRecipe");
            } catch (ClassNotFoundException | LinkageError ignored) {
                forestryRecipeInterface = null;
            }
        }
        return forestryRecipeInterface;
    }

    /**
     * AdvAE JEI strips holders to bare {@code ReactionChamberRecipe}; restore id via recipe manager.
     * Soft-reflective so AdvAE absence does not break class load.
     */
    @Nullable
    private static ResourceLocation advAeReactionIdSoft(@Nullable Object recipe) {
        if (recipe == null
                || !"net.pedroksl.advanced_ae.recipes.ReactionChamberRecipe".equals(recipe.getClass().getName())) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.advancedae.AdvAeReactionIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    public static RecipeHolder<?> asHolder(Object recipe) {
        return asHolder(recipe, null);
    }

    @Nullable
    public static RecipeHolder<?> asHolder(Object recipe, @Nullable ResourceLocation recipeId) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder;
        }
        RecipeHolder<?> forestryHolder = forestryHolderSoft(recipe);
        if (forestryHolder != null) {
            return forestryHolder;
        }
        RecipeHolder<?> idHolder = integratedDynamicsHolderSoft(recipe);
        if (idHolder != null) {
            return idHolder;
        }
        RecipeHolder<?> maHolder = mysticalAgricultureHolderSoft(recipe);
        if (maHolder != null) {
            return maHolder;
        }
        RecipeHolder<?> oritechHolder = oritechHolderSoft(recipe);
        if (oritechHolder != null) {
            return oritechHolder;
        }
        RecipeHolder<?> neoVitaeHolder = neoVitaeHolderSoft(recipe);
        if (neoVitaeHolder != null) {
            return neoVitaeHolder;
        }
        RecipeHolder<?> astralHolder = astralHolderSoft(recipe);
        if (astralHolder != null) {
            return astralHolder;
        }
        RecipeHolder<?> adAstraHolder = adAstraHolderSoft(recipe);
        if (adAstraHolder != null) {
            return adAstraHolder;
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
        RecipeHolder<?> aaHolder = actuallyAdditionsHolderSoft(recipe);
        if (aaHolder != null) {
            return aaHolder;
        }
        RecipeHolder<?> jdtHolder = justDireThingsHolderSoft(recipe);
        if (jdtHolder != null) {
            return jdtHolder;
        }
        RecipeHolder<?> dynaHolder = justDynaThingsHolderSoft(recipe);
        if (dynaHolder != null) {
            return dynaHolder;
        }
        RecipeHolder<?> letsDoHolder = letsDoHolderSoft(recipe);
        if (letsDoHolder != null) {
            return letsDoHolder;
        }
        RecipeHolder<?> delightHolder = delightAddonHolderSoft(recipe);
        if (delightHolder != null) {
            return delightHolder;
        }
        RecipeHolder<?> cbcHolder = createBigCannonsHolderSoft(recipe);
        if (cbcHolder != null) {
            return cbcHolder;
        }
        if (recipeId == null) {
            return null;
        }
        // Client RecipeManager is synced on dedicated servers and SP; recover the holder so
        // recipe_types / outputs / inputs match Forestry (and other) bare JEI recipe values.
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                RecipeHolder<?> fromClient = mc.level.getRecipeManager().byKey(recipeId).orElse(null);
                if (fromClient != null) {
                    return fromClient;
                }
            }
            if (mc.getConnection() != null) {
                RecipeHolder<?> fromSync = mc.getConnection().getRecipeManager().byKey(recipeId).orElse(null);
                if (fromSync != null) {
                    return fromSync;
                }
            }
            // Integrated server fallback when the client recipe map is not ready yet.
            if (mc.getSingleplayerServer() != null) {
                return mc.getSingleplayerServer().getRecipeManager().byKey(recipeId).orElse(null);
            }
        } catch (RuntimeException ignored) {
            // dedicated client / early init
        }
        return null;
    }

    @Nullable
    private static RecipeHolder<?> integratedDynamicsHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("org.cyclops.integrateddynamicscompat.modcompat.jei.")
                && !name.startsWith("org.cyclops.cyclopscore.modcompat.jei.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.integrateddynamics.IntegratedDynamicsRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Mystical Agriculture 1.21.1 JEI registers bare {@code I*Recipe} values.
     * Soft-reflective so Mystical Agriculture absence does not break class load.
     */
    @Nullable
    private static ResourceLocation mysticalAgricultureRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("com.blakebr0.mysticalagriculture.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName(
                    "net.unfamily.anotherstages.compat.mysticalagriculture.MysticalAgricultureRecipeIds");
            Object ma = helper.getMethod("isMaRecipe", Object.class).invoke(null, recipe);
            if (!(ma instanceof Boolean b) || !b) {
                return null;
            }
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> mysticalAgricultureHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("com.blakebr0.mysticalagriculture.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName(
                    "net.unfamily.anotherstages.compat.mysticalagriculture.MysticalAgricultureRecipeIds");
            Object ma = helper.getMethod("isMaRecipe", Object.class).invoke(null, recipe);
            if (!(ma instanceof Boolean b) || !b) {
                return null;
            }
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Oritech 1.21.1 JEI registers bare {@code OritechRecipe} values, not {@code RecipeHolder}.
     * Soft-reflective so Oritech absence does not break class load.
     */
    @Nullable
    private static ResourceLocation oritechRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !"rearth.oritech.init.recipes.OritechRecipe".equals(recipe.getClass().getName())) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.oritech.OritechRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> oritechHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !"rearth.oritech.init.recipes.OritechRecipe".equals(recipe.getClass().getName())) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.oritech.OritechRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Neo Vitae JEI registers bare recipe values. Soft-reflective so Neo Vitae absence
     * does not break class load.
     */
    @Nullable
    private static ResourceLocation neoVitaeRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.breakinblocks.neovitae.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.neovitae.NeoVitaeRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Astral Sorcery JEI registers bare recipe values. Soft-reflective so Astral absence
     * does not break class load.
     */
    @Nullable
    private static ResourceLocation astralRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("hellfirepvp.astralsorcery.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> astralHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("hellfirepvp.astralsorcery.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.astralsorcery.AstralSorceryRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Ad Astra JEI registers bare recipe values. Soft-reflective so Ad Astra absence
     * does not break class load.
     */
    @Nullable
    private static ResourceLocation adAstraRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("earth.terrarium.adastra.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.adastra.AdAstraRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> adAstraHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("earth.terrarium.adastra.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.adastra.AdAstraRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    private static boolean isNautecRecipeClass(@Nullable Object recipe) {
        if (recipe == null) {
            return false;
        }
        String name = recipe.getClass().getName();
        return name.startsWith("com.breakinblocks.nautec.") || name.startsWith("com.portingdeadmods.nautec.");
    }

    /**
     * NauTec 2 / original NauTec JEI registers bare recipe values. Soft-reflective
     * so NauTec absence does not break class load.
     */
    @Nullable
    private static ResourceLocation nautecRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !isNautecRecipeClass(recipe)) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.nautec.NautecRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> nautecHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !isNautecRecipeClass(recipe)) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.nautec.NautecRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * Stellaris JEI registers bare recipe values. Soft-reflective so Stellaris absence
     * does not break class load.
     */
    @Nullable
    private static ResourceLocation stellarisRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.st0x0ef.stellaris.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.stellaris.StellarisRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> stellarisHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.st0x0ef.stellaris.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.stellaris.StellarisRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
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
    private static ResourceLocation pneumaticCraftRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("me.desht.pneumaticcraft.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation apotheosisRecipeIdSoft(@Nullable Object recipe) {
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
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation forbiddenArcanusRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.stal111.forbidden_arcanus.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.forbiddenarcanus.ForbiddenArcanusRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation botaniaRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("velrondevs.botania.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.botania.BotaniaRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation justDireThingsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.direwolf20.justdirethings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdirethings.JustDireThingsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation justDynaThingsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("com.devdyna.justdynathings.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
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
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation actuallyAdditionsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("de.ellpeck.actuallyadditions.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> actuallyAdditionsHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("de.ellpeck.actuallyadditions.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> forestryHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        Class<?> iface = forestryRecipeInterface();
        if (iface == null || !iface.isInstance(recipe)) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.forestry.ForestryRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation letsDoRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("net.satisfy.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.letsdo.LetsDoRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> letsDoHolderSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("net.satisfy.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.letsdo.LetsDoRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation delightAddonRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("ianm1647.expandeddelight.") && !name.startsWith("umpaz.brewinandchewin.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.delightaddons.DelightAddonRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> delightAddonHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("ianm1647.expandeddelight.") && !name.startsWith("umpaz.brewinandchewin.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.delightaddons.DelightAddonRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation createBigCannonsRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("rbasamoyai.createbigcannons.")
                && !name.startsWith("com.simibubi.create.content.processing.basin.")) {
            return null;
        }
        try {
            Class<?> helper =
                    Class.forName("net.unfamily.anotherstages.compat.createbigcannons.CreateBigCannonsRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static RecipeHolder<?> createBigCannonsHolderSoft(@Nullable Object recipe) {
        if (recipe == null) {
            return null;
        }
        String name = recipe.getClass().getName();
        if (!name.startsWith("rbasamoyai.createbigcannons.")
                && !name.startsWith("com.simibubi.create.content.processing.basin.")) {
            return null;
        }
        try {
            Class<?> helper =
                    Class.forName("net.unfamily.anotherstages.compat.createbigcannons.CreateBigCannonsRecipeIds");
            Object holder = helper.getMethod("holderOf", Object.class).invoke(null, recipe);
            return holder instanceof RecipeHolder<?> rh ? rh : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation fluxNetworksRecipeIdSoft(@Nullable Object recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("sonar.fluxnetworks.")) {
            return null;
        }
        try {
            Class<?> helper = Class.forName("net.unfamily.anotherstages.compat.fluxnetworks.FluxNetworksRecipeIds");
            Object id = helper.getMethod("idOf", Object.class).invoke(null, recipe);
            return id instanceof ResourceLocation rl ? rl : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }
}

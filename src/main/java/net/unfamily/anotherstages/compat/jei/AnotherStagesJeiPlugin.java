package net.unfamily.anotherstages.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.unfamily.anotherstages.client.gui.stagegen.StageGeneratorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.client.ClientStageCache;
import net.unfamily.anotherstages.item.AsItems;
import net.unfamily.anotherstages.item.StageItemHandler;
import net.unfamily.anotherstages.item.StageItemRvHelper;
import net.unfamily.anotherstages.recipe.StageRecipeHandler;
import net.unfamily.anotherstages.recipe.StageRecipeRvHelper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JEI: hide staged ingredients / recipes, lock overlays via NeoForge item decorations
 * and {@link StageRecipeLockDecorator}.
 */
@JeiPlugin
public final class AnotherStagesJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(AnotherStages.MOD_ID, "jei");
    private static IJeiRuntime runtime;
    private static final Set<Item> currentlyHiddenItems = new HashSet<>();
    private static final Map<RecipeType<?>, Set<Object>> currentlyHiddenRecipes = new HashMap<>();
    private static final int RECIPE_SCAN_BUDGET = 400;
    private static String lastFingerprint = "";
    private static boolean recipeScanActive;
    private static String scanFingerprint = "";
    private static List<IRecipeCategory<?>> scanCategories = List.of();
    private static int scanCategoryIndex;
    private static IRecipeCategory<?> scanCategory;
    private static RecipeType<?> scanType;
    private static Iterator<?> scanRecipes;
    private static Map<RecipeType<?>, Set<Object>> scanShouldHide;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(
                StageGeneratorScreen.class,
                new StageGenGhostIngredientHandler());
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        Set<ResourceLocation> seen = new HashSet<>();
        registration.getJeiHelpers().getAllRecipeTypes().forEach(type -> {
            if (seen.add(type.getUid())) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                RecipeType rawType = type;
                registration.addRecipeCategoryDecorator(rawType, StageRecipeLockDecorator.INSTANCE);
            }
        });
        // Forestry CE registers custom JEI types (bare IForestryRecipe). Decorate them even if
        // getAllRecipeTypes() has not listed a Forestry category yet.
        if (ModList.get().isLoaded("forestry")) {
            for (String path : List.of(
                    "carpenter", "centrifuge", "fabricator", "fermenter",
                    "moistener", "smelter", "squeezer", "still")) {
                RecipeType<Object> forestryType = RecipeType.create("forestry", path, Object.class);
                if (seen.add(forestryType.getUid())) {
                    @SuppressWarnings({"unchecked", "rawtypes"})
                    RecipeType rawType = forestryType;
                    registration.addRecipeCategoryDecorator(rawType, StageRecipeLockDecorator.INSTANCE);
                }
            }
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        lastFingerprint = "";
        ensureHardcorePlaceholderHidden(jeiRuntime.getIngredientManager());
        refreshAll();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        currentlyHiddenItems.clear();
        currentlyHiddenRecipes.clear();
        lastFingerprint = "";
        abortRecipeScan();
    }

    /** Called from a soft client tick when JEI is present. */
    public static void onClientTick() {
        if (runtime == null) {
            return;
        }
        refreshAll();
    }

    public static boolean isHideScanInProgress() {
        return recipeScanActive;
    }

    private static void refreshAll() {
        if (runtime == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null) {
            abortRecipeScan();
            restoreAllItems(runtime.getIngredientManager());
            ensureHardcorePlaceholderHidden(runtime.getIngredientManager());
            restoreAllRecipes(runtime.getRecipeManager());
            return;
        }

        String fingerprint = ClientStageCache.fingerprint()
                + "|items=" + StageItemHandler.itemRuleRevision()
                + "|recipes=" + StageRecipeHandler.clientRuleRevision();
        if (fingerprint.equals(lastFingerprint) && !recipeScanActive) {
            return;
        }
        if (!recipeScanActive || !fingerprint.equals(scanFingerprint)) {
            scanFingerprint = fingerprint;
            refreshHiddenIngredients(player, level);
            startRecipeScan();
        }
        continueRecipeScan();
    }

    private static void refreshHiddenIngredients(Player player, Level level) {
        IIngredientManager manager = runtime.getIngredientManager();
        Set<Item> shouldHide = new HashSet<>();
        // Always hide the generic hardcore placeholder from JEI.
        shouldHide.add(AsItems.STAGE_LOCKED_HARDCORE.get());
        if (StageItemHandler.hasHideItemRules()) {
            if (StageItemHandler.hideItemsNeedFullRegistryScan()) {
                for (Item item : BuiltInRegistries.ITEM) {
                    considerHideItem(player, level, item, shouldHide);
                }
            } else {
                Set<Item> candidates = new HashSet<>();
                StageItemHandler.collectHideCandidateItems(candidates);
                for (Item item : candidates) {
                    considerHideItem(player, level, item, shouldHide);
                }
            }
        }

        List<ItemStack> toRestore = new ArrayList<>();
        for (Item item : currentlyHiddenItems) {
            if (!shouldHide.contains(item)) {
                toRestore.add(new ItemStack(item));
            }
        }
        if (!toRestore.isEmpty()) {
            manager.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, toRestore);
        }

        List<ItemStack> toHide = new ArrayList<>();
        for (Item item : shouldHide) {
            if (!currentlyHiddenItems.contains(item)) {
                toHide.add(new ItemStack(item));
            }
        }
        if (!toHide.isEmpty()) {
            manager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, toHide);
        }

        currentlyHiddenItems.clear();
        currentlyHiddenItems.addAll(shouldHide);
    }

    private static void considerHideItem(Player player, Level level, Item item, Set<Item> shouldHide) {
        if (item == null || AsItems.isHardcorePlaceholder(item)) {
            return;
        }
        // Stage Bundle stays listed in JEI even if a pack rule would hide it.
        if (net.unfamily.anotherstages.item.curio.AsCurioItems.isStageBundle(item)) {
            return;
        }
        if (StageItemRvHelper.modeFor(player, level, item) == StageItemRvHelper.Mode.HIDE) {
            shouldHide.add(item);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void startRecipeScan() {
        abortRecipeScan();
        IRecipeManager recipeManager = runtime.getRecipeManager();
        if (!StageRecipeHandler.hasLoadedRules() || !StageRecipeHandler.hasHideRecipeRules()) {
            restoreAllRecipes(recipeManager);
            lastFingerprint = scanFingerprint;
            return;
        }
        scanCategories = recipeManager.createRecipeCategoryLookup()
                .includeHidden()
                .get()
                .toList();
        scanShouldHide = new HashMap<>();
        scanCategoryIndex = 0;
        scanCategory = null;
        scanType = null;
        scanRecipes = null;
        recipeScanActive = true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void continueRecipeScan() {
        if (!recipeScanActive || runtime == null) {
            return;
        }
        IRecipeManager recipeManager = runtime.getRecipeManager();
        int budget = RECIPE_SCAN_BUDGET;
        while (budget > 0) {
            if (scanRecipes == null || !scanRecipes.hasNext()) {
                if (scanCategoryIndex >= scanCategories.size()) {
                    applyHiddenRecipes(recipeManager, scanShouldHide);
                    lastFingerprint = scanFingerprint;
                    abortRecipeScan();
                    return;
                }
                IRecipeCategory<?> category = scanCategories.get(scanCategoryIndex++);
                RecipeType<?> type = category.getRecipeType();
                String typeUid = type.getUid() != null ? type.getUid().toString() : null;
                if (!StageRecipeHandler.hideRecipeCategoryMayMatch(typeUid)) {
                    continue;
                }
                scanCategory = category;
                scanType = type;
                scanRecipes = recipeManager.createRecipeLookup(type)
                        .includeHidden()
                        .get()
                        .toList()
                        .iterator();
                continue;
            }
            Object recipe = scanRecipes.next();
            budget--;
            ResourceLocation id = StageRecipeRvHelper.idOf(recipe, scanCategory);
            RecipeHolder<?> holder = StageRecipeRvHelper.asHolder(recipe, id);
            if (StageRecipeRvHelper.modeFor(id, holder, recipe) == StageRecipeRvHelper.Mode.HIDE) {
                scanShouldHide.computeIfAbsent(scanType, t -> new HashSet<>()).add(recipe);
            }
        }
    }

    private static void abortRecipeScan() {
        recipeScanActive = false;
        scanCategories = List.of();
        scanCategoryIndex = 0;
        scanCategory = null;
        scanType = null;
        scanRecipes = null;
        scanShouldHide = null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void applyHiddenRecipes(IRecipeManager recipeManager, Map<RecipeType<?>, Set<Object>> shouldHide) {
        Map<RecipeType<?>, Set<Object>> hide = shouldHide != null ? shouldHide : Map.of();
        for (Map.Entry<RecipeType<?>, Set<Object>> entry : currentlyHiddenRecipes.entrySet()) {
            RecipeType type = entry.getKey();
            Set<Object> wasHidden = entry.getValue();
            Set<Object> nowHidden = hide.getOrDefault(type, Set.of());
            List toRestore = new ArrayList();
            for (Object recipe : wasHidden) {
                if (!nowHidden.contains(recipe)) {
                    toRestore.add(recipe);
                }
            }
            if (!toRestore.isEmpty()) {
                recipeManager.unhideRecipes(type, toRestore);
            }
        }

        for (Map.Entry<RecipeType<?>, Set<Object>> entry : hide.entrySet()) {
            RecipeType type = entry.getKey();
            Set<Object> nowHidden = entry.getValue();
            Set<Object> wasHidden = currentlyHiddenRecipes.getOrDefault(type, Set.of());
            List toHide = new ArrayList();
            for (Object recipe : nowHidden) {
                if (!wasHidden.contains(recipe)) {
                    toHide.add(recipe);
                }
            }
            if (!toHide.isEmpty()) {
                recipeManager.hideRecipes(type, toHide);
            }
        }

        currentlyHiddenRecipes.clear();
        currentlyHiddenRecipes.putAll(hide);
    }

    private static void restoreAllItems(IIngredientManager manager) {
        if (currentlyHiddenItems.isEmpty()) {
            return;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : currentlyHiddenItems) {
            if (AsItems.isHardcorePlaceholder(item)) {
                continue;
            }
            stacks.add(new ItemStack(item));
        }
        if (!stacks.isEmpty()) {
            manager.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, stacks);
        }
        currentlyHiddenItems.removeIf(item -> !AsItems.isHardcorePlaceholder(item));
    }

    private static void ensureHardcorePlaceholderHidden(IIngredientManager manager) {
        Item hardcore = AsItems.STAGE_LOCKED_HARDCORE.get();
        if (currentlyHiddenItems.contains(hardcore)) {
            return;
        }
        manager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, List.of(new ItemStack(hardcore)));
        currentlyHiddenItems.add(hardcore);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void restoreAllRecipes(IRecipeManager recipeManager) {
        if (currentlyHiddenRecipes.isEmpty()) {
            return;
        }
        for (Map.Entry<RecipeType<?>, Set<Object>> entry : currentlyHiddenRecipes.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                recipeManager.unhideRecipes((RecipeType) entry.getKey(), (Collection) entry.getValue());
            }
        }
        currentlyHiddenRecipes.clear();
    }
}

package net.unfamily.anotherstages.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.block.StageBlockHandler;
import net.unfamily.anotherstages.restriction.RestrictionPriority;
import net.unfamily.anotherstages.util.StageIdMatchers;
import org.jetbrains.annotations.Nullable;
import net.unfamily.iskalib.load.LoadFilesystemBootstrap;
import net.unfamily.iskalib.load.StagesLogic;
import net.unfamily.iskalib.load.LoadJson;
import net.unfamily.iskalib.load.LoadModCondition;
import net.unfamily.iskalib.load.LoadModGate;
import net.unfamily.iskalib.stage.StageRegistry;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages staged items by checking inventories and applying consequences
 * based on restrictions defined in JSON files.
 */
public class StageItemHandler {
    public static final String STAGE_ITEMS_SUBDIR = "another_stages_items";
    public static final String STAGE_ITEMS_SUBDIR_LEGACY = "iska_utils_stage_items";
    public static final String TYPE_STAGE_ITEM = "another_stages:stage_item";
    public static final String TYPE_STAGE_ITEM_UTILS = "iska_utils:stage_item";
    public static final String TYPE_STAGE_ITEM_LIB = "iska_lib:stage_item";
    private static final java.util.Set<String> ACCEPTED_TYPES = java.util.Set.of(
            TYPE_STAGE_ITEM, TYPE_STAGE_ITEM_UTILS, TYPE_STAGE_ITEM_LIB);

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(StageItemHandler.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    
    // Map of item restrictions loaded from JSON files
    private static final Map<String, StageItemRestriction> DATAPACK_ITEM_RESTRICTIONS = new HashMap<>();
    /** Restrictions registered from KubeJS scripts (cleared on script reload only). */
    private static final Map<String, StageItemRestriction> SCRIPT_ITEM_RESTRICTIONS = new HashMap<>();
    /** Exact item-id index; tag / mod / regex rules live in {@link #BROAD_RULES}. */
    private static final Map<ResourceLocation, List<StageItemRule>> BY_ITEM = new HashMap<>();
    private static final List<StageItemRule> BROAD_RULES = new ArrayList<>();
    /** Load-order snapshot used to keep tooltip / RV rule order identical to a full scan. */
    private static final List<StageItemRule> ORDERED_RULES = new ArrayList<>();
    /** Rules that can eject inventory / armor / curios; rebuilt with the matcher index. */
    private static final List<StageItemRule> INVENTORY_RULES = new ArrayList<>();
    private static int ITEM_RULE_REVISION;
    private static boolean ANY_HIDE_ITEM_RULES;
    private static boolean HIDE_ITEMS_NEED_FULL_SCAN;

    /**
     * Loads item restrictions from any {@code data/<namespace>/load/…} file whose
     * {@code type} is {@code another_stages:stage_item}, {@code iska_utils:stage_item}, or {@code iska_lib:stage_item}.
     * Recommended folder: {@code load/another_stages_items/} (legacy {@code load/iska_utils_stage_items/} still works).
     */
    public static void loadAll(ResourceManager resourceManagerOrNull) {
        DATAPACK_ITEM_RESTRICTIONS.clear();
        try {
            Map<ResourceLocation, JsonElement> merged = collectMerged(resourceManagerOrNull);
            for (var e : LoadJson.orderedEntries(merged)) {
                if (!e.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject json = e.getValue().getAsJsonObject();
                if (json.has("type") && ACCEPTED_TYPES.contains(json.get("type").getAsString())) {
                    StageItemRestriction restriction = parseRestriction(json);
                    String id = LoadJson.definitionIdFromLocation(e.getKey());
                    DATAPACK_ITEM_RESTRICTIONS.put(id, restriction);
                    LOGGER.info("Loaded item restriction: {}", id);
                }
            }
            LOGGER.info(
                    "Loaded {} item restrictions ({} script)",
                    DATAPACK_ITEM_RESTRICTIONS.size() + SCRIPT_ITEM_RESTRICTIONS.size(),
                    SCRIPT_ITEM_RESTRICTIONS.size());
        } catch (Exception e) {
            LOGGER.error("Error loading item restrictions: {}", e.getMessage());
        }
        rebuildIndexes();
    }

    private static Map<ResourceLocation, JsonElement> collectBootstrap() {
        return collectMerged(null);
    }

    /** ResourceManager first, then jars + live filesystem roots (filesystem wins on same id). */
    private static Map<ResourceLocation, JsonElement> collectMerged(ResourceManager resourceManagerOrNull) {
        Map<ResourceLocation, JsonElement> merged = new java.util.LinkedHashMap<>();
        if (resourceManagerOrNull != null) {
            merged.putAll(LoadJson.collectMergedJsonForTypes(resourceManagerOrNull, ACCEPTED_TYPES));
        }
        merged.putAll(LoadJson.collectFromModJar("another_stages", "another_stages", STAGE_ITEMS_SUBDIR));
        merged.putAll(LoadJson.collectFromModJar("another_stages", "another_stages", STAGE_ITEMS_SUBDIR_LEGACY));
        merged.putAll(LoadJson.collectFromModJar("iska_lib", "iska_lib", STAGE_ITEMS_SUBDIR_LEGACY));
        merged.putAll(LoadJson.collectFromModJar("iska_utils", "iska_utils", STAGE_ITEMS_SUBDIR_LEGACY));
        int external = LoadFilesystemBootstrap.mergeIntoForTypes(merged, ACCEPTED_TYPES);
        if (external > 0) {
            LOGGER.info("Item stage: merged {} file(s) from configured datapack paths", external);
        }
        return merged;
    }

    /**
     * Collects all stage ids referenced by loaded item restrictions (for command suggestions).
     */
    public static java.util.Set<String> collectReferencedStages() {
        return collectReferencedStages(null);
    }

    public static java.util.Set<String> collectReferencedStages(@org.jetbrains.annotations.Nullable String stageType) {
        String want = stageType == null || stageType.isBlank()
                ? null
                : stageType.trim().toLowerCase(java.util.Locale.ROOT);
        if ("team_player".equals(want)) {
            want = "team";
        }
        java.util.LinkedHashSet<String> stages = new java.util.LinkedHashSet<>();
        for (StageItemRestriction restriction : allRestrictions()) {
            if (restriction == null || restriction.restrictions == null) {
                continue;
            }
            for (StageItemRule rule : restriction.restrictions) {
                if (rule == null || rule.stages == null) {
                    continue;
                }
                for (StageCondition condition : rule.stages) {
                    if (condition == null || condition.stage == null || condition.stage.isBlank()) {
                        continue;
                    }
                    String type = condition.stageType == null || condition.stageType.isBlank()
                            ? "player"
                            : condition.stageType.trim().toLowerCase(java.util.Locale.ROOT);
                    if ("team_player".equals(type)) {
                        type = "team";
                    }
                    if (want != null && !want.equals(type)) {
                        continue;
                    }
                    stages.add(condition.stage.trim());
                }
            }
        }
        return stages;
    }
    
    /**
     * Loads all item restrictions from JSON files
     */
    public static void loadItemRestrictions(Path configPath) {
        DATAPACK_ITEM_RESTRICTIONS.clear();
        
        try {
            Files.list(configPath)
                .filter(path -> path.toString().endsWith(".json") && !path.getFileName().toString().equals("example.json"))
                .forEach(path -> {
                    try {
                        JsonObject json = GSON.fromJson(new FileReader(path.toFile()), JsonObject.class);
                        if (json.has("type") && ACCEPTED_TYPES.contains(json.get("type").getAsString())) {
                            StageItemRestriction restriction = parseRestriction(json);
                            String id = path.getFileName().toString().replace(".json", "");
                            DATAPACK_ITEM_RESTRICTIONS.put(id, restriction);
                            LOGGER.info("Loaded item restriction: {}", id);
                        }
                    } catch (Exception e) {
                        LOGGER.error("Error loading item restriction from {}: {}", path, e.getMessage());
                    }
                });
                
            LOGGER.info(
                    "Loaded {} item restrictions ({} script)",
                    DATAPACK_ITEM_RESTRICTIONS.size() + SCRIPT_ITEM_RESTRICTIONS.size(),
                    SCRIPT_ITEM_RESTRICTIONS.size());
        } catch (IOException e) {
            LOGGER.error("Error loading item restrictions: {}", e.getMessage());
        }
        rebuildIndexes();
    }

    
    /**
     * Checks a container when opened by a player
     */
    public static void checkContainer(AbstractContainerMenu container, Player player) {
        if (!(player instanceof ServerPlayer) || player.level().isClientSide()) {
            return;
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        Level level = player.level();
        
        LOGGER.debug("Checking container for player {}: {}", player.getName().getString(), container.getClass().getName());
        
        if (!hasLoadedRestrictions()) {
            LOGGER.debug("No item restrictions loaded, skipping check");
            return;
        }
        
        for (Map.Entry<String, StageItemRestriction> entry : allRestrictionEntries()) {
            String restrictionId = entry.getKey();
            StageItemRestriction restriction = entry.getValue();
            
            for (StageItemRule rule : restriction.restrictions) {
                // Check stage conditions
                boolean stageConditionsMet = checkStageConditions(rule, serverPlayer, level);
                
                if (!stageConditionsMet) {
                    continue;
                }
                
                // Check if container is in whitelist/blacklist
                String containerClassName = container.getClass().getName();
                boolean isContainerAffected = isContainerAffected(rule, containerClassName);
                
                if (isContainerAffected) {
                    // Apply consequence to items
                    LOGGER.info("Applying consequence '{}' to items in container {} for player {}", 
                        rule.consequence, containerClassName, player.getName().getString());
                    applyItemConsequences(rule, serverPlayer, container);
                    
                    // Notify player about the restriction
                    switch (rule.consequence.toLowerCase()) {
                        case "drop":
                            serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                                "message.iska_utils.item_restriction.dropped"), true);
                            break;
                        case "delete":
                            serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                                "message.iska_utils.item_restriction.deleted"), true);
                            break;
                        case "block":
                        case "block_drop":
                        case "block_delete":
                            serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                                "message.iska_utils.item_restriction.blocked"), true);
                            break;
                    }
                }
            }
        }
    }
    
    /**
     * Checks if a container is affected by the rule
     */
    private static boolean isContainerAffected(StageItemRule rule, String containerClassName) {
        if (rule.containersWhitelist) {
            // If whitelist, container must be in the list
            return rule.containersList.contains(containerClassName);
        } else {
            // If blacklist, container must not be in the list
            return rule.containersList.isEmpty() || !rule.containersList.contains(containerClassName);
        }
    }
    
    /**
     * Checks stage conditions
     */
    private static boolean checkStageConditions(StageItemRule rule, ServerPlayer player, Level level) {
        if (rule.stagesLogic.equals("AND")) {
            // All conditions must be true
            for (StageCondition condition : rule.stages) {
                boolean hasStage = checkSingleStageCondition(condition, player, level);
                if (hasStage != condition.is) {
                    return false;
                }
            }
            return true;
        } else if (rule.stagesLogic.equals("OR")) {
            // At least one condition must be true
            for (StageCondition condition : rule.stages) {
                boolean hasStage = checkSingleStageCondition(condition, player, level);
                if (hasStage == condition.is) {
                    return true;
                }
            }
            return false;
        } else if (rule.stagesLogic.equals("DEF_OR")) {
            // Custom DEF_OR logic
            // Check conditions based on specific subconditions in "if"
            if (rule.ifConditions != null && !rule.ifConditions.isEmpty()) {
                for (StageItemIfRule ifRule : rule.ifConditions) {
                    if (checkIfRuleConditions(ifRule, rule, player, level)) {
                        return true;
                    }
                }
            }
            return false;
        } else if (rule.stagesLogic.equals("DEF_AND")) {
            // Custom DEF_AND logic
            // All conditions in "if" must be true
            if (rule.ifConditions != null && !rule.ifConditions.isEmpty()) {
                boolean allValid = true;
                for (StageItemIfRule ifRule : rule.ifConditions) {
                    if (!checkIfRuleConditions(ifRule, rule, player, level)) {
                        allValid = false;
                        break;
                    }
                }
                return allValid;
            }
            return false;
        }
        
        // Default: no conditions means always active
        return rule.stages.isEmpty();
    }
    
    /**
     * Checks a single stage condition
     */
    private static boolean checkSingleStageCondition(StageCondition condition, ServerPlayer player, Level level) {
        String type = condition.stageType == null || condition.stageType.isBlank()
                ? "player"
                : condition.stageType.trim().toLowerCase(java.util.Locale.ROOT);
        String stage = condition.stage == null ? "" : condition.stage.trim();
        if (stage.isEmpty()) {
            return false;
        }
        return switch (type) {
            case "world" -> StageRegistry.worldHasStage(level, stage);
            case "team" -> StageRegistry.playerTeamHasStage(player, stage);
            default -> StageRegistry.playerHasStage(player, stage);
        };
    }
    
    /**
     * Checks conditions of an if rule
     */
    private static boolean checkIfRuleConditions(StageItemIfRule ifRule, StageItemRule rule, ServerPlayer player, Level level) {
        boolean stageOk = true;
        if (!ifRule.conditions.isEmpty()) {
            List<StageCondition> allStages = rule.stages;
            for (int conditionIndex : ifRule.conditions) {
                if (conditionIndex < 0 || conditionIndex >= allStages.size()) {
                    LOGGER.warn("Invalid condition index: {} (max: {})", conditionIndex, allStages.size() - 1);
                    return false;
                }
                StageCondition condition = allStages.get(conditionIndex);
                boolean hasStage = checkSingleStageCondition(condition, player, level);
                if (hasStage != condition.is) {
                    stageOk = false;
                    break;
                }
            }
        }

        boolean modOk = ifRule.modConditions.isEmpty()
                || LoadModGate.checkModIndices(rule.mods, rule.modsLogic, ifRule.modConditions);
        return stageOk && modOk;
    }
    
    /**
     * Applies consequences to items
     */
    private static void applyItemConsequences(StageItemRule rule, ServerPlayer player, AbstractContainerMenu container) {
        List<Integer> slotsToAffect = new ArrayList<>();
        
        // Find all slots containing target items
        for (int i = 0; i < container.slots.size(); i++) {
            ItemStack stack = container.slots.get(i).getItem();
            if (!stack.isEmpty() && isItemAffected(stack.getItem(), rule.items, rule.exclude)) {
                slotsToAffect.add(i);
            }
        }
        
        // Apply consequence to all affected slots
        for (int slot : slotsToAffect) {
            ItemStack stack = container.slots.get(slot).getItem().copy();
            
            switch (rule.consequence.toLowerCase()) {
                case "drop":
                    // Drop item on the ground
                    player.drop(stack, false);
                    container.slots.get(slot).set(ItemStack.EMPTY);
                    break;
                    
                case "delete":
                    // Delete the item
                    container.slots.get(slot).set(ItemStack.EMPTY);
                    break;
                    
                case "block_drop":
                    // Block usage, drop if not in container context
                    if (!rule.otherCase.isEmpty()) {
                        player.drop(stack, false);
                        container.slots.get(slot).set(ItemStack.EMPTY);
                    }
                    break;
                    
                case "block_delete":
                    // Block usage, delete if not in container context
                    if (!rule.otherCase.isEmpty()) {
                        container.slots.get(slot).set(ItemStack.EMPTY);
                    }
                    break;
                    
                case "block":
                    // Just block usage (no item removal)
                    // This is handled elsewhere for non-container contexts
                    break;
                    
                default:
                    // Default does nothing
                    break;
            }
        }
        
        // Update container if any items were modified
        if (!slotsToAffect.isEmpty()) {
            container.broadcastChanges();
        }
    }
    
    /**
     * Returns true if the item matches any entry (id, #tag, @modid, or {@code regex:}).
     */
    private static boolean itemMatchesList(Item item, List<String> list) {
        return StageIdMatchers.matchesItem(item, list);
    }

    /**
     * Checks if an item is affected by the rule (matches items and is not in exclude).
     * Supports in both items and exclude: item ID, #tag, @modid, {@code regex:}.
     */
    private static boolean isItemAffected(Item item, List<String> itemsList, List<String> excludeList) {
        if (excludeList != null && !excludeList.isEmpty() && itemMatchesList(item, excludeList)) return false;
        return itemMatchesList(item, itemsList);
    }
    
    /**
     * Parses a restriction from a JSON object
     */
    private static StageItemRestriction parseRestriction(JsonObject json) {
        StageItemRestriction restriction = new StageItemRestriction();
        // overwritable ignored (obsolete)
        
        if (json.has("restrictions") && json.get("restrictions").isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray("restrictions")) {
                if (element.isJsonObject()) {
                    JsonObject ruleObj = element.getAsJsonObject();
                    if (!LoadModGate.shouldIncludeAtLoad(ruleObj, LOGGER, "stage_item_rule")) {
                        continue;
                    }
                    StageItemRule rule = new StageItemRule();
                    
                    // Parse stage logic
                    rule.stagesLogic = ruleObj.has("stages_logic") ? ruleObj.get("stages_logic").getAsString() : "AND";
                    if (ruleObj.has("priority") && ruleObj.get("priority").isJsonPrimitive()) {
                        rule.priority = ruleObj.get("priority").getAsInt();
                    }
                    rule.mods.addAll(LoadModGate.parseMods(ruleObj));
                    rule.modsLogic = LoadModGate.parseModsLogic(ruleObj);
                    
                    // Parse stage conditions
                    if (ruleObj.has("stages") && ruleObj.get("stages").isJsonArray()) {
                        for (JsonElement stageElement : ruleObj.getAsJsonArray("stages")) {
                            if (stageElement.isJsonObject()) {
                                JsonObject stageObj = stageElement.getAsJsonObject();
                                StageCondition condition = new StageCondition();
                                condition.stageType = stageObj.has("stage_type")
                                        ? stageObj.get("stage_type").getAsString().trim().toLowerCase(java.util.Locale.ROOT)
                                        : "player";
                                condition.stage = stageObj.has("stage") ? stageObj.get("stage").getAsString().trim() : "";
                                condition.is = stageObj.has("is") && stageObj.get("is").getAsBoolean();
                                rule.stages.add(condition);
                            }
                        }
                    }
                    
                    // Parse container whitelist
                    String containerWhitelistKey = "containers_whitelist";
                    if (ruleObj.has(containerWhitelistKey)) {
                        rule.containersWhitelist = ruleObj.get(containerWhitelistKey).getAsBoolean();
                    } else {
                        rule.containersWhitelist = true; // Default
                    }
                    
                    // Parse container list
                    if (ruleObj.has("containers_list") && ruleObj.get("containers_list").isJsonArray()) {
                        for (JsonElement containerElement : ruleObj.getAsJsonArray("containers_list")) {
                            if (containerElement.isJsonPrimitive()) {
                                String containerClass = containerElement.getAsString();
                                rule.containersList.add(containerClass);
                            }
                        }
                    }
                    
                    // Parse item list
                    if (ruleObj.has("items") && ruleObj.get("items").isJsonArray()) {
                        for (JsonElement itemElement : ruleObj.getAsJsonArray("items")) {
                            if (itemElement.isJsonPrimitive()) {
                                String itemId = itemElement.getAsString();
                                rule.items.add(itemId);
                            }
                        }
                    }
                    // Parse exclude list (optional, default empty)
                    if (ruleObj.has("exclude") && ruleObj.get("exclude").isJsonArray()) {
                        for (JsonElement exElement : ruleObj.getAsJsonArray("exclude")) {
                            if (exElement.isJsonPrimitive()) {
                                rule.exclude.add(exElement.getAsString());
                            }
                        }
                    }
                    
                    // Parse consequence
                    rule.consequence = ruleObj.has("consequence") ? ruleObj.get("consequence").getAsString() : "drop";
                    
                    // Parse "if" conditions for DEF_OR and DEF_AND logics
                    if (("DEF_OR".equals(rule.stagesLogic) || "DEF_AND".equals(rule.stagesLogic)) 
                            && ruleObj.has("if") && ruleObj.get("if").isJsonArray()) {
                        for (JsonElement ifElement : ruleObj.getAsJsonArray("if")) {
                            if (ifElement.isJsonObject()) {
                                JsonObject ifObj = ifElement.getAsJsonObject();
                                StageItemIfRule ifRule = new StageItemIfRule();
                                
                                // Parse condition indices
                                if (ifObj.has("conditions") && ifObj.get("conditions").isJsonArray()) {
                                    for (JsonElement condElement : ifObj.getAsJsonArray("conditions")) {
                                        if (condElement.isJsonPrimitive()) {
                                            int conditionIndex = condElement.getAsInt();
                                            ifRule.conditions.add(conditionIndex);
                                        }
                                    }
                                }

                                if (ifObj.has("mod_conditions") && ifObj.get("mod_conditions").isJsonArray()) {
                                    for (JsonElement condElement : ifObj.getAsJsonArray("mod_conditions")) {
                                        if (condElement.isJsonPrimitive()) {
                                            ifRule.modConditions.add(condElement.getAsInt());
                                        }
                                    }
                                }
                                
                                // Parse container list
                                if (ifObj.has("containers_list") && ifObj.get("containers_list").isJsonArray()) {
                                    for (JsonElement containerElement : ifObj.getAsJsonArray("containers_list")) {
                                        if (containerElement.isJsonPrimitive()) {
                                            String containerClass = containerElement.getAsString();
                                            ifRule.containersList.add(containerClass);
                                        }
                                    }
                                }
                                
                                // Parse container whitelist
                                String ifContainerWhitelistKey = "containers_whitelist";
                                if (ifObj.has(ifContainerWhitelistKey)) {
                                    ifRule.containersWhitelist = ifObj.get(ifContainerWhitelistKey).getAsBoolean();
                                } else {
                                    ifRule.containersWhitelist = true; // Default
                                }
                                
                                // Parse cases / other_case (merge; cases is preferred alias)
                                parseCasesInto(ifObj, ifRule.otherCase);
                                
                                // Parse item list
                                if (ifObj.has("items") && ifObj.get("items").isJsonArray()) {
                                    for (JsonElement itemElement : ifObj.getAsJsonArray("items")) {
                                        if (itemElement.isJsonPrimitive()) {
                                            String itemId = itemElement.getAsString();
                                            ifRule.items.add(itemId);
                                        }
                                    }
                                }
                                // Parse exclude list (optional)
                                if (ifObj.has("exclude") && ifObj.get("exclude").isJsonArray()) {
                                    for (JsonElement exElement : ifObj.getAsJsonArray("exclude")) {
                                        if (exElement.isJsonPrimitive()) {
                                            ifRule.exclude.add(exElement.getAsString());
                                        }
                                    }
                                }
                                
                                // Parse consequence
                                ifRule.consequence = ifObj.has("consequence") ? ifObj.get("consequence").getAsString() : rule.consequence;
                                expandOtherCaseAll(ifRule.otherCase);
                                
                                rule.ifConditions.add(ifRule);
                            }
                        }
                    }
                    
                    // Parse cases / other_case (merge; cases is preferred alias of other_case)
                    parseCasesInto(ruleObj, rule.otherCase);

                    // can_pickup defaults to true (legacy packs unchanged)
                    rule.canPickup = !ruleObj.has("can_pickup") || ruleObj.get("can_pickup").getAsBoolean();
                    // block_magnets defaults to false (magnet gating opt-in per rule)
                    rule.blockMagnets = ruleObj.has("block_magnets") && ruleObj.get("block_magnets").isJsonPrimitive()
                            && ruleObj.get("block_magnets").getAsBoolean();
                    // bundle_pickup: explicit value wins; default is dynamic (true when can_pickup is false)
                    rule.bundlePickupExplicit = ruleObj.has("bundle_pickup") && ruleObj.get("bundle_pickup").isJsonPrimitive()
                            ? java.util.Optional.of(ruleObj.get("bundle_pickup").getAsBoolean())
                            : java.util.Optional.empty();
                    // pickup_message: blank = silent (same model as stage_block break_message)
                    if (ruleObj.has("pickup_message") && ruleObj.get("pickup_message").isJsonPrimitive()) {
                        rule.pickupMessage = ruleObj.get("pickup_message").getAsString();
                    }
                    // Advanced dual form: string (legacy action bar) or object (color / channel / target).
                    rule.pickupMessageSpec = net.unfamily.iskalib.text.MessageSpec.parseFlexible(
                            ruleObj.get("pickup_message"), LOGGER, "stage_item pickup_message");
                    // inventory_ticks: omit or < 1 → default 30
                    if (ruleObj.has("inventory_ticks") && ruleObj.get("inventory_ticks").isJsonPrimitive()) {
                        rule.inventoryTicks = normalizeInventoryTicks(ruleObj.get("inventory_ticks").getAsInt());
                    }

                    // Custom tooltips (optional). Entries are lang keys or literal text.
                    if (ruleObj.has("tooltips") && ruleObj.get("tooltips").isJsonArray()) {
                        for (JsonElement tip : ruleObj.getAsJsonArray("tooltips")) {
                            if (tip.isJsonPrimitive()) {
                                rule.tooltips.add(tip.getAsString());
                            }
                        }
                    }
                    rule.hideDefaultTooltips = ruleObj.has("hide_default_tooltips")
                            && ruleObj.get("hide_default_tooltips").getAsBoolean();
                    // hide_item_name defaults to true (Unfamiliar Item) when omitted
                    rule.hideItemName = !ruleObj.has("hide_item_name")
                            || ruleObj.get("hide_item_name").getAsBoolean();
                    if (ruleObj.has("hidden_item_name") && ruleObj.get("hidden_item_name").isJsonPrimitive()) {
                        rule.hiddenItemName = ruleObj.get("hidden_item_name").getAsString();
                    }
                    // Advanced object form ({"text": ..., "color": ...}); channel/target ignored for names.
                    if (ruleObj.has("hidden_item_name") && ruleObj.get("hidden_item_name").isJsonObject()) {
                        rule.hiddenItemNameSpec = net.unfamily.iskalib.text.MessageSpec.parseFlexible(
                                ruleObj.get("hidden_item_name"), LOGGER, "stage_item hidden_item_name");
                    }
                    // Recipe-viewer presentation: overlay (default) | hardcore | hide
                    rule.recipeViewer = parseRecipeViewer(ruleObj);
                    expandOtherCaseAll(rule.otherCase);

                    restriction.restrictions.add(rule);
                }
            }
        }
        
        return restriction;
    }
    
    /**
     * True when an active rule lists {@code otherCaseType} for this stack (client + server).
     * No side effects — callers cancel interactions and may show a server-only message.
     */
    public static boolean isOtherCaseGated(Player player, Level level, ItemStack itemStack, String otherCaseType) {
        return getOtherCaseConsequence(player, level, itemStack, otherCaseType) != null;
    }

    /** Right-click / use gated by {@code cases: right_click}. Client + server safe. */
    public static boolean shouldBlockRightClick(Player player, ItemStack itemStack) {
        if (player == null || itemStack == null || itemStack.isEmpty()) {
            return false;
        }
        return isOtherCaseGated(player, player.level(), itemStack, "right_click");
    }

    /** Left-click / attack gated by {@code cases: left_click}. Client + server safe. */
    public static boolean shouldBlockLeftClick(Player player, ItemStack itemStack) {
        if (player == null || itemStack == null || itemStack.isEmpty()) {
            return false;
        }
        return isOtherCaseGated(player, player.level(), itemStack, "left_click");
    }

    /** Server-only action-bar when a click/use was blocked. */
    public static void notifyClickBlocked(Player player) {
        if (player instanceof ServerPlayer serverPlayer && !serverPlayer.level().isClientSide()) {
            serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.iska_utils.item_restriction.blocked"), true);
        }
    }

    /**
     * Checks if an item should be restricted in main hand
     * @return the consequence to apply, or null if no restriction
     */
    public static String checkMainHandRestriction(Player player, ItemStack itemStack) {
        if (!(player instanceof ServerPlayer) || player.level().isClientSide() || itemStack.isEmpty()) {
            return null;
        }
        return getOtherCaseConsequence(player, player.level(), itemStack, "main_hand");
    }

    /**
     * Checks if an item should be restricted in off hand
     * @return the consequence to apply, or null if no restriction
     */
    public static String checkOffHandRestriction(Player player, ItemStack itemStack) {
        if (!(player instanceof ServerPlayer) || player.level().isClientSide() || itemStack.isEmpty()) {
            return null;
        }
        return getOtherCaseConsequence(player, player.level(), itemStack, "off_hand");
    }

    /**
     * Gets the consequence for a case ({@code cases} / {@code other_case}).
     * Uses {@link #ruleAppliesForPlayer} so client cancel can mirror server gates (AND/OR).
     * DEF_* {@code if[]} branches are server-only.
     *
     * @return the consequence string or null if no restriction applies
     */
    public static String getOtherCaseConsequence(Player player, Level level, ItemStack itemStack, String otherCaseType) {
        if (player == null || level == null || itemStack == null || itemStack.isEmpty() || otherCaseType == null) {
            return null;
        }
        Item item = itemStack.getItem();

        for (StageItemRestriction restriction : allRestrictions()) {
            for (StageItemRule rule : restriction.restrictions) {
                if (rule.otherCase.contains(otherCaseType)
                        && ruleAppliesForPlayer(rule, player, level)
                        && isItemAffected(item, rule.items, rule.exclude)) {
                    return rule.consequence;
                }

                if (("DEF_OR".equals(rule.stagesLogic) || "DEF_AND".equals(rule.stagesLogic))
                        && rule.ifConditions != null
                        && !rule.ifConditions.isEmpty()
                        && player instanceof ServerPlayer serverPlayer) {
                    for (StageItemIfRule ifRule : rule.ifConditions) {
                        if (ifRule.otherCase.contains(otherCaseType)
                                && checkIfRuleConditions(ifRule, rule, serverPlayer, level)
                                && isItemAffected(item, ifRule.items, ifRule.exclude)) {
                            return ifRule.consequence;
                        }
                    }
                }
            }
        }

        return null;
    }
    
    /**
     * Applies a consequence to a player's hand item
     * @param hand The hand holding the item
     * @param consequence The consequence to apply
     * @return true if the item was affected, false otherwise
     */
    public static boolean applyHandConsequence(ServerPlayer player, InteractionHand hand, String consequence) {
        if (consequence == null) {
            return false;
        }
        
        ItemStack stack = player.getItemInHand(hand).copy();
        if (stack.isEmpty()) {
            return false;
        }
        
        switch (consequence.toLowerCase()) {
            case "drop":
            case "block_drop":
                player.drop(stack, false);
                player.setItemInHand(hand, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.iska_utils.item_restriction.dropped"), true);
                return true;
                
            case "delete":
            case "block_delete":
                player.setItemInHand(hand, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.iska_utils.item_restriction.deleted"), true);
                return true;
                
            case "block":
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.iska_utils.item_restriction.blocked"), true);
                return true;
                
            default:
                return false;
        }
    }
    

    /**
     * Returns loaded rules that reference the given item (id/tag/mod match), ignoring stage gates.
     * Used for client tooltips / indexing; enforcement still uses stage checks server-side.
     */
    public static List<StageItemRule> findRulesForItem(Item item) {
        List<StageItemRule> matched = new ArrayList<>();
        if (item == null || !hasLoadedRestrictions()) {
            return matched;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        java.util.IdentityHashMap<StageItemRule, Boolean> candidates = new java.util.IdentityHashMap<>();
        if (id != null) {
            List<StageItemRule> exact = BY_ITEM.get(id);
            if (exact != null) {
                for (StageItemRule rule : exact) {
                    candidates.put(rule, Boolean.TRUE);
                }
            }
        }
        for (StageItemRule rule : BROAD_RULES) {
            candidates.put(rule, Boolean.TRUE);
        }
        // Keep original load order so tooltips / overlapping RV rules stay identical.
        for (StageItemRule rule : ORDERED_RULES) {
            if (rule != null && candidates.containsKey(rule) && isItemAffected(item, rule.items, rule.exclude)) {
                matched.add(rule);
            }
        }
        return matched;
    }

    /**
     * Rules that currently apply for this player/level (stage gates evaluated).
     * Works for {@link ServerPlayer} and client {@link Player} when stages are synced.
     */
    public static List<StageItemRule> findActiveRules(Player player, Level level, Item item) {
        List<StageItemRule> active = new ArrayList<>();
        if (player == null || level == null || item == null) {
            return active;
        }
        for (StageItemRule rule : findRulesForItem(item)) {
            if (ruleAppliesForPlayer(rule, player, level)) {
                active.add(rule);
            }
        }
        RestrictionPriority.sortByPriorityDesc(active, r -> r.priority);
        return active;
    }

    /** Whether a rule's stage conditions currently match the player. */
    public static boolean ruleAppliesForPlayer(StageItemRule rule, Player player, Level level) {
        if (rule == null || player == null || level == null) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            return checkStageConditions(rule, serverPlayer, level);
        }
        // Client path: AND/OR only (DEF_* needs full server if-branches)
        if (rule.stages == null || rule.stages.isEmpty()) {
            return true;
        }
        boolean and = !"OR".equalsIgnoreCase(rule.stagesLogic);
        if (and) {
            for (StageCondition condition : rule.stages) {
                if (checkSingleStageConditionClient(condition, player, level) != condition.is) {
                    return false;
                }
            }
            return true;
        }
        for (StageCondition condition : rule.stages) {
            if (checkSingleStageConditionClient(condition, player, level) == condition.is) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkSingleStageConditionClient(StageCondition condition, Player player, Level level) {
        // Library static checks are server-only; use synced client cache for RV / tooltips.
        String type = condition.stageType == null || condition.stageType.isBlank()
                ? "player"
                : condition.stageType.trim().toLowerCase(java.util.Locale.ROOT);
        String stage = condition.stage == null ? "" : condition.stage.trim();
        return switch (type) {
            case "world" -> net.unfamily.anotherstages.client.ClientStageCache.hasWorldStage(stage);
            case "team" -> net.unfamily.anotherstages.client.ClientStageCache.hasTeamStage(stage);
            default -> net.unfamily.anotherstages.client.ClientStageCache.hasPlayerStage(stage);
        };
    }

    private static java.util.Collection<StageItemRestriction> allRestrictions() {
        if (SCRIPT_ITEM_RESTRICTIONS.isEmpty()) {
            return DATAPACK_ITEM_RESTRICTIONS.values();
        }
        if (DATAPACK_ITEM_RESTRICTIONS.isEmpty()) {
            return SCRIPT_ITEM_RESTRICTIONS.values();
        }
        java.util.ArrayList<StageItemRestriction> all =
                new java.util.ArrayList<>(DATAPACK_ITEM_RESTRICTIONS.size() + SCRIPT_ITEM_RESTRICTIONS.size());
        all.addAll(DATAPACK_ITEM_RESTRICTIONS.values());
        all.addAll(SCRIPT_ITEM_RESTRICTIONS.values());
        return all;
    }

    private static java.util.Set<Map.Entry<String, StageItemRestriction>> allRestrictionEntries() {
        java.util.LinkedHashMap<String, StageItemRestriction> merged =
                new java.util.LinkedHashMap<>(DATAPACK_ITEM_RESTRICTIONS);
        merged.putAll(SCRIPT_ITEM_RESTRICTIONS);
        return merged.entrySet();
    }

    public static void clearScriptRestrictions() {
        SCRIPT_ITEM_RESTRICTIONS.clear();
        rebuildIndexes();
    }

    public static void putScriptRestriction(String id, StageItemRestriction restriction) {
        if (id == null || id.isBlank() || restriction == null) {
            return;
        }
        SCRIPT_ITEM_RESTRICTIONS.put(id, restriction);
        rebuildIndexes();
        if (net.unfamily.anotherstages.config.AsConfig.loggingEnabled()) {
            LOGGER.info("Committed script item restriction: {}", id);
        }
    }

    /** Bumps when item restriction indexes rebuild (client RV cache / JEI fingerprint). */
    public static int itemRuleRevision() {
        return ITEM_RULE_REVISION;
    }

    public static boolean hasHideItemRules() {
        return ANY_HIDE_ITEM_RULES;
    }

    /**
     * Items that can possibly be JEI-hidden. Regex hide rules still need a full registry walk.
     */
    public static boolean hideItemsNeedFullRegistryScan() {
        return HIDE_ITEMS_NEED_FULL_SCAN;
    }

    /** Expand exact / tag / mod hide matchers into candidate items (excludes still applied later). */
    public static void collectHideCandidateItems(java.util.Set<Item> out) {
        if (out == null || !ANY_HIDE_ITEM_RULES) {
            return;
        }
        for (StageItemRule rule : ORDERED_RULES) {
            if (rule == null || !"hide".equals(rvMode(rule))) {
                continue;
            }
            expandItemMatchers(rule.items, out);
        }
    }

    private static void expandItemMatchers(List<String> matchers, java.util.Set<Item> out) {
        if (matchers == null) {
            return;
        }
        for (String entry : matchers) {
            if (entry == null || entry.isEmpty() || StageIdMatchers.hasRegexPrefix(entry)) {
                continue;
            }
            if (entry.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(entry.substring(1));
                if (tagId == null) {
                    continue;
                }
                for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.create(tagId))) {
                    out.add(holder.value());
                }
            } else if (entry.startsWith("@")) {
                String mod = entry.substring(1).trim();
                if (mod.isEmpty()) {
                    continue;
                }
                for (Item item : BuiltInRegistries.ITEM) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                    if (itemId != null && mod.equals(itemId.getNamespace())) {
                        out.add(item);
                    }
                }
            } else {
                ResourceLocation itemId = ResourceLocation.tryParse(entry);
                if (itemId == null) {
                    continue;
                }
                BuiltInRegistries.ITEM.getOptional(itemId).ifPresent(out::add);
            }
        }
    }

    private static void rebuildIndexes() {
        BY_ITEM.clear();
        BROAD_RULES.clear();
        ORDERED_RULES.clear();
        INVENTORY_RULES.clear();
        ANY_HIDE_ITEM_RULES = false;
        HIDE_ITEMS_NEED_FULL_SCAN = false;
        for (StageItemRestriction restriction : allRestrictions()) {
            if (restriction == null || restriction.restrictions == null) {
                continue;
            }
            for (StageItemRule rule : restriction.restrictions) {
                if (rule == null) {
                    continue;
                }
                ORDERED_RULES.add(rule);
                indexRule(rule);
                if (ruleNeedsInventorySweep(rule)) {
                    INVENTORY_RULES.add(rule);
                }
                if ("hide".equals(rvMode(rule))) {
                    ANY_HIDE_ITEM_RULES = true;
                    if (StageIdMatchers.listHasRegex(rule.items) || StageIdMatchers.listHasRegex(rule.exclude)) {
                        HIDE_ITEMS_NEED_FULL_SCAN = true;
                    }
                }
            }
        }
        ITEM_RULE_REVISION++;
    }

    private static void indexRule(StageItemRule rule) {
        boolean broad = false;
        boolean exact = false;
        for (String id : rule.items) {
            if (id == null || id.isEmpty()) {
                continue;
            }
            if (id.startsWith("#") || id.startsWith("@") || StageIdMatchers.hasRegexPrefix(id)) {
                broad = true;
                continue;
            }
            ResourceLocation itemId = ResourceLocation.tryParse(id);
            if (itemId != null) {
                BY_ITEM.computeIfAbsent(itemId, k -> new ArrayList<>()).add(rule);
                exact = true;
            }
        }
        if (broad || (!exact && rule.items != null && !rule.items.isEmpty())) {
            BROAD_RULES.add(rule);
        }
    }

    static boolean ruleNeedsInventorySweep(StageItemRule rule) {
        if (rule == null) {
            return false;
        }
        if (casesNeedInventorySweep(rule.otherCase)) {
            return true;
        }
        if (("DEF_OR".equals(rule.stagesLogic) || "DEF_AND".equals(rule.stagesLogic))
                && rule.ifConditions != null) {
            for (StageItemIfRule ifRule : rule.ifConditions) {
                if (ifRule != null && casesNeedInventorySweep(ifRule.otherCase)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean casesNeedInventorySweep(List<String> cases) {
        return cases != null
                && (cases.contains(CASE_INVENTORY) || cases.contains(CASE_ARMOR) || cases.contains(CASE_CURIO));
    }

    public static boolean hasRestrictionId(String id) {
        return SCRIPT_ITEM_RESTRICTIONS.containsKey(id) || DATAPACK_ITEM_RESTRICTIONS.containsKey(id);
    }

    /** Legacy click/hand cases expanded by {@code "all"}. Does not include {@code inventory}. */
    public static final String[] ALL_OTHER_CASES = {"right_click", "left_click", "main_hand", "off_hand"};

    public static final String CASE_INVENTORY = "inventory";
    public static final String CASE_ARMOR = "case_armor";
    public static final String CASE_CURIO = "case_curio";

    /**
     * Expands {@code "all"} to the four legacy click/hand cases.
     * Preserves {@code inventory} if it was listed alongside {@code all}.
     */
    public static void expandOtherCaseAll(List<String> otherCase) {
        if (otherCase == null || otherCase.isEmpty()) {
            return;
        }
        boolean hasAll = false;
        boolean keepInventory = false;
        boolean keepArmor = false;
        boolean keepCurio = false;
        for (String s : otherCase) {
            if ("all".equalsIgnoreCase(s)) {
                hasAll = true;
            }
            if (CASE_INVENTORY.equalsIgnoreCase(s)) {
                keepInventory = true;
            }
            if (CASE_ARMOR.equalsIgnoreCase(s)) {
                keepArmor = true;
            }
            if (CASE_CURIO.equalsIgnoreCase(s)) {
                keepCurio = true;
            }
        }
        if (!hasAll) {
            return;
        }
        otherCase.clear();
        for (String s : ALL_OTHER_CASES) {
            otherCase.add(s);
        }
        if (keepInventory) {
            otherCase.add(CASE_INVENTORY);
        }
        if (keepArmor) {
            otherCase.add(CASE_ARMOR);
        }
        if (keepCurio) {
            otherCase.add(CASE_CURIO);
        }
    }

    /** Merge JSON {@code cases} and legacy {@code other_case} into {@code target} (union, no dupes). */
    public static void parseCasesInto(JsonObject obj, List<String> target) {
        if (obj == null || target == null) {
            return;
        }
        appendCaseArray(obj, "cases", target);
        appendCaseArray(obj, "other_case", target);
    }

    private static void appendCaseArray(JsonObject obj, String key, List<String> target) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return;
        }
        for (JsonElement el : obj.getAsJsonArray(key)) {
            if (!el.isJsonPrimitive()) {
                continue;
            }
            String value = el.getAsString();
            if (value != null && !value.isBlank() && !target.contains(value)) {
                target.add(value);
            }
        }
    }

    public static final int DEFAULT_INVENTORY_TICKS = 30;
    /** Lang key used when {@code .pickupMessage(true)} opts into default feedback. */
    public static final String DEFAULT_PICKUP_MESSAGE = "message.another_stages.item_pickup_blocked";

    public static int normalizeInventoryTicks(int ticks) {
        return ticks < 1 ? DEFAULT_INVENTORY_TICKS : ticks;
    }

    /**
     * {@code true} unless an active stage_item rule sets {@code can_pickup: false} for this item.
     */
    public static boolean allowsPickup(Player player, Level level, Item item) {
        return findPickupBlockingRule(player, level, item) == null;
    }

    /**
     * First active rule that denies pickup for this item, or {@code null} if pickup is allowed.
     */
    @Nullable
    public static StageItemRule findPickupBlockingRule(Player player, Level level, Item item) {
        if (item == null || player == null || level == null) {
            return null;
        }
        for (StageItemRule rule : findActiveRules(player, level, item)) {
            if (!rule.canPickup) {
                return rule;
            }
        }
        return null;
    }

    /**
     * First active rule that denies magnet attraction for this item, or {@code null} when
     * magnets may attract it. Only rules with {@code block_magnets: true} match here.
     */
    @Nullable
    public static StageItemRule findMagnetBlockingRule(Player player, Level level, Item item) {
        if (item == null || player == null || level == null) {
            return null;
        }
        for (StageItemRule rule : findActiveRules(player, level, item)) {
            if (rule.blockMagnets) {
                return rule;
            }
        }
        return null;
    }

    /**
     * Resolved pickup feedback, or {@code null} when silent.
     * Component (Kube Text) wins; blank string = off; otherwise lang key / literal.
     */
    @Nullable
    public static Component resolvePickupMessage(StageItemRule rule) {
        if (rule == null) {
            return null;
        }
        if (rule.pickupMessageSpec != null) {
            return rule.pickupMessageSpec.resolveComponent();
        }
        if (rule.pickupMessageComponent != null) {
            return rule.pickupMessageComponent;
        }
        if (rule.pickupMessage == null || rule.pickupMessage.isBlank()) {
            return null;
        }
        return StageBlockHandler.resolveText(rule.pickupMessage);
    }

    /**
     * Advanced pickup feedback (color / channel / target), or {@code null} when the rule
     * has no MessageSpec (callers fall back to {@link #resolvePickupMessage}).
     */
    @Nullable
    public static net.unfamily.iskalib.text.MessageSpec resolvePickupMessageSpec(@Nullable StageItemRule rule) {
        return rule == null ? null : rule.pickupMessageSpec;
    }

    /**
     * Applies {@code cases: ["inventory"]} consequences to the player's own inventory
     * (items + armor + offhand). Throttle is per-rule via {@link StageItemRule#inventoryTicks}.
     * Does not touch open container/chest slots.
     * Also sweeps {@code case_armor} (the 4 armor slots) and {@code case_curio} (all Curios
     * slots — silent no-op when Curios is absent). Both are explicit opt-ins, never part of
     * {@code "all"}. With {@code bundle_pickup} and an equipped stage bundle, drop/delete
     * consequences park the item in the bundle instead.
     */
    public static void applyInventoryCases(ServerPlayer player) {
        if (player == null || player.level().isClientSide() || !hasLoadedRestrictions()) {
            return;
        }
        Level level = player.level();
        int tick = player.tickCount;
        var inv = player.getInventory();

        for (StageItemRule rule : INVENTORY_RULES) {
            int interval = normalizeInventoryTicks(rule.inventoryTicks);
            if (tick % interval != 0) {
                continue;
            }

            if (rule.otherCase.contains(CASE_INVENTORY)
                    && checkStageConditions(rule, player, level)) {
                applyInventoryForMatchers(player, inv, rule.items, rule.exclude, rule.consequence, rule.bundlePickup());
            }

            if (rule.otherCase.contains(CASE_ARMOR)
                    && checkStageConditions(rule, player, level)) {
                applyArmorForMatchers(player, rule.items, rule.exclude, rule.consequence, rule.bundlePickup());
            }

            if (rule.otherCase.contains(CASE_CURIO)
                    && checkStageConditions(rule, player, level)) {
                applyCurioForMatchers(player, rule.items, rule.exclude, rule.consequence, rule.bundlePickup());
            }

            if (("DEF_OR".equals(rule.stagesLogic) || "DEF_AND".equals(rule.stagesLogic))
                    && rule.ifConditions != null && !rule.ifConditions.isEmpty()) {
                for (StageItemIfRule ifRule : rule.ifConditions) {
                    if (!ifRule.otherCase.contains(CASE_INVENTORY)
                            && !ifRule.otherCase.contains(CASE_ARMOR)
                            && !ifRule.otherCase.contains(CASE_CURIO)) {
                        continue;
                    }
                    if (!checkIfRuleConditions(ifRule, rule, player, level)) {
                        continue;
                    }
                    if (ifRule.otherCase.contains(CASE_INVENTORY)) {
                        applyInventoryForMatchers(player, inv, ifRule.items, ifRule.exclude, ifRule.consequence, rule.bundlePickup());
                    }
                    if (ifRule.otherCase.contains(CASE_ARMOR)) {
                        applyArmorForMatchers(player, ifRule.items, ifRule.exclude, ifRule.consequence, rule.bundlePickup());
                    }
                    if (ifRule.otherCase.contains(CASE_CURIO)) {
                        applyCurioForMatchers(player, ifRule.items, ifRule.exclude, ifRule.consequence, rule.bundlePickup());
                    }
                }
            }
        }
    }

    /** Sweeps the 4 armor slots ({@link net.minecraft.world.entity.player.Inventory#armor}). */
    private static void applyArmorForMatchers(
            ServerPlayer player,
            List<String> items,
            List<String> exclude,
            String consequence,
            boolean bundlePickup) {
        if (consequence == null || consequence.isBlank()) {
            return;
        }
        var inv = player.getInventory();
        int size = inv.armor.size();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.armor.get(i);
            if (stack.isEmpty() || !isItemAffected(stack.getItem(), items, exclude)) {
                continue;
            }
            applyEquippedSlotConsequence(player, inv.armor, i, consequence, bundlePickup);
        }
    }

    /** Sweeps all Curios slots; silent no-op when Curios is not installed. */
    private static void applyCurioForMatchers(
            ServerPlayer player,
            List<String> items,
            List<String> exclude,
            String consequence,
            boolean bundlePickup) {
        if (consequence == null || consequence.isBlank()) {
            return;
        }
        net.unfamily.anotherstages.item.curio.AsCurios.forEachSlot(player, (stack, clear) -> {
            if (!isItemAffected(stack.getItem(), items, exclude)) {
                return;
            }
            if (stack.getItem() instanceof net.unfamily.anotherstages.item.curio.StageBundleItem) {
                return; // never eject the bundle itself
            }
            applyCurioSlotConsequence(player, stack.copy(), clear, consequence, bundlePickup);
        });
    }

    /** Applies a consequence to one equipped armor slot (with bundle redirect). */
    private static boolean applyEquippedSlotConsequence(
            ServerPlayer player,
            net.minecraft.core.NonNullList<ItemStack> armorList,
            int slot,
            String consequence,
            boolean bundlePickup) {
        ItemStack stack = armorList.get(slot).copy();
        if (stack.isEmpty()) {
            return false;
        }
        if (bundlePickup && redirectIntoEquippedBundle(player, stack)) {
            armorList.set(slot, ItemStack.EMPTY);
            return true;
        }
        switch (consequence.toLowerCase()) {
            case "drop":
            case "block_drop":
                player.drop(stack, false);
                armorList.set(slot, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.dropped"), true);
                return true;
            case "delete":
            case "block_delete":
                armorList.set(slot, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.deleted"), true);
                return true;
            case "block":
                return false;
            default:
                return false;
        }
    }

    /** Applies a consequence to one Curios slot (with bundle redirect). */
    private static boolean applyCurioSlotConsequence(
            ServerPlayer player,
            ItemStack stack,
            Runnable clearSlot,
            String consequence,
            boolean bundlePickup) {
        if (stack.isEmpty()) {
            return false;
        }
        if (bundlePickup && redirectIntoEquippedBundle(player, stack)) {
            clearSlot.run();
            return true;
        }
        switch (consequence.toLowerCase()) {
            case "drop":
            case "block_drop":
                player.drop(stack, false);
                clearSlot.run();
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.dropped"), true);
                return true;
            case "delete":
            case "block_delete":
                clearSlot.run();
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.deleted"), true);
                return true;
            case "block":
                return false;
            default:
                return false;
        }
    }

    /** Shared bundle redirect for drop/delete consequences. True when fully parked. */
    private static boolean redirectIntoEquippedBundle(ServerPlayer player, ItemStack stack) {
        if (!net.unfamily.anotherstages.config.AsConfig.itemBundleEnabled()) {
            return false;
        }
        ItemStack remainder = net.unfamily.anotherstages.item.curio.StageBundleItem
                .insertIntoEquippedBundle(player, stack);
        if (!remainder.isEmpty()) {
            return false;
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                "message.another_stages.bundle_redirect"), true);
        return true;
    }

    private static void applyInventoryForMatchers(
            ServerPlayer player,
            net.minecraft.world.entity.player.Inventory inv,
            List<String> items,
            List<String> exclude,
            String consequence,
            boolean bundlePickup) {
        if (consequence == null || consequence.isBlank()) {
            return;
        }
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!isItemAffected(stack.getItem(), items, exclude)) {
                continue;
            }
            applyInventorySlotConsequence(player, i, consequence, bundlePickup);
        }
    }

    private static boolean applyInventorySlotConsequence(ServerPlayer player, int slot, String consequence, boolean bundlePickup) {
        var inv = player.getInventory();
        ItemStack stack = inv.getItem(slot).copy();
        if (stack.isEmpty()) {
            return false;
        }
        // Bundle redirect: only when this rule's bundle_pickup resolves true.
        if (bundlePickup && redirectIntoEquippedBundle(player, stack)) {
            inv.setItem(slot, ItemStack.EMPTY);
            return true;
        }
        switch (consequence.toLowerCase()) {
            case "drop":
            case "block_drop":
                player.drop(stack, false);
                inv.setItem(slot, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.dropped"), true);
                return true;
            case "delete":
            case "block_delete":
                inv.setItem(slot, ItemStack.EMPTY);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "message.iska_utils.item_restriction.deleted"), true);
                return true;
            case "block":
                // Inventory case: block alone does not eject; packdevs should use drop/delete.
                return false;
            default:
                return false;
        }
    }

    private static String parseRecipeViewer(JsonObject ruleObj) {
        if (ruleObj.has("recipe_viewer") && ruleObj.get("recipe_viewer").isJsonPrimitive()) {
            return ruleObj.get("recipe_viewer").getAsString().trim().toLowerCase();
        }
        return "overlay";
    }

    public static boolean hasLoadedRestrictions() {
        return !DATAPACK_ITEM_RESTRICTIONS.isEmpty() || !SCRIPT_ITEM_RESTRICTIONS.isEmpty();
    }

    /** Normalized RV mode for a rule ({@code overlay}, {@code hardcore}, {@code hide}). */
    public static String rvMode(StageItemRule rule) {
        if (rule == null || rule.recipeViewer == null || rule.recipeViewer.isBlank()) {
            return "overlay";
        }
        return switch (rule.recipeViewer.toLowerCase()) {
            case "hide" -> "hide";
            case "hardcore" -> "hardcore";
            default -> "overlay";
        };
    }

    // Classes to represent JSON structures
    
    /**
     * Represents a complete item restriction
     */
    public static class StageItemRestriction {
        public List<StageItemRule> restrictions = new ArrayList<>();
    }
    
    /**
     * Represents a restriction rule
     */
    public static class StageItemRule {
        public String stagesLogic = "AND";
        public List<StageCondition> stages = new ArrayList<>();
        /**
         * When several rules match the same item, higher {@code priority} wins for exclusive
         * presentation (viewer mode / hidden name). Default {@code 0}. Ties keep load order.
         * Some item effects (cases, consequences) may still stack across active rules.
         */
        public int priority = 0;
        public List<LoadModCondition> mods = new ArrayList<>();
        public StagesLogic modsLogic = StagesLogic.DEF_AND;
        public boolean containersWhitelist = true;
        public List<String> containersList = new ArrayList<>();
        public List<String> items = new ArrayList<>();
        /** Exempt items: same format as items (id, #tag, @modid). Default empty. */
        public List<String> exclude = new ArrayList<>();
        public String consequence = "drop";
        public List<StageItemIfRule> ifConditions = new ArrayList<>();
        /**
         * Interaction / inventory cases ({@code cases} JSON alias of legacy {@code other_case}).
         * Values: right_click, left_click, main_hand, off_hand, inventory; {@code all} expands to the four click/hand cases only.
         */
        public List<String> otherCase = new ArrayList<>();
        /**
         * When false, the player cannot pick up matching ItemEntities while this rule is active.
         * Default true (legacy packs unchanged).
         */
        public boolean canPickup = true;
        /**
         * When true, magnet-style attraction is denied for matching ItemEntities while this
         * rule is active for the holder player: magnet items/effects must not attract,
         * teleport or vacuum them (Simple Magnets, Sophisticated Magnet Upgrade, Ender IO
         * Electromagnet, Draconic Magnet, Artifacts magnetism, AdvancedAE magnet card,
         * Ars Elemental Linger Magnet). Vanilla walk-over pickup is NOT affected here
         * (that is {@link #canPickup}). Default false.
         */
        public boolean blockMagnets = false;
        /**
         * Explicit {@code bundle_pickup} override (JSON {@code bundle_pickup} / Kube
         * {@code .bundlePickup(...)}). Empty = dynamic default: {@code true} when
         * {@link #canPickup} is false (the bundle collects instead of cancelling),
         * otherwise {@code false}.
         */
        public java.util.Optional<Boolean> bundlePickupExplicit = java.util.Optional.empty();

        /** Resolved {@code bundle_pickup} value (explicit override or dynamic default). */
        public boolean bundlePickup() {
            return bundlePickupExplicit.orElseGet(() -> !canPickup);
        }
        /**
         * Pickup deny action-bar text: lang key (dotted, no spaces) or literal.
         * Default blank = silent; use {@link StageItemHandler#DEFAULT_PICKUP_MESSAGE} via {@code .pickupMessage(true)}.
         */
        public String pickupMessage = "";
        /** Kube {@code Text}/{@code Component} pickup message; wins over {@link #pickupMessage} when set. */
        public Component pickupMessageComponent = null;
        /**
         * Advanced pickup message (Library {@link net.unfamily.iskalib.text.MessageSpec}): color /
         * channel (chat, action_bar, title) / target selector. Wins over string and plain Component.
         * Since AS 1.1.0.0.0 (Library 1.16.0.0.0+); legacy string form unchanged.
         */
        public net.unfamily.iskalib.text.MessageSpec pickupMessageSpec = null;
        /**
         * How often {@code inventory} case scans this player's inventory (server ticks).
         * Default {@link StageItemHandler#DEFAULT_INVENTORY_TICKS}; values {@code < 1} normalize to default.
         */
        public int inventoryTicks = DEFAULT_INVENTORY_TICKS;
        /** Optional custom tooltip lines (lang key or literal). Empty if omitted. */
        public List<String> tooltips = new ArrayList<>();
        /** When true, default item tooltips are cleared before custom ones are added. */
        public boolean hideDefaultTooltips = false;
        /**
         * When true (default), replace the display name with Unfamiliar Item / Fish (or
         * {@link #hiddenItemName} / {@link #hiddenItemNameComponent}) while the rule is active
         * and {@code recipe_viewer} is overlay or hardcore.
         */
        public boolean hideItemName = true;
        /**
         * Optional custom hidden display name (lang key or literal), same rules as tooltip strings.
         * Used when {@link #hideItemName} is true; empty = default Unfamiliar Item/Fish.
         */
        public String hiddenItemName = "";
        /** KubeJS Component override for the hidden display name (takes priority over the string). */
        public net.minecraft.network.chat.Component hiddenItemNameComponent = null;
        /**
         * Advanced hidden display name (Library {@link net.unfamily.iskalib.text.MessageSpec}):
         * text + color used for presentation; channel / target ignored. Kube builder form.
         */
        public net.unfamily.iskalib.text.MessageSpec hiddenItemNameSpec = null;
        /**
         * Recipe-viewer / client presentation when this rule is active:
         * {@code overlay} (default), {@code hardcore}, {@code hide}.
         */
        public String recipeViewer = "overlay";
        /** KubeJS Component tooltips (in addition to string tooltips). */
        public java.util.List<net.minecraft.network.chat.Component> componentTooltips = new java.util.ArrayList<>();
    }
    
    /**
     * Represents an if condition for DEF_OR logic
     */
    public static class StageItemIfRule {
        public List<Integer> conditions = new ArrayList<>();
        public List<Integer> modConditions = new ArrayList<>();
        public List<String> containersList = new ArrayList<>();
        public List<String> items = new ArrayList<>();
        /** Exempt items: same format as items. Default empty. */
        public List<String> exclude = new ArrayList<>();
        public String consequence = "drop";
        public boolean containersWhitelist = true;
        public List<String> otherCase = new ArrayList<>();
    }
    
    /**
     * Represents a stage condition
     */
    public static class StageCondition {
        public String stageType = "player";
        public String stage = "";
        /** Lock while stage is missing when false (default); lock while present when true. */
        public boolean is = false;
    }
} 
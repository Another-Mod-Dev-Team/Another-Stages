package net.unfamily.anotherstages.dimension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.StageCondition;
import net.unfamily.anotherstages.restriction.RestrictionPriority;
import net.unfamily.iskalib.load.LoadFilesystemBootstrap;
import net.unfamily.iskalib.load.LoadJson;
import net.unfamily.iskalib.load.LoadModGate;
import net.unfamily.iskalib.stage.StageRegistry;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads {@code another_stages:stage_dimension} rules and evaluates dimension locks.
 */
public final class StageDimensionHandler {
    public static final String TYPE = "another_stages:stage_dimension";
    private static final Set<String> ACCEPTED_TYPES = Set.of(TYPE);
    private static final Logger LOGGER = LoggerFactory.getLogger(StageDimensionHandler.class);

    private static final List<StageDimensionRule> DATAPACK_RULES = new ArrayList<>();
    private static final Map<String, StageDimensionRule> SCRIPT_RULES = new HashMap<>();

    private StageDimensionHandler() {}

    private static Map<ResourceLocation, JsonElement> collectMerged(@Nullable ResourceManager resourceManagerOrNull) {
        Map<ResourceLocation, JsonElement> merged = new java.util.LinkedHashMap<>();
        if (resourceManagerOrNull != null) {
            merged.putAll(LoadJson.collectMergedJsonForTypes(resourceManagerOrNull, ACCEPTED_TYPES));
        }
        merged.putAll(LoadJson.collectFromModJar("another_stages", "another_stages", "another_stages_dimensions"));
        int external = LoadFilesystemBootstrap.mergeIntoForTypes(merged, ACCEPTED_TYPES);
        if (external > 0) {
            LOGGER.info("Dimension stage: merged {} file(s) from configured datapack paths", external);
        }
        return merged;
    }

    public static void loadAll(@Nullable ResourceManager resourceManagerOrNull) {
        DATAPACK_RULES.clear();
        try {
            Map<ResourceLocation, JsonElement> merged = collectMerged(resourceManagerOrNull);
            for (var e : LoadJson.orderedEntries(merged)) {
                if (!e.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject json = e.getValue().getAsJsonObject();
                if (!json.has("type") || !ACCEPTED_TYPES.contains(json.get("type").getAsString())) {
                    continue;
                }
                if (!json.has("restrictions") || !json.get("restrictions").isJsonArray()) {
                    continue;
                }
                int index = 0;
                for (JsonElement el : json.getAsJsonArray("restrictions")) {
                    if (!el.isJsonObject()) {
                        continue;
                    }
                    JsonObject ruleObj = el.getAsJsonObject();
                    if (!LoadModGate.shouldIncludeAtLoad(ruleObj, LOGGER, "stage_dimension_rule")) {
                        continue;
                    }
                    StageDimensionRule rule = parseRule(ruleObj);
                    if (rule.id == null || rule.id.isBlank()) {
                        rule.id = e.getKey() + "#" + index;
                    }
                    DATAPACK_RULES.add(rule);
                    index++;
                }
            }
            LOGGER.info("Loaded {} stage dimension rules ({} script)", ruleCount(), SCRIPT_RULES.size());
        } catch (Exception e) {
            LOGGER.error("Error loading stage dimension rules: {}", e.getMessage());
        }
    }

    public static void clearScriptRules() {
        SCRIPT_RULES.clear();
    }

    public static void putScriptRule(String id, StageDimensionRule rule) {
        if (id == null || id.isBlank() || rule == null) {
            return;
        }
        rule.id = id;
        SCRIPT_RULES.put(id, rule);
    }

    public static boolean hasRuleId(String id) {
        return SCRIPT_RULES.containsKey(id);
    }

    public static boolean hasLoadedRules() {
        return ruleCount() > 0;
    }

    private static int ruleCount() {
        return DATAPACK_RULES.size() + SCRIPT_RULES.size();
    }

    private static Iterable<StageDimensionRule> allRules() {
        if (SCRIPT_RULES.isEmpty()) {
            return DATAPACK_RULES;
        }
        ArrayList<StageDimensionRule> all = new ArrayList<>(ruleCount());
        all.addAll(DATAPACK_RULES);
        all.addAll(SCRIPT_RULES.values());
        return all;
    }

    public static Set<String> collectReferencedStages() {
        return collectReferencedStages(null);
    }

    public static Set<String> collectReferencedStages(@Nullable String stageType) {
        String want = stageType == null || stageType.isBlank()
                ? null
                : stageType.trim().toLowerCase(java.util.Locale.ROOT);
        if ("team_player".equals(want)) {
            want = "team";
        }
        Set<String> stages = new HashSet<>();
        for (StageDimensionRule rule : allRules()) {
            for (StageCondition c : rule.stages) {
                if (c.stage == null || c.stage.isBlank()) {
                    continue;
                }
                String type = c.stageType == null || c.stageType.isBlank()
                        ? "player"
                        : c.stageType.trim().toLowerCase(java.util.Locale.ROOT);
                if ("team_player".equals(type)) {
                    type = "team";
                }
                if (want != null && !want.equals(type)) {
                    continue;
                }
                stages.add(c.stage.trim());
            }
        }
        return stages;
    }

    private static StageDimensionRule parseRule(JsonObject ruleObj) {
        StageDimensionRule rule = new StageDimensionRule();
        rule.id = ruleObj.has("id") ? ruleObj.get("id").getAsString() : "";
        rule.stagesLogic = ruleObj.has("stages_logic") ? ruleObj.get("stages_logic").getAsString() : "AND";
        if (ruleObj.has("priority") && ruleObj.get("priority").isJsonPrimitive()) {
            rule.priority = ruleObj.get("priority").getAsInt();
        }
        if (ruleObj.has("stages") && ruleObj.get("stages").isJsonArray()) {
            for (JsonElement stageElement : ruleObj.getAsJsonArray("stages")) {
                if (!stageElement.isJsonObject()) {
                    continue;
                }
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
        readStringList(ruleObj, "dimensions", rule.dimensions);
        readStringList(ruleObj, "dimension", rule.dimensions);
        if (ruleObj.has("message") && ruleObj.get("message").isJsonPrimitive()) {
            rule.message = ruleObj.get("message").getAsString();
        }
        // Advanced dual form: string (legacy action bar) or object (color / channel / target).
        if (ruleObj.has("message")) {
            rule.messageSpec = net.unfamily.iskalib.text.MessageSpec.parseFlexible(
                    ruleObj.get("message"), LOGGER, "stage_dimension " + rule.id);
        }
        if (ruleObj.has("fallback") && ruleObj.get("fallback").isJsonPrimitive()) {
            rule.fallback = ruleObj.get("fallback").getAsString().trim();
        }
        return rule;
    }

    private static void readStringList(JsonObject obj, String key, List<String> out) {
        if (!obj.has(key)) {
            return;
        }
        JsonElement el = obj.get(key);
        if (el.isJsonArray()) {
            for (JsonElement e : el.getAsJsonArray()) {
                if (e.isJsonPrimitive()) {
                    out.add(e.getAsString());
                }
            }
        } else if (el.isJsonPrimitive()) {
            out.add(el.getAsString());
        }
    }

    /**
     * Highest-priority active lock for {@code dimensionId}, or {@code null} when unlocked.
     * Empty {@code dimensions} ignores the rule. Any matching active rule locks.
     */
    @Nullable
    public static StageDimensionRule findLock(ServerPlayer player, String dimensionId) {
        if (player == null || dimensionId == null || dimensionId.isBlank() || ruleCount() == 0) {
            return null;
        }
        List<StageDimensionRule> active = new ArrayList<>();
        for (StageDimensionRule rule : allRules()) {
            if (rule.dimensions.isEmpty()) {
                continue;
            }
            if (!matchesDimension(rule, dimensionId)) {
                continue;
            }
            if (ruleApplies(rule, player, player.level())) {
                active.add(rule);
            }
        }
        return RestrictionPriority.pickHighest(active, r -> r.priority);
    }

    public static boolean isLocked(ServerPlayer player, String dimensionId) {
        return findLock(player, dimensionId) != null;
    }

    /**
     * Declared {@code fallback} for {@code dimensionId}.
     * Stage eject: the locking rule (highest priority) supplies the fallback.
     * Script helper with no active lock: highest-priority rule that lists the
     * dimension and has a non-blank fallback.
     */
    public static String findFallback(ServerPlayer player, String dimensionId, @Nullable StageDimensionRule lock) {
        if (lock != null) {
            return lock.fallback == null || lock.fallback.isBlank() ? "" : lock.fallback.trim();
        }
        if (dimensionId == null || dimensionId.isBlank() || ruleCount() == 0) {
            return "";
        }
        List<StageDimensionRule> candidates = new ArrayList<>();
        for (StageDimensionRule rule : allRules()) {
            if (rule.dimensions.isEmpty() || !matchesDimension(rule, dimensionId)) {
                continue;
            }
            if (rule.fallback == null || rule.fallback.isBlank()) {
                continue;
            }
            candidates.add(rule);
        }
        StageDimensionRule picked = RestrictionPriority.pickHighest(candidates, r -> r.priority);
        return picked == null || picked.fallback == null ? "" : picked.fallback.trim();
    }

    private static boolean matchesDimension(StageDimensionRule rule, String dimensionId) {
        for (String id : rule.dimensions) {
            if (id != null && dimensionId.equals(id.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean ruleApplies(StageDimensionRule rule, ServerPlayer player, Level level) {
        if (rule.stages.isEmpty()) {
            return true;
        }
        boolean and = !"OR".equalsIgnoreCase(rule.stagesLogic);
        if (and) {
            for (StageCondition condition : rule.stages) {
                if (checkCondition(condition, player, level) != condition.is) {
                    return false;
                }
            }
            return true;
        }
        for (StageCondition condition : rule.stages) {
            if (checkCondition(condition, player, level) == condition.is) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkCondition(StageCondition condition, ServerPlayer player, Level level) {
        String type = condition.stageType == null ? "player" : condition.stageType;
        return switch (type) {
            case "world" -> level != null && StageRegistry.worldHasStage(level, condition.stage);
            case "team" -> StageRegistry.getInstance(player.level().getServer())
                    .hasPlayerTeamStage(player, condition.stage);
            default -> StageRegistry.playerHasStage(player, condition.stage);
        };
    }

    public static Component resolveMessage(@Nullable StageDimensionRule rule) {
        if (rule == null) {
            return Component.translatable(StageDimensionRule.DEFAULT_MESSAGE);
        }
        if (rule.messageSpec != null) {
            return rule.messageSpec.resolveComponent();
        }
        if (rule.messageComponent != null) {
            return rule.messageComponent;
        }
        if (rule.message == null || rule.message.isBlank()) {
            return Component.translatable(StageDimensionRule.DEFAULT_MESSAGE);
        }
        String raw = rule.message.trim();
        if (raw.indexOf(' ') < 0 && raw.indexOf('.') >= 0) {
            return Component.translatable(raw);
        }
        return Component.literal(raw);
    }

    /**
     * Advanced feedback for the highest-priority locking rule, or {@code null} when the rule
     * has no MessageSpec (callers fall back to {@link #resolveMessage}).
     */
    @Nullable
    public static net.unfamily.iskalib.text.MessageSpec resolveMessageSpec(@Nullable StageDimensionRule rule) {
        return rule == null ? null : rule.messageSpec;
    }
}

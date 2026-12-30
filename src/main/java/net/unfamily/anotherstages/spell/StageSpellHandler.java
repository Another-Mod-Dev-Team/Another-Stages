package net.unfamily.anotherstages.spell;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.restriction.RestrictionPriority;
import net.unfamily.anotherstages.util.StageIdMatchers;
import net.unfamily.iskalib.load.LoadFilesystemBootstrap;
import net.unfamily.iskalib.load.LoadJson;
import net.unfamily.iskalib.load.LoadModGate;
import net.unfamily.iskalib.stage.StageRegistry;
import net.unfamily.iskalib.text.MessageSpec;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Loads {@code another_stages:stage_spell} restrictions and evaluates spell gates.
 * Rules are pre-partitioned per spell-system mod id at load time so each integration
 * only ever consults its own map (collision-safe across mods).
 *
 * <p>Stage semantics mirror {@code StageRecipeHandler}: {@code player} (default),
 * {@code team}, {@code world}; fail-closed for unknown / offline subjects (no stage
 * resolution = locked when {@code is:false}).
 */
public final class StageSpellHandler {
    public static final String TYPE_STAGE_SPELL = "another_stages:stage_spell";
    private static final Set<String> ACCEPTED_TYPES = Set.of(TYPE_STAGE_SPELL);
    private static final Logger LOGGER = LoggerFactory.getLogger(StageSpellHandler.class);

    /** Rule action values. */
    public static final String ACTION_BLOCK_CAST = "block_cast";
    public static final String ACTION_STRIP_CAST = "strip_cast";

    private static final List<StageSpellRule> DATAPACK_RULES = new ArrayList<>();
    private static final Map<String, StageSpellRule> SCRIPT_RULES = new HashMap<>();
    /** Mod id (lowercase) -> rules scoped to that spell system. */
    private static final Map<String, List<StageSpellRule>> BY_MOD = new HashMap<>();
    /** Rules without a {@code mods} scope: evaluated by every integration. */
    private static final List<StageSpellRule> GLOBAL_RULES = new ArrayList<>();

    private StageSpellHandler() {}

    private static void mergeFilesystem(Map<Identifier, JsonElement> merged) {
        int external = LoadFilesystemBootstrap.mergeIntoForTypes(merged, ACCEPTED_TYPES);
        if (external > 0) {
            LOGGER.info("Spell stage: merged {} file(s) from configured datapack paths", external);
        }
    }

    private static Map<Identifier, JsonElement> collectMerged(@Nullable ResourceManager resourceManagerOrNull) {
        Map<Identifier, JsonElement> merged = new java.util.LinkedHashMap<>();
        if (resourceManagerOrNull != null) {
            merged.putAll(LoadJson.collectMergedJsonForTypes(resourceManagerOrNull, ACCEPTED_TYPES));
        }
        merged.putAll(LoadJson.collectFromModJar("another_stages", "another_stages", "another_stages_spells"));
        mergeFilesystem(merged);
        return merged;
    }

    public static void loadAll(@Nullable ResourceManager resourceManagerOrNull) {
        DATAPACK_RULES.clear();
        try {
            Map<Identifier, JsonElement> merged = collectMerged(resourceManagerOrNull);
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
                for (JsonElement el : json.getAsJsonArray("restrictions")) {
                    if (!el.isJsonObject()) {
                        continue;
                    }
                    JsonObject ruleObj = el.getAsJsonObject();
                    if (!LoadModGate.shouldIncludeAtLoad(ruleObj, LOGGER, "stage_spell_rule")) {
                        continue;
                    }
                    DATAPACK_RULES.add(parseRule(ruleObj));
                }
            }
            rebuildIndexes();
            LOGGER.info("Loaded {} stage spell rules ({} script)", ruleCount(), SCRIPT_RULES.size());
        } catch (Exception e) {
            LOGGER.error("Error loading stage spell rules: {}", e.getMessage());
        }
    }

    public static void clearScriptRules() {
        SCRIPT_RULES.clear();
        rebuildIndexes();
    }

    public static void putScriptRule(String id, StageSpellRule rule) {
        if (id == null || id.isBlank() || rule == null) {
            return;
        }
        SCRIPT_RULES.put(id, rule);
        rebuildIndexes();
    }

    public static boolean hasRuleId(String id) {
        return SCRIPT_RULES.containsKey(id);
    }

    private static int ruleCount() {
        return DATAPACK_RULES.size() + SCRIPT_RULES.size();
    }

    private static Iterable<StageSpellRule> allRules() {
        if (SCRIPT_RULES.isEmpty()) {
            return DATAPACK_RULES;
        }
        ArrayList<StageSpellRule> all = new ArrayList<>(ruleCount());
        all.addAll(DATAPACK_RULES);
        all.addAll(SCRIPT_RULES.values());
        return all;
    }

    private static void rebuildIndexes() {
        BY_MOD.clear();
        GLOBAL_RULES.clear();
        for (StageSpellRule rule : allRules()) {
            if (rule.mods.isEmpty()) {
                GLOBAL_RULES.add(rule);
                continue;
            }
            for (String modId : rule.mods) {
                String key = normalizeMod(modId);
                if (key.isEmpty()) {
                    continue;
                }
                BY_MOD.computeIfAbsent(key, k -> new ArrayList<>()).add(rule);
            }
        }
    }

    private static String normalizeMod(@Nullable String modId) {
        return modId == null ? "" : modId.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static StageSpellRule parseRule(JsonObject ruleObj) {
        StageSpellRule rule = new StageSpellRule();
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
                StageSpellRule.SpellStageCondition condition = new StageSpellRule.SpellStageCondition();
                condition.stageType = stageObj.has("stage_type")
                        ? stageObj.get("stage_type").getAsString().trim().toLowerCase(java.util.Locale.ROOT)
                        : "player";
                condition.stage = stageObj.has("stage") ? stageObj.get("stage").getAsString().trim() : "";
                condition.is = stageObj.has("is") && stageObj.get("is").getAsBoolean();
                rule.stages.add(condition);
            }
        }
        readStringList(ruleObj, "mods", rule.mods);
        readStringList(ruleObj, "spells", rule.spells);
        readStringList(ruleObj, "spell", rule.spells);
        readStringList(ruleObj, "schools", rule.schools);
        readStringList(ruleObj, "school", rule.schools);
        readStringList(ruleObj, "exclude_spells", rule.excludeSpells);
        readStringList(ruleObj, "exclude_spell", rule.excludeSpells);
        if (ruleObj.has("action") && ruleObj.get("action").isJsonPrimitive()) {
            rule.action = normalizeAction(ruleObj.get("action").getAsString());
        }
        if (ruleObj.has("block_encoding") && ruleObj.get("block_encoding").isJsonPrimitive()) {
            rule.blockEncoding = ruleObj.get("block_encoding").getAsBoolean();
        }
        if (ruleObj.has("message")) {
            rule.messageSpec = MessageSpec.parseFlexible(ruleObj.get("message"), LOGGER, "stage_spell message");
        }
        return rule;
    }

    /** Normalized action: {@code block_cast} (default) or {@code strip_cast}; unknown -> block. */
    public static String normalizeAction(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return ACTION_BLOCK_CAST;
        }
        return ACTION_STRIP_CAST.equals(raw.trim().toLowerCase(java.util.Locale.ROOT))
                ? ACTION_STRIP_CAST
                : ACTION_BLOCK_CAST;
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

    // ------------------------------------------------------------------
    // Gate evaluation
    // ------------------------------------------------------------------

    /** A cast decision: denial component or stripped subject. */
    public record CastDecision(@Nullable String blockedPartId, @Nullable StageSpellRule rule) {
        public boolean blocked() {
            return rule != null;
        }
    }

    /**
     * Whole-spell gate (Iron's style): resolves the cast subject (player, else owner,
     * else world-stage fallback), evaluates matching rules, and delivers the winning
     * rule's feedback message when a player subject exists.
     *
     * @return true when the cast must be canceled
     */
    public static boolean isCastBlocked(
            String modId,
            @Nullable LivingEntity caster,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            List<String> spellIds,
            @Nullable String schoolId) {
        if (spellIds == null || spellIds.isEmpty() || ruleCount() == 0) {
            return false;
        }
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        List<StageSpellRule> matching = matchingRules(modId, spellIds, schoolId);
        if (matching.isEmpty()) {
            return false;
        }
        StageSpellRule winner = pickWinner(matching, ownerUuid, level, player);
        if (winner == null) {
            return false;
        }
        deliverFeedback(winner, player);
        return true;
    }

    /**
     * Part-based gate (AN/AML): returns the winning rule when any locked part matches.
     * Message delivery is left to the integration so strip paths can stay silent.
     */
    @Nullable
    public static StageSpellRule firstBlockingRule(
            String modId,
            @Nullable LivingEntity caster,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            List<String> partIds,
            @Nullable String schoolId) {
        if (partIds == null || partIds.isEmpty() || ruleCount() == 0) {
            return null;
        }
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        List<StageSpellRule> matching = matchingRules(modId, partIds, schoolId);
        if (matching.isEmpty()) {
            return null;
        }
        return pickWinner(matching, ownerUuid, level, player);
    }

    /**
     * Client-side part-cast check: same matchers as {@link #firstBlockingRule}, with
     * stage conditions resolved from {@code ClientStageCache}. No feedback delivery.
     */
    public static boolean isCastBlockedClient(String modId, List<String> partIds) {
        if (partIds == null || partIds.isEmpty() || ruleCount() == 0) {
            return false;
        }
        List<StageSpellRule> matching = matchingRules(modId, partIds, null);
        for (StageSpellRule rule : matching) {
            if (ruleAppliesClient(rule, null, null)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Filter a part list for {@code strip_cast}: locked parts are removed.
     * Deliveries happen here (message only fires when something was removed).
     */
    public static List<String> filterParts(
            String modId,
            @Nullable LivingEntity caster,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            List<String> partIds) {
        if (partIds == null || partIds.isEmpty() || ruleCount() == 0) {
            return partIds;
        }
        ServerPlayer player = caster instanceof ServerPlayer sp ? sp : null;
        List<String> kept = new ArrayList<>();
        for (String partId : partIds) {
            List<StageSpellRule> matching = matchingRules(modId, List.of(partId), null);
            StageSpellRule winner = matching.isEmpty()
                    ? null
                    : pickWinner(matching, ownerUuid, level, player);
            if (winner != null) {
                deliverFeedback(winner, player);
                continue;
            }
            kept.add(partId);
        }
        return kept;
    }

    /** Encode / learn gate: true when the part or spell cannot be inscribed or learned. */
    public static boolean isEncodeBlocked(
            String modId,
            @Nullable ServerPlayer player,
            @Nullable Level level,
            List<String> spellIds) {
        if (player == null || spellIds == null || spellIds.isEmpty() || ruleCount() == 0) {
            return false;
        }
        List<StageSpellRule> matching = matchingRules(modId, spellIds, null);
        if (matching.isEmpty()) {
            return false;
        }
        for (StageSpellRule rule : matching) {
            if (!rule.blockEncoding) {
                continue;
            }
            if (ruleApplies(rule, null, level, player)) {
                deliverFeedback(rule, player);
                return true;
            }
        }
        return false;
    }

    /**
     * Client-side encode evaluation (no feedback delivery): same matchers, but stage
     * conditions resolve against {@code ClientStageCache} when no server player exists.
     * Used by client UI overlays; server handlers stay authoritative.
     */
    public static boolean isEncodeBlockedFor(
            String modId,
            @Nullable net.minecraft.world.entity.LivingEntity caster,
            @Nullable Level level,
            List<String> spellIds) {
        if (spellIds == null || spellIds.isEmpty() || ruleCount() == 0) {
            return false;
        }
        List<StageSpellRule> matching = matchingRules(modId, spellIds, null);
        for (StageSpellRule rule : matching) {
            if (!rule.blockEncoding) {
                continue;
            }
            if (ruleAppliesClient(rule, caster, level)) {
                return true;
            }
        }
        return false;
    }

    /** Client variant of {@link #ruleApplies} resolving stages from {@code ClientStageCache}. */
    private static boolean ruleAppliesClient(StageSpellRule rule, @Nullable LivingEntity caster, @Nullable Level level) {
        if (rule.stages.isEmpty()) {
            return true;
        }
        boolean and = !"OR".equalsIgnoreCase(rule.stagesLogic);
        if (and) {
            for (StageSpellRule.SpellStageCondition condition : rule.stages) {
                if (clientStageHas(condition, level) != condition.is) {
                    return false;
                }
            }
            return true;
        }
        for (StageSpellRule.SpellStageCondition condition : rule.stages) {
            if (clientStageHas(condition, level) == condition.is) {
                return true;
            }
        }
        return false;
    }

    /** One stage condition against the client cache (world falls back to the cache's world set). */
    private static boolean clientStageHas(StageSpellRule.SpellStageCondition condition, @Nullable Level level) {
        String type = normalizeStageType(condition.stageType);
        String stage = condition.stage == null ? "" : condition.stage.trim();
        if (stage.isEmpty()) {
            return false;
        }
        return switch (type) {
            case "world" -> net.unfamily.anotherstages.client.ClientStageCache.hasWorldStage(stage);
            case "team" -> net.unfamily.anotherstages.client.ClientStageCache.hasTeamStage(stage);
            default -> net.unfamily.anotherstages.client.ClientStageCache.hasPlayerStage(stage);
        };
    }

    /** Any rule (regardless of {@code block_encoding}) wants this content gated? */
    public static boolean hasAnySpellGate(String modId, List<String> spellIds) {
        if (spellIds == null || spellIds.isEmpty() || ruleCount() == 0) {
            return false;
        }
        return !matchingRules(modId, spellIds, null).isEmpty();
    }

    private static List<StageSpellRule> matchingRules(
            String modId, List<String> spellIds, @Nullable String schoolId) {
        String modKey = normalizeMod(modId);
        List<StageSpellRule> candidates = new ArrayList<>();
        List<StageSpellRule> scoped = BY_MOD.get(modKey);
        if (scoped != null) {
            candidates.addAll(scoped);
        }
        candidates.addAll(GLOBAL_RULES);
        if (candidates.isEmpty()) {
            return List.of();
        }
        List<StageSpellRule> out = new ArrayList<>();
        for (StageSpellRule rule : candidates) {
            if (spellMatchersHit(rule, spellIds) || schoolMatchersHit(rule, schoolId)) {
                out.add(rule);
            }
        }
        if (out.size() > 1) {
            RestrictionPriority.sortByPriorityDesc(out, r -> r.priority);
        }
        return out;
    }

    private static boolean spellMatchersHit(StageSpellRule rule, List<String> spellIds) {
        if (rule.spells.isEmpty()) {
            return false;
        }
        for (String spellId : spellIds) {
            if (spellId == null || spellId.isBlank()) {
                continue;
            }
            if (excludedByList(rule.excludeSpells, spellId)) {
                continue;
            }
            if (matchersHit(rule.mods, rule.spells, spellId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean schoolMatchersHit(StageSpellRule rule, @Nullable String schoolId) {
        if (rule.schools.isEmpty() || schoolId == null || schoolId.isBlank()) {
            return false;
        }
        return matchersHit(rule.mods, rule.schools, schoolId)
                && !excludedByList(rule.excludeSpells, schoolId);
    }

    private static boolean excludedByList(List<String> excludes, String id) {
        for (String exclude : excludes) {
            if (matchersHitAnyScope(exclude, id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchersHit(List<String> scopedMods, List<String> matchers, String id) {
        for (String matcher : matchers) {
            if (matchersHitAnyScope(matcher, id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchersHitAnyScope(String matcher, String id) {
        if (matcher == null || matcher.isBlank()) {
            return false;
        }
        String trimmed = matcher.trim();
        // Fully-qualified ids match exactly against the full string (any rule).
        if (trimmed.indexOf(':') >= 0) {
            return StageIdMatchers.matchesIdString(id, trimmed);
        }
        // Bare id: match path-only when the id carries a namespace (scoped resolution),
        // or directly when the tested content is already namespace-less.
        int colon = id.indexOf(':');
        if (colon >= 0) {
            String path = id.substring(colon + 1);
            return StageIdMatchers.matchesIdString(path, trimmed)
                    || StageIdMatchers.matchesIdString(id, trimmed);
        }
        return StageIdMatchers.matchesIdString(id, trimmed);
    }

    @Nullable
    private static StageSpellRule pickWinner(
            List<StageSpellRule> matching,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            @Nullable ServerPlayer player) {
        // Sorted desc by priority; ties keep load order. block_cast wins on ties (fail-closed).
        StageSpellRule best = null;
        for (StageSpellRule rule : matching) {
            if (!ruleApplies(rule, ownerUuid, level, player)) {
                continue;
            }
            if (best == null) {
                best = rule;
                continue;
            }
            if (ACTION_STRIP_CAST.equals(normalizeAction(rule.action))
                    && !ACTION_STRIP_CAST.equals(normalizeAction(best.action))) {
                // Prefer the earlier (higher-priority) rule unless it strips and this blocks.
                if (ACTION_BLOCK_CAST.equals(normalizeAction(rule.action))) {
                    best = rule;
                }
            }
        }
        return best;
    }

    private static boolean ruleApplies(
            StageSpellRule rule,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            @Nullable ServerPlayer player) {
        if (rule.stages.isEmpty()) {
            return true;
        }
        boolean and = !"OR".equalsIgnoreCase(rule.stagesLogic);
        if (and) {
            for (StageSpellRule.SpellStageCondition condition : rule.stages) {
                boolean has = checkCondition(condition, ownerUuid, level, player);
                if (has != condition.is) {
                    return false;
                }
            }
            return true;
        }
        for (StageSpellRule.SpellStageCondition condition : rule.stages) {
            boolean has = checkCondition(condition, ownerUuid, level, player);
            if (has == condition.is) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkCondition(
            StageSpellRule.SpellStageCondition condition,
            @Nullable UUID ownerUuid,
            @Nullable Level level,
            @Nullable ServerPlayer player) {
        String type = normalizeStageType(condition.stageType);
        String stage = condition.stage == null ? "" : condition.stage.trim();
        if (stage.isEmpty()) {
            return false;
        }
        return switch (type) {
            case "world" -> level != null && !level.isClientSide()
                    && StageRegistry.worldHasStage(level, stage);
            case "team" -> {
                if (player != null) {
                    yield StageRegistry.playerTeamHasStage(player, stage);
                }
                if (ownerUuid == null || level == null || level.isClientSide()
                        || !(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
                    yield false;
                }
                yield StageRegistry.getInstance(serverLevel.getServer()).hasPlayerTeamStage(ownerUuid, stage);
            }
            default -> {
                if (player != null) {
                    yield StageRegistry.playerHasStage(player, stage);
                }
                if (ownerUuid == null || level == null || level.isClientSide()
                        || !(level instanceof net.minecraft.server.level.ServerLevel serverLevel)
                        || serverLevel.getServer() == null) {
                    yield false;
                }
                yield StageRegistry.getInstance(serverLevel.getServer()).hasPlayerStage(ownerUuid, stage);
            }
        };
    }

    private static String normalizeStageType(@Nullable String stageType) {
        if (stageType == null || stageType.isBlank()) {
            return "player";
        }
        String t = stageType.trim().toLowerCase(java.util.Locale.ROOT);
        if ("team_player".equals(t)) {
            return "team";
        }
        return t;
    }

    /** Deliver the rule feedback when a player subject exists (world-stage-only stays silent). */
    private static void deliverFeedback(StageSpellRule rule, @Nullable ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (rule.messageSpec != null) {
            rule.messageSpec.sendTo(player);
            return;
        }
        if (rule.messageComponent != null) {
            MessageSpec.deliver(player, rule.messageComponent, MessageSpec.Channel.ACTION_BAR);
            return;
        }
        MessageSpec.deliver(
                player,
                Component.translatable("message.another_stages.spell_locked"),
                MessageSpec.Channel.ACTION_BAR);
    }

    // ------------------------------------------------------------------
    // Shared helpers for integrations
    // ------------------------------------------------------------------

    /** Stages referenced by loaded rules (catalog contributor / tab-complete). */
    public static Set<String> collectReferencedStages() {
        return collectReferencedStages(null);
    }

    /** Stages referenced by loaded rules; if {@code stageType} is set, only that type. */
    public static Set<String> collectReferencedStages(@Nullable String stageType) {
        String want = stageType == null || stageType.isBlank()
                ? null
                : stageType.trim().toLowerCase(java.util.Locale.ROOT);
        if ("team_player".equals(want)) {
            want = "team";
        }
        Set<String> stages = new HashSet<>();
        for (StageSpellRule rule : allRules()) {
            for (StageSpellRule.SpellStageCondition c : rule.stages) {
                if (c.stage == null || c.stage.isBlank()) {
                    continue;
                }
                String type = normalizeStageType(c.stageType);
                if (want != null && !want.equals(type)) {
                    continue;
                }
                stages.add(c.stage.trim());
            }
        }
        return stages;
    }
}

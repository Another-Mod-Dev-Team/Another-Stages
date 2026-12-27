package net.unfamily.anotherstages.claim;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.client.ClientStageCache;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.StageCondition;
import net.unfamily.iskalib.claim.AdminClaim;
import net.unfamily.iskalib.claim.AdminClaimSavedData;
import net.unfamily.iskalib.load.LoadFilesystemBootstrap;
import net.unfamily.iskalib.load.LoadJson;
import net.unfamily.iskalib.load.LoadModGate;
import net.unfamily.iskalib.stage.StageRegistry;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Loads {@code another_stages:stage_claim} binds and named lock rules.
 * Geometry always comes from Library admin claims.
 */
public final class StageClaimHandler {
    public static final String TYPE = "another_stages:stage_claim";
    private static final Set<String> ACCEPTED = Set.of(TYPE);
    private static final Logger LOGGER = LoggerFactory.getLogger(StageClaimHandler.class);

    private static final List<StageClaimRule> DATAPACK_BINDS = new ArrayList<>();
    private static final Map<String, StageClaimRule> SCRIPT_BINDS = new LinkedHashMap<>();
    private static final Map<String, StageClaimLockRule> DATAPACK_LOCK_RULES = new LinkedHashMap<>();
    private static final Map<String, StageClaimLockRule> SCRIPT_LOCK_RULES = new LinkedHashMap<>();

    private StageClaimHandler() {}

    public record LockHit(String claimId, StageClaimLockRule lock) {}

    private static Map<ResourceLocation, JsonElement> collectMerged(@Nullable ResourceManager rm) {
        Map<ResourceLocation, JsonElement> merged = new LinkedHashMap<>();
        if (rm != null) {
            merged.putAll(LoadJson.collectMergedJsonForTypes(rm, ACCEPTED));
        }
        merged.putAll(LoadJson.collectFromModJar("another_stages", "another_stages", "another_stages_claims"));
        int external = LoadFilesystemBootstrap.mergeIntoForTypes(merged, ACCEPTED);
        if (external > 0) {
            LOGGER.info("Stage claim: merged {} file(s) from configured datapack paths", external);
        }
        return merged;
    }

    public static void loadAll(@Nullable ResourceManager rm) {
        DATAPACK_BINDS.clear();
        DATAPACK_LOCK_RULES.clear();
        try {
            Map<ResourceLocation, JsonElement> merged = collectMerged(rm);
            int index = 0;
            for (var e : LoadJson.orderedEntries(merged)) {
                if (!e.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject json = e.getValue().getAsJsonObject();
                if (!json.has("type") || !ACCEPTED.contains(json.get("type").getAsString())) {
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
                    if (!LoadModGate.shouldIncludeAtLoad(ruleObj, LOGGER, "stage_claim_rule")) {
                        continue;
                    }
                    if (isRuleOnly(ruleObj)) {
                        StageClaimLockRule lock = parseLockRule(ruleObj);
                        if (lock.id == null || lock.id.isBlank()) {
                            LOGGER.warn("Stage claim rule without id in {}", e.getKey());
                            continue;
                        }
                        mergeLockRule(DATAPACK_LOCK_RULES, lock);
                    } else {
                        StageClaimRule bind = parseBind(ruleObj);
                        if (bind.claimId == null || bind.claimId.isBlank()) {
                            LOGGER.warn("Stage claim bind without claim id in {}", e.getKey());
                            continue;
                        }
                        if (bind.id == null || bind.id.isBlank()) {
                            bind.id = e.getKey() + "#" + index;
                        }
                        DATAPACK_BINDS.add(bind);
                        registerInlineLockRule(DATAPACK_LOCK_RULES, bind, ruleObj);
                    }
                    index++;
                }
            }
            LOGGER.info("Loaded {} stage claim binds, {} lock rules ({} script binds, {} script rules)",
                    DATAPACK_BINDS.size(), DATAPACK_LOCK_RULES.size(),
                    SCRIPT_BINDS.size(), SCRIPT_LOCK_RULES.size());
        } catch (Exception ex) {
            LOGGER.error("Error loading stage claims: {}", ex.getMessage());
        }
    }

    public static void clearScriptRules() {
        SCRIPT_BINDS.clear();
        SCRIPT_LOCK_RULES.clear();
    }

    public static void putScriptRule(String id, StageClaimRule rule) {
        if (id == null || id.isBlank() || rule == null) {
            return;
        }
        if (rule.claimId == null || rule.claimId.isBlank()) {
            LOGGER.warn("Skipping Kube claim bind {} with empty claim id", id);
            return;
        }
        rule.id = id;
        SCRIPT_BINDS.put(id, rule);
        registerInlineLockRule(SCRIPT_LOCK_RULES, rule, null);
    }

    public static void putScriptLockRule(String id, StageClaimLockRule rule) {
        if (id == null || id.isBlank() || rule == null) {
            return;
        }
        rule.id = id;
        mergeLockRule(SCRIPT_LOCK_RULES, rule);
    }

    public static boolean hasRuleId(String id) {
        return SCRIPT_BINDS.containsKey(id);
    }

    public static boolean hasLockRuleId(String id) {
        return SCRIPT_LOCK_RULES.containsKey(id) || DATAPACK_LOCK_RULES.containsKey(id);
    }

    public static Collection<String> lockRuleIds() {
        Set<String> ids = new HashSet<>();
        ids.addAll(DATAPACK_LOCK_RULES.keySet());
        ids.addAll(SCRIPT_LOCK_RULES.keySet());
        return ids;
    }

    @Nullable
    public static StageClaimLockRule getLockRule(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        StageClaimLockRule script = SCRIPT_LOCK_RULES.get(id);
        if (script != null) {
            return script;
        }
        return DATAPACK_LOCK_RULES.get(id);
    }

    public static Set<String> collectReferencedStages() {
        return collectReferencedStages(null);
    }

    public static Set<String> collectReferencedStages(@Nullable String stageType) {
        Set<String> stages = new HashSet<>();
        String want = stageType == null || stageType.isBlank() ? null : stageType.trim().toLowerCase(Locale.ROOT);
        for (StageClaimLockRule lock : allLockRules()) {
            collectFromConditions(stages, lock.stages, want);
            collectFromConditions(stages, lock.explosionStages, want);
        }
        for (StageClaimRule bind : allBinds()) {
            collectFromConditions(stages, bind.stages, want);
            collectFromConditions(stages, bind.explosionStages, want);
        }
        return stages;
    }

    private static List<StageClaimLockRule> allLockRules() {
        Map<String, StageClaimLockRule> all = new LinkedHashMap<>(DATAPACK_LOCK_RULES);
        all.putAll(SCRIPT_LOCK_RULES);
        return new ArrayList<>(all.values());
    }

    private static List<StageClaimRule> allBinds() {
        List<StageClaimRule> all = new ArrayList<>(DATAPACK_BINDS.size() + SCRIPT_BINDS.size());
        all.addAll(DATAPACK_BINDS);
        all.addAll(SCRIPT_BINDS.values());
        return all;
    }

    private static void collectFromConditions(Set<String> out, List<StageCondition> conditions, @Nullable String want) {
        for (StageCondition c : conditions) {
            if (c.stage == null || c.stage.isBlank()) {
                continue;
            }
            String type = normalizeType(c.stageType);
            if (want != null && !want.equals(type)) {
                continue;
            }
            out.add(c.stage.trim());
        }
    }

    /**
     * First matching Library claim whose interact stage conditions currently lock this player / world.
     */
    @Nullable
    public static LockHit findLocking(Level level, BlockPos pos, @Nullable Player player) {
        if (level == null || pos == null || level.getServer() == null) {
            return null;
        }
        MinecraftServer server = level.getServer();
        ResourceLocation dim = level.dimension().location();
        for (AdminClaim claim : AdminClaimSavedData.get(server).matching(dim, pos)) {
            LockHit hit = firstInteractLock(claim, player, level);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    public static boolean isLocked(Level level, BlockPos pos, @Nullable Player player) {
        return findLocking(level, pos, player) != null;
    }

    /**
     * Explosions have no player. A bound claim blocks explosions unless world {@code explosion_stages} unlock.
     */
    public static boolean isLockedForExplosion(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null || level.getServer() == null) {
            return false;
        }
        MinecraftServer server = level.getServer();
        ResourceLocation dim = level.dimension().location();
        for (AdminClaim claim : AdminClaimSavedData.get(server).matching(dim, pos)) {
            if (claimExplosionLocked(claim, level)) {
                return true;
            }
        }
        return false;
    }

    public static void maybeWarn(ServerPlayer player, LockHit hit) {
        if (player == null || hit == null || hit.lock() == null) {
            return;
        }
        net.unfamily.iskalib.text.MessageSpec spec = hit.lock().messageSpec;
        if (spec != null && !spec.isEmpty()) {
            spec.sendTo(player);
            return;
        }
        String raw = hit.lock().message;
        if (raw == null || raw.isBlank()) {
            return;
        }
        Component text;
        if (raw.indexOf('.') >= 0 && raw.indexOf(' ') < 0) {
            text = Component.translatable(raw);
        } else {
            text = Component.literal(raw);
        }
        player.sendSystemMessage(text, true);
    }

    static boolean isRuleOnly(JsonObject obj) {
        if (obj.has("rule") && !obj.get("rule").getAsString().isBlank()) {
            return false;
        }
        return !obj.has("claim") || obj.get("claim").getAsString().isBlank();
    }

    static StageClaimRule parseBind(JsonObject obj) {
        StageClaimRule bind = new StageClaimRule();
        bind.id = obj.has("id") ? obj.get("id").getAsString() : "";
        bind.ruleId = obj.has("rule") ? obj.get("rule").getAsString().trim() : "";
        bind.claimId = obj.has("claim") ? obj.get("claim").getAsString().trim() : "";
        bind.stagesLogic = obj.has("stages_logic") ? obj.get("stages_logic").getAsString() : "AND";
        parseConditions(obj, "stages", bind.stages, false);
        bind.explosionStagesLogic = obj.has("explosion_stages_logic")
                ? obj.get("explosion_stages_logic").getAsString()
                : "AND";
        parseConditions(obj, "explosion_stages", bind.explosionStages, true);
        if (obj.has("message")) {
            bind.messageSpec = net.unfamily.iskalib.text.MessageSpec.parseFlexible(
                    obj.get("message"), LOGGER, "stage_claim bind " + bind.id);
            bind.message = obj.get("message").getAsString();
        }
        if (obj.has("visible")) {
            bind.visible = obj.get("visible").getAsBoolean();
        }
        return bind;
    }

    static StageClaimLockRule parseLockRule(JsonObject obj) {
        StageClaimLockRule lock = new StageClaimLockRule();
        lock.id = obj.has("id") ? obj.get("id").getAsString() : "";
        lock.stagesLogic = obj.has("stages_logic") ? obj.get("stages_logic").getAsString() : "AND";
        parseConditions(obj, "stages", lock.stages, false);
        lock.explosionStagesLogic = obj.has("explosion_stages_logic")
                ? obj.get("explosion_stages_logic").getAsString()
                : "AND";
        parseConditions(obj, "explosion_stages", lock.explosionStages, true);
        if (obj.has("message")) {
            lock.messageSpec = net.unfamily.iskalib.text.MessageSpec.parseFlexible(
                    obj.get("message"), LOGGER, "stage_claim rule " + lock.id);
            lock.message = obj.get("message").getAsString();
        }
        if (obj.has("visible")) {
            lock.visible = obj.get("visible").getAsBoolean();
            lock.visibleSet = true;
        }
        return lock;
    }

    private static void parseConditions(JsonObject obj, String key, List<StageCondition> out, boolean worldOnly) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return;
        }
        for (JsonElement stageElement : obj.getAsJsonArray(key)) {
            if (!stageElement.isJsonObject()) {
                continue;
            }
            JsonObject stageObj = stageElement.getAsJsonObject();
            StageCondition c = new StageCondition();
            c.stageType = stageObj.has("stage_type")
                    ? stageObj.get("stage_type").getAsString().trim().toLowerCase(Locale.ROOT)
                    : (worldOnly ? "world" : "player");
            c.stage = stageObj.has("stage") ? stageObj.get("stage").getAsString().trim() : "";
            c.is = stageObj.has("is") && stageObj.get("is").getAsBoolean();
            if (worldOnly && !"world".equals(normalizeType(c.stageType))) {
                LOGGER.warn("Ignoring non-world explosion stage {}:{}", c.stageType, c.stage);
                continue;
            }
            out.add(c);
        }
    }

    private static void registerInlineLockRule(
            Map<String, StageClaimLockRule> store,
            StageClaimRule bind,
            @Nullable JsonObject json) {
        if (bind.ruleId != null && !bind.ruleId.isBlank()) {
            return;
        }
        boolean hasExplosions = json != null && json.has("explosion_stages");
        if (bind.stages.isEmpty()
                && bind.explosionStages.isEmpty()
                && !hasExplosions
                && (bind.message == null || bind.message.equals(StageClaimRule.DEFAULT_MESSAGE))) {
            return;
        }
        StageClaimLockRule lock = json != null ? parseLockRule(json) : new StageClaimLockRule();
        lock.id = bind.id;
        if (json == null) {
            lock.stagesLogic = bind.stagesLogic;
            lock.stages.addAll(bind.stages);
            lock.explosionStagesLogic = bind.explosionStagesLogic;
            lock.explosionStages.addAll(bind.explosionStages);
            lock.message = bind.message;
            lock.messageSpec = bind.messageSpec;
            if (bind.visible != null) {
                lock.visible = bind.visible;
                lock.visibleSet = true;
            }
        }
        mergeLockRule(store, lock);
    }

    private static void mergeLockRule(Map<String, StageClaimLockRule> store, StageClaimLockRule incoming) {
        StageClaimLockRule existing = store.get(incoming.id);
        if (existing == null) {
            store.put(incoming.id, StageClaimLockRule.copyOf(incoming));
            return;
        }
        existing.mergeFrom(incoming);
    }

    private static final StageClaimLockRule MISSING = new StageClaimLockRule();

    /**
     * Command bind on the Library claim wins over JSON/Kube binds for that claim id.
     * No command bind and no JSON/Kube bind = no stage lock (Library defaults).
     */
    @Nullable
    private static StageClaimLockRule commandBindLock(AdminClaim claim) {
        String commandRule = claim.stageRule();
        if (commandRule == null || commandRule.isBlank()) {
            return null;
        }
        StageClaimLockRule bound = getLockRule(commandRule);
        if (bound == null) {
            LOGGER.warn("Claim {} command bind references missing rule {}", claim.id(), commandRule);
            return MISSING;
        }
        return bound;
    }

    @Nullable
    private static LockHit firstInteractLock(AdminClaim claim, @Nullable Player player, @Nullable Level level) {
        StageClaimLockRule command = commandBindLock(claim);
        if (command != null) {
            return interactLocked(command, player, level) ? new LockHit(claim.id(), command) : null;
        }
        for (StageClaimRule bind : allBinds()) {
            if (bind.claimId == null || !bind.claimId.equals(claim.id())) {
                continue;
            }
            StageClaimLockRule lock = resolveBindLock(bind);
            if (interactLocked(lock, player, level)) {
                return new LockHit(claim.id(), lock);
            }
        }
        return null;
    }

    private static boolean claimExplosionLocked(AdminClaim claim, Level level) {
        StageClaimLockRule command = commandBindLock(claim);
        if (command != null) {
            return explosionLocked(command, level);
        }
        for (StageClaimRule bind : allBinds()) {
            if (bind.claimId == null || !bind.claimId.equals(claim.id())) {
                continue;
            }
            if (explosionLocked(resolveBindLock(bind), level)) {
                return true;
            }
        }
        return false;
    }

    private static StageClaimLockRule resolveBindLock(StageClaimRule bind) {
        if (bind.ruleId != null && !bind.ruleId.isBlank()) {
            StageClaimLockRule bound = getLockRule(bind.ruleId);
            if (bound == null) {
                LOGGER.warn("Stage claim {} references missing rule {}", bind.id, bind.ruleId);
                return MISSING;
            }
            return bound;
        }
        StageClaimLockRule implicit = getLockRule(bind.id);
        if (implicit != null) {
            return implicit;
        }
        StageClaimLockRule fallback = new StageClaimLockRule();
        fallback.id = bind.id;
        fallback.stagesLogic = bind.stagesLogic;
        fallback.stages.addAll(bind.stages);
        fallback.explosionStagesLogic = bind.explosionStagesLogic;
        fallback.explosionStages.addAll(bind.explosionStages);
        fallback.message = bind.message;
        if (bind.visible != null) {
            fallback.visible = bind.visible;
            fallback.visibleSet = true;
        }
        return fallback;
    }

    /**
     * A claim bound to a stage rule is hidden from maps when the winning bind/rule sets
     * {@code visible: false}. Unbound Library claims stay visible. Command bind wins over JSON/Kube.
     * Several JSON/Kube binds: any bind that resolves to hidden hides the claim.
     */
    public static boolean isClaimMapHidden(String claimId) {
        if (claimId == null || claimId.isBlank()) {
            return false;
        }
        MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            AdminClaim claim = AdminClaimSavedData.get(server).get(claimId);
            if (claim != null) {
                String commandRule = claim.stageRule();
                if (commandRule != null && !commandRule.isBlank()) {
                    StageClaimLockRule lock = getLockRule(commandRule);
                    return lock != null && !lock.visible;
                }
            }
        }
        boolean hidden = false;
        boolean any = false;
        for (StageClaimRule bind : allBinds()) {
            if (bind.claimId == null || !bind.claimId.equals(claimId)) {
                continue;
            }
            any = true;
            if (bindHidesFromMaps(bind)) {
                hidden = true;
            }
        }
        return any && hidden;
    }

    private static boolean bindHidesFromMaps(StageClaimRule bind) {
        if (bind.visible != null) {
            return !bind.visible;
        }
        StageClaimLockRule lock = resolveBindLock(bind);
        return lock != null && lock != MISSING && !lock.visible;
    }

    private static boolean interactLocked(StageClaimLockRule lock, @Nullable Player player, @Nullable Level level) {
        if (lock == MISSING) {
            return true;
        }
        return conditionsApply(lock.stages, lock.stagesLogic, player, level, false);
    }

    private static boolean explosionLocked(StageClaimLockRule lock, Level level) {
        if (lock == MISSING) {
            return true;
        }
        if (lock.explosionStages.isEmpty()) {
            return true;
        }
        return conditionsApply(lock.explosionStages, lock.explosionStagesLogic, null, level, true);
    }

    static boolean conditionsApply(
            List<StageCondition> stages,
            String logic,
            @Nullable Player player,
            @Nullable Level level,
            boolean worldOnly) {
        if (stages.isEmpty()) {
            return true;
        }
        boolean and = !"OR".equalsIgnoreCase(logic);
        if (and) {
            for (StageCondition c : stages) {
                if (worldOnly && !"world".equals(normalizeType(c.stageType))) {
                    continue;
                }
                if (check(c, player, level) != c.is) {
                    return false;
                }
            }
            return true;
        }
        for (StageCondition c : stages) {
            if (worldOnly && !"world".equals(normalizeType(c.stageType))) {
                continue;
            }
            if (check(c, player, level) == c.is) {
                return true;
            }
        }
        return false;
    }

    private static boolean check(StageCondition c, @Nullable Player player, @Nullable Level level) {
        String type = normalizeType(c.stageType);
        String stage = c.stage == null ? "" : c.stage.trim();
        if (level != null && level.isClientSide()) {
            return switch (type) {
                case "world" -> ClientStageCache.hasWorldStage(stage);
                case "team" -> ClientStageCache.hasTeamStage(stage);
                default -> ClientStageCache.hasPlayerStage(stage);
            };
        }
        return switch (type) {
            case "world" -> level != null && StageRegistry.worldHasStage(level, stage);
            case "team" -> player instanceof ServerPlayer sp && StageRegistry.playerTeamHasStage(sp, stage);
            default -> player instanceof ServerPlayer sp && StageRegistry.playerHasStage(sp, stage);
        };
    }

    private static String normalizeType(@Nullable String stageType) {
        String type = stageType == null || stageType.isBlank()
                ? "player"
                : stageType.trim().toLowerCase(Locale.ROOT);
        return "team_player".equals(type) ? "team" : type;
    }

    public static boolean logging() {
        return AsConfig.loggingEnabled();
    }
}

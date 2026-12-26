package net.unfamily.anotherstages.item.curio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.iskalib.load.LoadFilesystemBootstrap;
import net.unfamily.iskalib.load.LoadJson;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Curio stage runtime" registry: maps any existing item-id to {equip[], unequip[]} actions
 * applied when the item is equipped in / removed from a Curios slot.
 *
 * <p>AS does <strong>not</strong> validate that the target item actually is a Curio — if the
 * scripter (KubeJS / ContentTweaker / another mod) did not make it curio, that is their
 * responsibility. Rules attach to the item id and apply automatically via global Curios
 * hooks + a server reconcile loop; no dedicated item class, texture or model exists.</p>
 *
 * <p>Sources: datapack JSON ({@code type: another_stages:curio_runtime} under
 * {@code data/<ns>/load/}, recommended folder {@code another_stages_curios/}) and the KubeJS
 * {@code curioRuntime} manager. The registry is open: any pack or addon may add rules without
 * touching Another Stages. Re-registering the same item-id overwrites (last load wins).</p>
 *
 * <p>Only <strong>player</strong> stages are affected; {@code add: true} grants, {@code add: false}
 * revokes; per-entry {@code log: true} emits the Library INFO line (default silent;
 * stageChanged hooks always run).</p>
 */
public final class CurioRuntimeRules {
    public static final String TYPE_CURIORUNTIME = "another_stages:curio_runtime";
    private static final String SUBDIR = "another_stages_curios";

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Item-id string ("namespace:path") -> rule. Insertion-ordered for stable suggestions. */
    private static final Map<String, CurioRuntimeRule> RULES = new LinkedHashMap<>();
    private static final Map<String, CurioRuntimeRule> SCRIPT_RULES = new LinkedHashMap<>();

    private CurioRuntimeRules() {}

    /** One grant/revoke action applied on equip or unequip. */
    public record StageAction(String stage, boolean add, boolean log) {}

    /** One item rule: equip list applied when worn, unequip list when removed. */
    public record CurioRuntimeRule(String target, List<StageAction> equip, List<StageAction> unequip) {}

    /** Loads datapack rules (ResourceManager + external bootstrap roots). */
    public static void loadAll(ResourceManager resourceManagerOrNull) {
        RULES.clear();
        try {
            Map<ResourceLocation, JsonElement> merged = new LinkedHashMap<>();
            if (resourceManagerOrNull != null) {
                merged.putAll(LoadJson.collectMergedJsonForTypes(resourceManagerOrNull, java.util.Set.of(TYPE_CURIORUNTIME)));
            }
            merged.putAll(LoadJson.collectFromModJar(AnotherStages.MOD_ID, AnotherStages.MOD_ID, SUBDIR));
            int external = LoadFilesystemBootstrap.mergeIntoForTypes(merged, java.util.Set.of(TYPE_CURIORUNTIME));
            if (external > 0) {
                LOGGER.info("Curio runtime rules: merged {} file(s) from configured datapack paths", external);
            }
            for (var e : LoadJson.orderedEntries(merged)) {
                if (!e.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject json = e.getValue().getAsJsonObject();
                if (json.has("type") && TYPE_CURIORUNTIME.equals(json.get("type").getAsString())) {
                    parseInto(json, RULES);
                }
            }
            LOGGER.info("Loaded {} curio runtime rule group(s) ({} script)",
                    countGroups(RULES), countGroups(SCRIPT_RULES));
        } catch (Exception ex) {
            LOGGER.error("Error loading curio runtime rules: {}", ex.getMessage());
        }
    }

    private static int countGroups(Map<String, CurioRuntimeRule> map) {
        return map.size();
    }

    /** Parses a JSON root object into the target registry. */
    public static void parseInto(JsonObject json, Map<String, CurioRuntimeRule> target) {
        if (!json.has("rules") || !json.get("rules").isJsonArray()) {
            return;
        }
        for (JsonElement el : json.getAsJsonArray("rules")) {
            if (!el.isJsonObject()) {
                continue;
            }
            CurioRuntimeRule rule = parseRule(el.getAsJsonObject());
            if (rule != null) {
                target.put(rule.target(), rule);
            }
        }
    }

    /** Parses one rule object; null when target/equip/unequip all invalid. Target kept as-is. */
    public static CurioRuntimeRule parseRule(JsonObject obj) {
        if (!obj.has("target") || !obj.get("target").isJsonPrimitive()) {
            return null;
        }
        String rawTarget = obj.get("target").getAsString().trim();
        if (rawTarget.isEmpty()) {
            return null;
        }
        List<StageAction> equip = parseActions(obj, "equip");
        List<StageAction> unequip = parseActions(obj, "unequip");
        if (equip.isEmpty() && unequip.isEmpty()) {
            return null;
        }
        return new CurioRuntimeRule(rawTarget, List.copyOf(equip), List.copyOf(unequip));
    }

    private static List<StageAction> parseActions(JsonObject obj, String key) {
        List<StageAction> out = new ArrayList<>();
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return out;
        }
        for (JsonElement el : obj.getAsJsonArray(key)) {
            if (!el.isJsonObject()) {
                continue;
            }
            JsonObject a = el.getAsJsonObject();
            String stage = a.has("stage") && a.get("stage").isJsonPrimitive() ? a.get("stage").getAsString().trim() : "";
            if (stage.isEmpty()) {
                continue;
            }
            // add defaults differ per list: equip adds, unequip revokes. log defaults false.
            boolean addDefault = "equip".equals(key);
            boolean add = a.has("add") && a.get("add").isJsonPrimitive() ? a.get("add").getAsBoolean() : addDefault;
            boolean log = a.has("log") && a.get("log").isJsonPrimitive() && a.get("log").getAsBoolean();
            out.add(new StageAction(stage, add, log));
        }
        return out;
    }

    // ===== Registry access =====

    /** Rule lookup by exact item-id string. Datapack JSON wins over Kube for the same id. */
    public static CurioRuntimeRule get(String target) {
        if (target == null || target.isBlank()) {
            return null;
        }
        String key = target.trim();
        CurioRuntimeRule datapack = RULES.get(key);
        if (datapack != null) {
            return datapack;
        }
        return SCRIPT_RULES.get(key);
    }

    /** Rule lookup by item registry name of the stack's item. */
    public static CurioRuntimeRule getForStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return get(itemId(stack.getItem()));
    }

    /** Rule lookup for the given living entity's item id. */
    public static CurioRuntimeRule getForItem(net.minecraft.world.item.Item item) {
        return item == null ? null : get(itemId(item));
    }

    /** Namespaced item id ({@code namespace:path}). */
    public static String itemId(net.minecraft.world.item.Item item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** All known target item-ids (script first), sorted, for command suggestions. */
    public static List<String> allTargets() {
        java.util.TreeSet<String> ids = new java.util.TreeSet<>();
        ids.addAll(RULES.keySet());
        ids.addAll(SCRIPT_RULES.keySet());
        return List.copyOf(ids);
    }

    public static boolean isEmpty() {
        return RULES.isEmpty() && SCRIPT_RULES.isEmpty();
    }

    public static void clearScriptRules() {
        SCRIPT_RULES.clear();
    }

    /** Commits a KubeJS rule; duplicate target overwrites (last wins). */
    public static void putScriptRule(CurioRuntimeRule rule) {
        if (rule == null || rule.target() == null || rule.target().isBlank()) {
            return;
        }
        String key = rule.target().trim();
        SCRIPT_RULES.put(key, rule);
        if (net.unfamily.anotherstages.config.AsConfig.loggingEnabled()) {
            LOGGER.info("Committed script curio runtime rule: {}", key);
        }
    }

    /** Merges datapack rule with script rule for the same target — datapack (JSON) wins. */
    public static CurioRuntimeRule effective(String target) {
        CurioRuntimeRule datapack = RULES.get(target == null ? null : target.trim());
        return datapack != null ? datapack : get(target);
    }

    /** Used by the runtime applier: applies the equip list of the rule for the entity. */
    public static void applyEquip(net.minecraft.server.level.ServerPlayer player, CurioRuntimeRule rule) {
        CurioRuntimeApplier.apply(player, rule != null ? rule.equip() : List.of());
    }

    /** Used by the runtime applier: applies the unequip list of the rule for the entity. */
    public static void applyUnequip(net.minecraft.server.level.ServerPlayer player, CurioRuntimeRule rule) {
        CurioRuntimeApplier.apply(player, rule != null ? rule.unequip() : List.of());
    }

    /** Helper used when iterating equipped curios: count equipped stacks per target id. */
    public static Map<String, Integer> equippedCounts(LivingEntity entity) {
        return AsCurios.equippedRuleCounts(entity);
    }
}

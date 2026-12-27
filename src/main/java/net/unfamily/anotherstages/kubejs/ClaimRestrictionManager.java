package net.unfamily.anotherstages.kubejs;

import net.unfamily.anotherstages.claim.StageClaimHandler;
import net.unfamily.anotherstages.claim.StageClaimLockRule;
import net.unfamily.anotherstages.claim.StageClaimRule;
import net.unfamily.anotherstages.recipe.StageCondition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** {@code AnotherStages.claims.restrict()…} and {@code AnotherStages.claims.rule(id)…} */
public final class ClaimRestrictionManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClaimRestrictionManager.class);

    public ClaimRestrictBuilder restrict() {
        return new ClaimRestrictBuilder();
    }

    public ClaimLockRuleBuilder rule(String id) {
        return new ClaimLockRuleBuilder(id);
    }

    public static final class ClaimLockRuleBuilder {
        private final String id;
        private final StageClaimLockRule lock = new StageClaimLockRule();
        private boolean enqueued;

        ClaimLockRuleBuilder(String id) {
            this.id = id == null ? "" : id.trim();
            this.lock.id = this.id;
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        public ClaimLockRuleBuilder logicAnd() {
            lock.stagesLogic = "AND";
            return this;
        }

        public ClaimLockRuleBuilder logicOr() {
            lock.stagesLogic = "OR";
            return this;
        }

        public ClaimLockRuleBuilder stages(Object stages) {
            KubeStageMaps.fillRecipeStages(stages, lock.stages);
            return this;
        }

        public ClaimLockRuleBuilder explosionLogicAnd() {
            lock.explosionStagesLogic = "AND";
            return this;
        }

        public ClaimLockRuleBuilder explosionLogicOr() {
            lock.explosionStagesLogic = "OR";
            return this;
        }

        public ClaimLockRuleBuilder explosionStages(Object stages) {
            fillWorldStages(stages, lock.explosionStages);
            return this;
        }

        public ClaimLockRuleBuilder explosion_stages(Object stages) {
            return explosionStages(stages);
        }

        public ClaimLockRuleBuilder message(String message) {
            lock.messageSpec = null;
            lock.message = message == null ? "" : message;
            return this;
        }

        /**
         * Advanced claim message ({@code IskaLib.message()} builder): stores the full spec
         * (text + color + channel + target). Set {@code .display()} explicitly — legacy
         * verb defaults (action bar) do not apply to the builder.
         */
        public ClaimLockRuleBuilder message(net.unfamily.iskalib.text.MessageBuilder message) {
            lock.messageSpec = message == null ? null : message.toSpec();
            return this;
        }

        public ClaimLockRuleBuilder visible(boolean visible) {
            lock.visible = visible;
            lock.visibleSet = true;
            return this;
        }

        private void commit() {
            if (id.isBlank()) {
                return;
            }
            StageClaimHandler.putScriptLockRule(id, lock);
        }
    }

    public static final class ClaimRestrictBuilder {
        private String explicitId;
        private final StageClaimRule rule = new StageClaimRule();
        private final List<StageCondition> explosionStages = new ArrayList<>();
        private String explosionStagesLogic = "AND";
        private boolean enqueued;

        ClaimRestrictBuilder() {
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        public ClaimRestrictBuilder id(String id) {
            this.explicitId = id;
            return this;
        }

        public ClaimRestrictBuilder rule(String ruleId) {
            rule.ruleId = ruleId == null ? "" : ruleId.trim();
            return this;
        }

        public ClaimRestrictBuilder claim(String claimId) {
            rule.claimId = claimId == null ? "" : claimId.trim();
            return this;
        }

        public ClaimRestrictBuilder logicAnd() {
            rule.stagesLogic = "AND";
            return this;
        }

        public ClaimRestrictBuilder logicOr() {
            rule.stagesLogic = "OR";
            return this;
        }

        public ClaimRestrictBuilder stages(Object stages) {
            KubeStageMaps.fillRecipeStages(stages, rule.stages);
            return this;
        }

        public ClaimRestrictBuilder explosionLogicAnd() {
            explosionStagesLogic = "AND";
            return this;
        }

        public ClaimRestrictBuilder explosionLogicOr() {
            explosionStagesLogic = "OR";
            return this;
        }

        public ClaimRestrictBuilder explosionStages(Object stages) {
            fillWorldStages(stages, explosionStages);
            return this;
        }

        public ClaimRestrictBuilder explosion_stages(Object stages) {
            return explosionStages(stages);
        }

        public ClaimRestrictBuilder message(String message) {
            rule.messageSpec = null;
            rule.message = message == null ? "" : message;
            return this;
        }

        /**
         * Advanced claim message ({@code IskaLib.message()} builder): stores the full spec
         * (text + color + channel + target). Ignored when {@code .rule(id)} points at a named
         * rule (that rule's message wins).
         */
        public ClaimRestrictBuilder message(net.unfamily.iskalib.text.MessageBuilder message) {
            rule.messageSpec = message == null ? null : message.toSpec();
            return this;
        }

        public ClaimRestrictBuilder visible(boolean visible) {
            rule.visible = visible;
            return this;
        }

        private void commit() {
            if (rule.claimId == null || rule.claimId.isBlank()) {
                LOGGER.warn("Skipping Kube claim restrict without .claim(id)");
                return;
            }
            String id = explicitId != null && !explicitId.isBlank()
                    ? explicitId
                    : ScriptIdAllocator.allocate("claim", fingerprint(), StageClaimHandler::hasRuleId);
            rule.explosionStagesLogic = explosionStagesLogic;
            rule.explosionStages.clear();
            rule.explosionStages.addAll(explosionStages);
            StageClaimHandler.putScriptRule(id, rule);
            attachImplicitExplosions(id, rule, explosionStages, explosionStagesLogic);
        }

        private static void attachImplicitExplosions(
                String id,
                StageClaimRule rule,
                List<StageCondition> explosionStages,
                String explosionStagesLogic) {
            if (rule.ruleId != null && !rule.ruleId.isBlank() || explosionStages.isEmpty()) {
                return;
            }
            StageClaimLockRule existing = StageClaimHandler.getLockRule(id);
            if (existing == null) {
                StageClaimLockRule lock = new StageClaimLockRule();
                lock.id = id;
                lock.stagesLogic = rule.stagesLogic;
                lock.stages.addAll(rule.stages);
                lock.explosionStagesLogic = explosionStagesLogic;
                lock.explosionStages.addAll(explosionStages);
                lock.message = rule.message;
                lock.messageSpec = rule.messageSpec;
                StageClaimHandler.putScriptLockRule(id, lock);
                return;
            }
            existing.explosionStages.addAll(explosionStages);
            existing.explosionStagesLogic = explosionStagesLogic;
        }

        private String fingerprint() {
            List<String> parts = new ArrayList<>();
            parts.add(rule.stagesLogic);
            parts.add(rule.claimId);
            parts.add(rule.ruleId);
            for (StageCondition c : rule.stages) {
                parts.add(c.stageType + ":" + c.stage + ":" + c.is);
            }
            return ScriptIdAllocator.fingerprint(parts.toArray(String[]::new));
        }
    }

    static void fillWorldStages(Object raw, List<StageCondition> out) {
        out.clear();
        if (!(raw instanceof Collection<?> col)) {
            return;
        }
        for (Object o : col) {
            if (!(o instanceof Map<?, ?> map)) {
                continue;
            }
            StageCondition c = new StageCondition();
            Object type = map.get("stage_type");
            c.stageType = type == null ? "world" : type.toString().trim().toLowerCase(Locale.ROOT);
            Object stage = map.get("stage");
            c.stage = stage == null ? "" : stage.toString().trim();
            Object is = map.get("is");
            c.is = is instanceof Boolean b && b;
            String norm = "team_player".equals(c.stageType) ? "team" : c.stageType;
            if (!"world".equals(norm)) {
                LOGGER.warn("Ignoring non-world explosion stage {}:{}", c.stageType, c.stage);
                continue;
            }
            c.stageType = "world";
            out.add(c);
        }
    }
}

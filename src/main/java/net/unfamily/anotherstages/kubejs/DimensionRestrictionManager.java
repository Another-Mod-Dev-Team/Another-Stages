package net.unfamily.anotherstages.kubejs;

import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.dimension.StageDimensionHandler;
import net.unfamily.anotherstages.dimension.StageDimensionRule;
import net.unfamily.anotherstages.recipe.StageCondition;

import java.util.ArrayList;
import java.util.List;

/** {@code AnotherStages.dimensions.restrict()…} */
public final class DimensionRestrictionManager {
    public DimensionRestrictBuilder restrict() {
        return new DimensionRestrictBuilder();
    }

    public static final class DimensionRestrictBuilder {
        private String explicitId;
        private final StageDimensionRule rule = new StageDimensionRule();
        private boolean enqueued;

        DimensionRestrictBuilder() {
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        public DimensionRestrictBuilder id(String id) {
            this.explicitId = id;
            return this;
        }

        /**
         * Conflict resolution when several rules lock the same dimension.
         * Higher value wins for the exclusive message; default {@code 0}.
         */
        public DimensionRestrictBuilder priority(int priority) {
            rule.priority = priority;
            return this;
        }

        public DimensionRestrictBuilder logicAnd() {
            rule.stagesLogic = "AND";
            return this;
        }

        public DimensionRestrictBuilder logicOr() {
            rule.stagesLogic = "OR";
            return this;
        }

        public DimensionRestrictBuilder stages(Object stages) {
            KubeStageMaps.fillRecipeStages(stages, rule.stages);
            return this;
        }

        public DimensionRestrictBuilder dimensions(Object dimensions) {
            rule.dimensions.clear();
            rule.dimensions.addAll(KubeStageMaps.stringList(dimensions));
            return this;
        }

        /**
         * Optional return dimension when the origin is missing, locked, or a re-entry loop.
         * Blank / omitted keeps the implicit overworld last resort.
         */
        public DimensionRestrictBuilder fallback(String fallback) {
            rule.fallback = fallback == null ? "" : fallback.trim();
            return this;
        }

        /**
         * {@code true} = inherit default lang key; {@code false} = use blank string
         * (runtime still falls back to the default dimension locked message).
         */
        public DimensionRestrictBuilder message(boolean useDefault) {
            rule.messageComponent = null;
            rule.messageSpec = null;
            rule.message = useDefault ? StageDimensionRule.DEFAULT_MESSAGE : "";
            return this;
        }

        /**
         * Lang key (dotted, no spaces) or literal string.
         * Empty / omitted → default {@link StageDimensionRule#DEFAULT_MESSAGE} at resolve time.
         */
        public DimensionRestrictBuilder message(String message) {
            rule.messageComponent = null;
            rule.messageSpec = null;
            if (message != null) {
                rule.message = message;
            }
            return this;
        }

        /** Formatted Kube {@code Text}/{@code Component}; takes priority over string. */
        public DimensionRestrictBuilder message(Component component) {
            rule.messageSpec = null;
            if (component != null) {
                rule.messageComponent = component;
            }
            return this;
        }

        /**
         * Advanced message ({@code IskaLib.message()} builder): stores the full spec
         * (text + color + channel + target). Set {@code .display()} explicitly — legacy
         * verb defaults (action bar) do not apply to the builder.
         */
        public DimensionRestrictBuilder message(net.unfamily.iskalib.text.MessageBuilder message) {
            rule.messageComponent = null;
            rule.message = "";
            rule.messageSpec = message == null ? null : message.toSpec();
            return this;
        }

        private void commit() {
            if (rule.dimensions.isEmpty()) {
                return;
            }
            String id = explicitId != null && !explicitId.isBlank()
                    ? explicitId
                    : ScriptIdAllocator.allocate("dimension", fingerprint(), StageDimensionHandler::hasRuleId);
            StageDimensionHandler.putScriptRule(id, rule);
        }

        private String fingerprint() {
            List<String> parts = new ArrayList<>();
            parts.add(rule.stagesLogic);
            parts.add("priority=" + rule.priority);
            parts.add(rule.message);
            parts.add(rule.fallback);
            parts.add(String.join(",", rule.dimensions));
            for (StageCondition c : rule.stages) {
                parts.add(c.stageType + ":" + c.stage + ":" + c.is);
            }
            return ScriptIdAllocator.fingerprint(parts.toArray(String[]::new));
        }
    }
}

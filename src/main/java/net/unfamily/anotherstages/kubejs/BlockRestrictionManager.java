package net.unfamily.anotherstages.kubejs;

import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.block.StageBlockHandler;
import net.unfamily.anotherstages.block.StageBlockRule;
import net.unfamily.anotherstages.recipe.StageCondition;

import java.util.ArrayList;
import java.util.List;

/** {@code AnotherStages.blocks.restrict()…} */
public final class BlockRestrictionManager {
    public BlockRestrictBuilder restrict() {
        return new BlockRestrictBuilder();
    }

    public static final class BlockRestrictBuilder {
        private String explicitId;
        private final StageBlockRule rule = new StageBlockRule();
        private boolean enqueued;

        BlockRestrictBuilder() {
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        public BlockRestrictBuilder id(String id) {
            this.explicitId = id;
            return this;
        }

        /**
         * Conflict resolution when several rules match the same block.
         * Higher value wins; default {@code 0}; ties keep registration order.
         */
        public BlockRestrictBuilder priority(int priority) {
            rule.priority = priority;
            return this;
        }

        public BlockRestrictBuilder logicAnd() {
            rule.stagesLogic = "AND";
            return this;
        }

        public BlockRestrictBuilder logicOr() {
            rule.stagesLogic = "OR";
            return this;
        }

        public BlockRestrictBuilder stages(Object stages) {
            KubeStageMaps.fillRecipeStages(stages, rule.stages);
            return this;
        }

        public BlockRestrictBuilder blocks(Object blocks) {
            rule.blocks.clear();
            rule.blocks.addAll(KubeStageMaps.stringList(blocks));
            return this;
        }

        public BlockRestrictBuilder exclude(Object exclude) {
            rule.exclude.clear();
            rule.exclude.addAll(KubeStageMaps.stringList(exclude));
            return this;
        }

        public BlockRestrictBuilder mimic(String mimic) {
            if (mimic != null && !mimic.isBlank()) {
                rule.mimic = mimic;
            }
            return this;
        }

        /**
         * {@code true} (default) = hide real mesh and draw mimic.
         * {@code false} = keep real appearance; loot still uses {@link #mimic}.
         */
        public BlockRestrictBuilder camouflage(boolean camouflage) {
            rule.camouflage = camouflage;
            return this;
        }

        public BlockRestrictBuilder unbreakable(boolean unbreakable) {
            rule.unbreakable = unbreakable;
            return this;
        }

        /**
         * When {@code true} (default): break speed and harvest/tool checks use the mimic block.
         * Prefer {@link #disableMimicMining()} to turn off.
         */
        public BlockRestrictBuilder mimicMining(boolean mimicMining) {
            rule.mimicMining = mimicMining;
            return this;
        }

        /** Explicit opt-out: keep real-block dig speed / harvest while the rule applies. */
        public BlockRestrictBuilder disableMimicMining() {
            rule.mimicMining = false;
            return this;
        }

        /**
         * DANGEROUS / best-effort: skip BlockEntity + scheduled + random ticks while the rule applies.
         * Default {@code false}. Prefer world stages; not universal for mod machines with custom loops.
         */
        public BlockRestrictBuilder stopTick(boolean stopTick) {
            rule.stopTick = stopTick;
            return this;
        }

        /**
         * {@code true} = inherit default lang key; {@code false} = silent (no action-bar).
         */
        public BlockRestrictBuilder breakMessage(boolean useDefault) {
            rule.breakMessageComponent = null;
            rule.breakMessageSpec = null;
            rule.breakMessage = useDefault ? StageBlockRule.DEFAULT_BREAK_MESSAGE : "";
            return this;
        }

        /**
         * Lang key (dotted, no spaces) or literal string. Empty / null = silent.
         */
        public BlockRestrictBuilder breakMessage(String message) {
            rule.breakMessageComponent = null;
            rule.breakMessageSpec = null;
            rule.breakMessage = message == null ? "" : message;
            return this;
        }

        /** Formatted Kube {@code Text}/{@code Component}; takes priority over string. */
        public BlockRestrictBuilder breakMessage(Component component) {
            rule.breakMessageSpec = null;
            if (component != null) {
                rule.breakMessageComponent = component;
            }
            return this;
        }

        /**
         * Advanced break message ({@code IskaLib.message()} builder): stores the full spec
         * (text + color + channel + target). Set {@code .display()} explicitly — legacy
         * verb defaults (action bar) do not apply to the builder.
         */
        public BlockRestrictBuilder breakMessage(net.unfamily.iskalib.text.MessageBuilder message) {
            rule.breakMessageComponent = null;
            rule.breakMessage = "";
            rule.breakMessageSpec = message == null ? null : message.toSpec();
            return this;
        }

        /**
         * {@code true} = inherit default lang key; {@code false} = silent (no action-bar).
         */
        public BlockRestrictBuilder interactMessage(boolean useDefault) {
            rule.interactMessageComponent = null;
            rule.interactMessageSpec = null;
            rule.interactMessage = useDefault ? StageBlockRule.DEFAULT_INTERACT_MESSAGE : "";
            return this;
        }

        /**
         * Lang key (dotted, no spaces) or literal string. Empty / null = silent.
         */
        public BlockRestrictBuilder interactMessage(String message) {
            rule.interactMessageComponent = null;
            rule.interactMessageSpec = null;
            rule.interactMessage = message == null ? "" : message;
            return this;
        }

        /** Formatted Kube {@code Text}/{@code Component}; takes priority over string. */
        public BlockRestrictBuilder interactMessage(Component component) {
            rule.interactMessageSpec = null;
            if (component != null) {
                rule.interactMessageComponent = component;
            }
            return this;
        }

        /**
         * Advanced interact message ({@code IskaLib.message()} builder): stores the full spec
         * (text + color + channel + target). Set {@code .display()} explicitly — legacy
         * verb defaults (action bar) do not apply to the builder.
         */
        public BlockRestrictBuilder interactMessage(net.unfamily.iskalib.text.MessageBuilder message) {
            rule.interactMessageComponent = null;
            rule.interactMessage = "";
            rule.interactMessageSpec = message == null ? null : message.toSpec();
            return this;
        }

        public BlockRestrictBuilder tooltip(Component component) {
            if (component != null) {
                rule.componentTooltips.add(component);
            }
            return this;
        }

        /**
         * Tooltip line from an {@code IskaLib.message()} builder: contributes text + color only
         * (channel / target are ignored — tooltips render, they do not send).
         */
        public BlockRestrictBuilder tooltip(net.unfamily.iskalib.text.MessageBuilder message) {
            if (message != null) {
                rule.componentTooltips.add(message.toTooltipComponent());
            }
            return this;
        }

        public BlockRestrictBuilder tooltips(Object tips) {
            rule.tooltips.clear();
            // Advanced single-builder form: text + color only (display / target ignored here).
            if (tips instanceof net.unfamily.iskalib.text.MessageBuilder message) {
                rule.componentTooltips.add(message.toTooltipComponent());
                return this;
            }
            rule.tooltips.clear();
            rule.tooltips.addAll(KubeStageMaps.stringList(tips));
            return this;
        }

        public BlockRestrictBuilder hideDefaultTooltips(boolean hide) {
            rule.hideDefaultTooltips = hide;
            return this;
        }

        private void commit() {
            String id = explicitId != null && !explicitId.isBlank()
                    ? explicitId
                    : ScriptIdAllocator.allocate("block", fingerprint(), StageBlockHandler::hasRuleId);
            StageBlockHandler.putScriptRule(id, rule);
        }

        private String fingerprint() {
            List<String> parts = new ArrayList<>();
            parts.add(rule.stagesLogic);
            parts.add("priority=" + rule.priority);
            parts.add(rule.mimic);
            parts.add(String.valueOf(rule.camouflage));
            parts.add(String.valueOf(rule.unbreakable));
            parts.add(String.valueOf(rule.mimicMining));
            parts.add(String.valueOf(rule.stopTick));
            parts.add(String.join(",", rule.blocks));
            parts.add(String.join(",", rule.exclude));
            for (StageCondition c : rule.stages) {
                parts.add(c.stageType + ":" + c.stage + ":" + c.is);
            }
            return ScriptIdAllocator.fingerprint(parts.toArray(String[]::new));
        }
    }
}

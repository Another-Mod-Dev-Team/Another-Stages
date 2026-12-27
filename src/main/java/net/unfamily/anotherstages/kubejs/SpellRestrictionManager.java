package net.unfamily.anotherstages.kubejs;

import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.spell.StageSpellHandler;
import net.unfamily.anotherstages.spell.StageSpellRule;
import net.unfamily.iskalib.text.MessageBuilder;
import net.unfamily.iskalib.text.MessageSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code AnotherStages.spells.restrict()…} — spell / spell-part stage rules.
 * Parity with {@code RecipeRestrictionManager}: id, mods scoping, priority, stage
 * logic, matchers, action, block_encoding, and full message control.
 */
public final class SpellRestrictionManager {
    public SpellRestrictBuilder restrict() {
        return new SpellRestrictBuilder();
    }

    public static final class SpellRestrictBuilder {
        private String explicitId;
        private final StageSpellRule rule = new StageSpellRule();
        private boolean enqueued;

        SpellRestrictBuilder() {
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        public SpellRestrictBuilder id(String id) {
            this.explicitId = id;
            return this;
        }

        /**
         * Conflict resolution when several rules match the same cast (feedback + action).
         * Higher value wins; default {@code 0}; ties keep registration order (block_cast wins).
         */
        public SpellRestrictBuilder priority(int priority) {
            rule.priority = priority;
            return this;
        }

        public SpellRestrictBuilder logicAnd() {
            rule.stagesLogic = "AND";
            return this;
        }

        public SpellRestrictBuilder logicOr() {
            rule.stagesLogic = "OR";
            return this;
        }

        /**
         * Spell-system scoping ({@code ["irons_spellbooks"]}, {@code ["ars_nouveau"]}, …).
         * Bare ids in {@link #spells(Object)} resolve only inside these mods; a rule
         * without scope matches every system but must use fully-qualified ids.
         */
        public SpellRestrictBuilder mod(String mod) {
            rule.mods.clear();
            rule.mods.addAll(KubeStageMaps.stringList(mod));
            return this;
        }

        public SpellRestrictBuilder mods(Object mods) {
            rule.mods.clear();
            rule.mods.addAll(KubeStageMaps.stringList(mods));
            return this;
        }

        public SpellRestrictBuilder stages(Object stages) {
            KubeStageMaps.fillSpellStages(stages, rule.stages);
            return this;
        }

        /** Spell matchers: full ids, bare ids (within {@link #mods(Object)}), {@code @mod}, {@code regex:}. */
        public SpellRestrictBuilder spells(Object spells) {
            rule.spells.clear();
            rule.spells.addAll(KubeStageMaps.stringList(spells));
            return this;
        }

        /** Iron's school matchers ({@code irons_spellbooks:fire}). */
        public SpellRestrictBuilder schools(Object schools) {
            rule.schools.clear();
            rule.schools.addAll(KubeStageMaps.stringList(schools));
            return this;
        }

        /** Negative matchers; exclusion always wins over {@link #spells(Object)}. */
        public SpellRestrictBuilder excludeSpells(Object exclude) {
            rule.excludeSpells.clear();
            rule.excludeSpells.addAll(KubeStageMaps.stringList(exclude));
            return this;
        }

        /** Default action: cancel the whole cast when any locked part/spell matches. */
        public SpellRestrictBuilder actionBlockCast() {
            rule.action = StageSpellHandler.ACTION_BLOCK_CAST;
            return this;
        }

        /**
         * AN/AML only: remove locked parts, cast the remainder (empty result cancels).
         * Whole-spell systems (Iron's) degrade to {@code block_cast}.
         */
        public SpellRestrictBuilder actionStripCast() {
            rule.action = StageSpellHandler.ACTION_STRIP_CAST;
            return this;
        }

        /** Also block inscribe / compose / learn (default true). */
        public SpellRestrictBuilder blockEncoding() {
            rule.blockEncoding = true;
            return this;
        }

        /** Cast-gating only: encoding / learning stays allowed. */
        public SpellRestrictBuilder allowEncoding() {
            rule.blockEncoding = false;
            return this;
        }

        /** Legacy string (dotted = lang key), rich {@link Component}, or {@code IskaLib.message()} builder. */
        public SpellRestrictBuilder message(String message) {
            rule.messageComponent = null;
            rule.messageSpec = MessageSpec.fromLegacyString(message == null ? "" : message);
            return this;
        }

        public SpellRestrictBuilder message(Component component) {
            rule.messageSpec = null;
            if (component != null) {
                rule.messageComponent = component;
            }
            return this;
        }

        /**
         * Advanced form ({@code IskaLib.message()}): full spec — text + color + channel
         * + target. Set {@code .display()} explicitly; the builder defaults to chat while
         * the legacy verb defaults to the action bar.
         */
        public SpellRestrictBuilder message(MessageBuilder message) {
            rule.messageComponent = null;
            rule.messageSpec = message == null ? null : message.toSpec();
            return this;
        }

        /**
         * Convenience mutator on the rule's MessageSpec (creates a legacy-spec fallback
         * when only color/display/target are set). Natively-colored Components win.
         */
        public SpellRestrictBuilder color(String hex) {
            if (rule.messageSpec == null) {
                rule.messageSpec = MessageSpec.fromLegacyString("message.another_stages.spell_locked");
            }
            rule.messageSpec = recolor(rule.messageSpec, hex);
            return this;
        }

        /** Channel mutator on the rule's MessageSpec: {@code chat} / {@code action_bar} / {@code title}. */
        public SpellRestrictBuilder display(String channel) {
            if (rule.messageSpec == null) {
                rule.messageSpec = MessageSpec.fromLegacyString("message.another_stages.spell_locked");
            }
            rule.messageSpec = redisplay(rule.messageSpec, channel);
            return this;
        }

        /** Target selector mutator on the rule's MessageSpec (default: the caster). */
        public SpellRestrictBuilder target(String selector) {
            if (rule.messageSpec == null) {
                rule.messageSpec = MessageSpec.fromLegacyString("message.another_stages.spell_locked");
            }
            rule.messageSpec = retarget(rule.messageSpec, selector);
            return this;
        }

        private static MessageSpec recolor(MessageSpec spec, @Nullable String hex) {
            int rgb = hex == null || hex.isBlank()
                    ? 0xFFFFFF
                    : MessageSpec.parseRgb(hex, null, "spells.restrict().color");
            return new MessageSpec(
                    spec.target(), spec.distance(), rgb, true,
                    spec.channel(), spec.text(), spec.textMode(), spec.component());
        }

        private static MessageSpec redisplay(MessageSpec spec, @Nullable String channel) {
            MessageSpec.Channel ch = MessageSpec.parseChannel(
                    channel, null, "spells.restrict().display", MessageSpec.Channel.CHAT);
            return new MessageSpec(
                    spec.target(), spec.distance(), spec.rgb(), spec.applyColor(),
                    ch, spec.text(), spec.textMode(), spec.component());
        }

        private static MessageSpec retarget(MessageSpec spec, @Nullable String selector) {
            String target = selector == null || selector.isBlank() ? "@s" : selector.trim();
            return new MessageSpec(
                    target, spec.distance(), spec.rgb(), spec.applyColor(),
                    spec.channel(), spec.text(), spec.textMode(), spec.component());
        }

        private void commit() {
            String id = explicitId != null && !explicitId.isBlank()
                    ? explicitId
                    : ScriptIdAllocator.allocate("spell", fingerprint(), StageSpellHandler::hasRuleId);
            StageSpellHandler.putScriptRule(id, rule);
        }

        private String fingerprint() {
            List<String> parts = new ArrayList<>();
            parts.add(rule.stagesLogic);
            parts.add("priority=" + rule.priority);
            parts.add(rule.action);
            parts.add("encoding=" + rule.blockEncoding);
            parts.add(String.join(",", rule.mods));
            parts.add(String.join(",", rule.spells));
            parts.add(String.join(",", rule.schools));
            parts.add(String.join(",", rule.excludeSpells));
            for (StageSpellRule.SpellStageCondition c : rule.stages) {
                parts.add(c.stageType + ":" + c.stage + ":" + c.is);
            }
            if (rule.messageSpec != null) {
                parts.add("msg=" + rule.messageSpec.text()
                        + "|" + rule.messageSpec.channel()
                        + "|" + rule.messageSpec.target());
            }
            return ScriptIdAllocator.fingerprint(parts.toArray(String[]::new));
        }
    }
}

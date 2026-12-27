package net.unfamily.anotherstages.spell;

import net.minecraft.network.chat.Component;
import net.unfamily.iskalib.text.MessageSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * One restriction rule from a {@code stage_spell} JSON file or KubeJS builder.
 * Mirrors {@code StageRecipeRule} semantics: stages + logic + priority + matchers.
 * <p>
 * {@code mods} is the scoping / collision guard: each integration evaluates only rules
 * scoped to its mod id, so an Iron's-scoped rule can never fire on an Ars Nouveau part
 * and vice versa even when two mods ship colliding spell ids. Bare ids are resolved
 * only inside the scoped mods; a rule without scope cannot use bare ids (load warning).
 *
 * <p>Since Another Stages {@code 1.1.0.0.0}.
 */
public final class StageSpellRule {
    /** Spell system mod ids this rule applies to (empty = every system). */
    public List<String> mods = new ArrayList<>();
    public String stagesLogic = "AND";
    /** Conditions shared with the recipe system: player / team / world stage checks. */
    public List<SpellStageCondition> stages = new ArrayList<>();
    /**
     * Higher wins when several rules match the same cast (feedback + action resolution).
     * Lock applies if any stage-active rule matches. Default {@code 0}.
     */
    public int priority = 0;
    /** Spell matchers: full ids, bare ids (resolved within {@link #mods}), {@code @mod}, {@code regex:}. */
    public List<String> spells = new ArrayList<>();
    /** Iron's-only school matchers ({@code irons_spellbooks:fire}). */
    public List<String> schools = new ArrayList<>();
    /** Negative matchers; exclusion always wins over {@link #spells}. */
    public List<String> excludeSpells = new ArrayList<>();
    /** {@code block_cast} (default, cancel) or {@code strip_cast} (AN/AML remove locked parts). */
    public String action = "block_cast";
    /**
     * Independent axis: when true (default) locked parts/spells also cannot be inscribed,
     * composed, or learned. Applies to both {@code block_cast} and {@code strip_cast}.
     */
    public boolean blockEncoding = true;
    /** Feedback message (Library MessageSpec; legacy string accepted via {@code parseFlexible}). */
    @Nullable
    public MessageSpec messageSpec;
    /** Optional rich Kube component fallback when no MessageSpec is set. */
    @Nullable
    public Component messageComponent;

    /** Condition entry: identical to recipe {@code StageCondition}. */
    public static final class SpellStageCondition {
        public String stageType = "player";
        public String stage = "";
        /** Lock while stage is missing when false (default); lock while present when true. */
        public boolean is = false;
    }
}

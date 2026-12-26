package net.unfamily.anotherstages.kubejs;

import net.unfamily.anotherstages.item.curio.CurioRuntimeRules;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code AnotherStagesEvents.restrictions(e => e.curioRuntime(...))} manager — the
 * "Curio stage runtime".
 *
 * <p>Verbs per rule: {@code target(item-id)} starts a rule for an existing item
 * (vanilla, KubeJS, ContentTweaker, another mod — AS does not validate it is a Curio),
 * {@code equip(stage|array, add = true, log = false)}, {@code unequip(stage|array, add = false, log = false)}.
 * {@code add} defaults differ per method ({@code true} on equip, {@code false} on unequip);
 * {@code log} defaults {@code false} in both and must be set {@code true} explicitly to log.
 * Duplicate target overwrites the same item-id (manager-style last-wins).</p>
 */
public final class CurioRuntimeRestrictionManager {
    public CurioRuntimeBuilder target(String itemId) {
        return new CurioRuntimeBuilder(itemId);
    }

    public static final class CurioRuntimeBuilder {
        private final String target;
        private final List<CurioRuntimeRules.StageAction> equip = new ArrayList<>();
        private final List<CurioRuntimeRules.StageAction> unequip = new ArrayList<>();
        private boolean enqueued;

        CurioRuntimeBuilder(String itemId) {
            this.target = itemId == null ? "" : itemId.trim();
            enqueue();
        }

        private void enqueue() {
            if (enqueued) {
                return;
            }
            enqueued = true;
            PendingScriptRestrictions.enqueue(this::commit);
        }

        /** Adds equip action(s). {@code add} defaults true; list form shares the flag. */
        public CurioRuntimeBuilder equip(Object stages, boolean add, boolean log) {
            for (String stage : KubeStageMaps.stringList(stages)) {
                equip.add(new CurioRuntimeRules.StageAction(stage, add, log));
            }
            return this;
        }

        /** Convenience overload: equip(stage|array) = equip(..., true, false). */
        public CurioRuntimeBuilder equip(Object stages) {
            return equip(stages, true, false);
        }

        /** Convenience overload: equip(stage|array, add). */
        public CurioRuntimeBuilder equip(Object stages, boolean add) {
            return equip(stages, add, false);
        }

        /** Adds unequip action(s). {@code add} defaults false; list form shares the flag. */
        public CurioRuntimeBuilder unequip(Object stages, boolean add, boolean log) {
            for (String stage : KubeStageMaps.stringList(stages)) {
                unequip.add(new CurioRuntimeRules.StageAction(stage, add, log));
            }
            return this;
        }

        /** Convenience overload: unequip(stage|array) = unequip(..., false, false). */
        public CurioRuntimeBuilder unequip(Object stages) {
            return unequip(stages, false, false);
        }

        /** Convenience overload: unequip(stage|array, add). */
        public CurioRuntimeBuilder unequip(Object stages, boolean add) {
            return unequip(stages, add, false);
        }

        private void commit() {
            if (target.isEmpty() || (equip.isEmpty() && unequip.isEmpty())) {
                return;
            }
            CurioRuntimeRules.putScriptRule(
                    new CurioRuntimeRules.CurioRuntimeRule(target, List.copyOf(equip), List.copyOf(unequip)));
        }
    }
}

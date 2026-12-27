package net.unfamily.anotherstages.compat.ironsspells;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Extracts spell ids from Iron's item stacks (scrolls, spellbooks, imbued items)
 * via {@link ISpellContainer}. Bare ids are normalized to {@code irons_spellbooks:path}.
 */
public final class IronSpellItemIds {
    private IronSpellItemIds() {}

    /** Spell ids stored on the stack; empty when the stack is not a spell container. */
    public static List<String> idsOf(@Nullable ItemStack stack) {
        List<String> out = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return out;
        }
        try {
            if (!ISpellContainer.isSpellContainer(stack)) {
                return out;
            }
            ISpellContainer container = ISpellContainer.get(stack);
            if (container == null) {
                return out;
            }
            for (SpellSlot slot : container.getAllSpells()) {
                if (slot == null) {
                    continue;
                }
                SpellData data = null;
                try {
                    data = container.getSpellAtIndex(slot.index());
                } catch (Throwable ignored) {
                    // fall through to slot spell
                }
                if (data != null && data.getSpell() != null) {
                    out.add(normalize(data.getSpell().getSpellId()));
                } else if (slot.getSpell() != null) {
                    out.add(normalize(slot.getSpell().getSpellId()));
                }
            }
        } catch (Throwable ignored) {
            // Integration must never crash item handling
        }
        return out;
    }

    /** Normalize an Iron's spell id to {@code irons_spellbooks:path}. */
    @Nullable
    public static String normalize(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String id = raw.trim();
        if (id.indexOf(':') >= 0) {
            return id;
        }
        return "irons_spellbooks:" + id;
    }
}

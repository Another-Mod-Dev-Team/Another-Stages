package net.unfamily.anotherstages.compat.ironsspells;

import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.spell.SpellStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Iron's inscription table client presentation: is the spell in a book slot
 * stage-locked on the encode axis (grayed slot + block in {@code setSelectedIndex}
 * is not needed — selection alone is harmless — but the Inscribe button path is
 * refused server-side; here we only flag for the overlay renderer).
 */
public final class IronSpellbookClientGate {
    private IronSpellbookClientGate() {}

    /** True when this slot's spell is stage-locked (encode axis) for the local player. */
    public static boolean slotLocked(@Nullable SpellSlot slot) {
        if (slot == null || slot.getSpell() == null) {
            return false;
        }
        String spellId = slot.getSpell().getSpellId();
        String normalized = IronSpellbooksStageGate.normalizeSpellId(spellId);
        if (normalized == null) {
            return false;
        }
        return net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlockedFor(
                SpellStageGate.MOD_IRONS, null, null, List.of(normalized));
    }

    /** Overlay tooltip for a locked slot. */
    public static Component lockedTooltip() {
        return Component.translatable("message.another_stages.spell_locked");
    }
}

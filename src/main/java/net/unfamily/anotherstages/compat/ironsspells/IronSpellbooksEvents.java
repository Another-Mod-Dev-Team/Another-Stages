package net.unfamily.anotherstages.compat.ironsspells;

import io.redspace.ironsspellbooks.api.events.InscribeSpellEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Server-bus listeners for Iron's Spells 'n Spellbooks:
 * {@link SpellPreCastEvent} (cast lock) and {@link InscribeSpellEvent}
 * (Inscription Table, {@code block_encoding} axis).
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class IronSpellbooksEvents {
    private IronSpellbooksEvents() {}

    @SubscribeEvent
    public static void onSpellPreCast(SpellPreCastEvent event) {
        IronSpellbooksStageGate.onSpellPreCast(event);
    }

    @SubscribeEvent
    public static void onInscribeSpell(InscribeSpellEvent event) {
        if (event.isCanceled()) {
            return;
        }
        var spellData = event.getSpellData();
        if (spellData == null || spellData.getSpell() == null) {
            return;
        }
        String spellId = spellData.getSpell().getSpellId();
        if (IronSpellbooksStageGate.inscriptionBlocked(
                event.getEntity(), spellId, event.getEntity().level())) {
            event.setCanceled(true);
        }
    }
}

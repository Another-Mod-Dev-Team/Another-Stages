package net.unfamily.anotherstages.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.event.SpellCastEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Server-bus listener for Ars Magica: Legacy: {@link SpellCastEvent.Pre}
 * (whole-cast gate + cancellation message). {@code SpellPartCastEvent} is not
 * listened to: it fires after execution and is not cancellable on the 1.7.0 pin.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class ArsMagicaLegacySpellEvents {
    private ArsMagicaLegacySpellEvents() {}

    @SubscribeEvent
    public static void onSpellCastPre(SpellCastEvent.Pre event) {
        ArsMagicaLegacySpellGate.onSpellCastPre(event);
    }
}

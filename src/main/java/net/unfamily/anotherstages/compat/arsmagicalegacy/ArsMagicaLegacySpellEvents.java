package net.unfamily.anotherstages.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.event.SpellCastEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Fallback bus listener for {@link SpellCastEvent.Pre}. The 26.1.2 AML pin builds Pre
 * inside {@code SpellHelperImpl.cast} and never posts it, so the live lock is
 * {@code SpellHelperImplCastMixin}. This listener remains in case a later build posts Pre.
 * {@code SpellPartCastEvent} is not listened to: it fires after execution and is not
 * cancellable on the installed pin.
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class ArsMagicaLegacySpellEvents {
    private ArsMagicaLegacySpellEvents() {}

    @SubscribeEvent
    public static void onSpellCastPre(SpellCastEvent.Pre event) {
        ArsMagicaLegacySpellGate.onSpellCastPre(event);
    }
}

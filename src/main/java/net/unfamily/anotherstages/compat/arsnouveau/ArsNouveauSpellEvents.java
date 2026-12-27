package net.unfamily.anotherstages.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.event.ScribesTableInteractEvent;
import com.hollingsworth.arsnouveau.api.event.SpellCastEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.unfamily.anotherstages.AnotherStages;

/**
 * Server-bus listeners for Ars Nouveau: {@link SpellCastEvent} (cast / strip gate)
 * and {@link ScribesTableInteractEvent} (block_encoding on the Scribes Table).
 */
@EventBusSubscriber(modid = AnotherStages.MOD_ID)
public final class ArsNouveauSpellEvents {
    private ArsNouveauSpellEvents() {}

    @SubscribeEvent
    public static void onSpellCast(SpellCastEvent event) {
        ArsNouveauSpellGate.onSpellCast(event);
    }

    @SubscribeEvent
    public static void onScribesTableInteract(ScribesTableInteractEvent event) {
        ArsNouveauSpellGate.onScribesTableInteract(event);
    }
}

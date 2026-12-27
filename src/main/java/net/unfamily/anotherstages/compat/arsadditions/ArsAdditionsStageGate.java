package net.unfamily.anotherstages.compat.arsadditions;

import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import net.unfamily.anotherstages.config.AsConfig;

/**
 * Gate for Ars Additions paths that are not covered by the base Ars Nouveau mixins.
 * Apparatus / Imbuement / Scribes / Crush recipes inherit {@code mixins.ars_nouveau};
 * the Enchanting Wixie Cauldron override needs its own toggle.
 */
public final class ArsAdditionsStageGate {
    private ArsAdditionsStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsAdditions() && ArsNouveauStageGate.enabled();
    }
}

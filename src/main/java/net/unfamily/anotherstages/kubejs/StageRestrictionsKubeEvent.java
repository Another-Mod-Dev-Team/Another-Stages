package net.unfamily.anotherstages.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;

/**
 * Payload for {@code AnotherStagesEvents.restrictions}.
 * Fluent managers match the legacy {@code AnotherStages.items/recipes/blocks/guis} binding surface.
 * {@code curioRuntime} registers curio stage runtime rules (equip/unequip per item id).
 */
public final class StageRestrictionsKubeEvent implements KubeEvent {
    public final ItemRestrictionManager items = new ItemRestrictionManager();
    public final RecipeRestrictionManager recipes = new RecipeRestrictionManager();
    public final BlockRestrictionManager blocks = new BlockRestrictionManager();
    public final GuiRestrictionManager guis = new GuiRestrictionManager();
    public final CurioRuntimeRestrictionManager curioRuntime = new CurioRuntimeRestrictionManager();
    public final ClaimRestrictionManager claims = new ClaimRestrictionManager();
    public final DimensionRestrictionManager dimensions = new DimensionRestrictionManager();
    public final SpellRestrictionManager spells = new SpellRestrictionManager();
}

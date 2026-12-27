package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.spell.Spell;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellIngredient;
import at.minecraftschurli.mods.arsmagicalegacy.blockentity.AltarCoreBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Crafting Altar: a locked spell part clears the active craft so ingredients are not consumed. */
@Pseudo
@Mixin(value = AltarCoreBlockEntity.class, remap = false)
public abstract class AltarCoreBlockEntityMixin {
    @Shadow(remap = false)
    private Spell spell;

    @Shadow(remap = false)
    private List<SpellIngredient> recipe;

    @Shadow(remap = false)
    private int currentIngredient;

    @Inject(method = "checkRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gateSpellCraft(CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (this.recipe != null && ArsMagicaLegacyStageGate.spellCraftBlocked(this.spell, be, be.getLevel())) {
            this.recipe = null;
            this.currentIngredient = 0;
        }
    }
}

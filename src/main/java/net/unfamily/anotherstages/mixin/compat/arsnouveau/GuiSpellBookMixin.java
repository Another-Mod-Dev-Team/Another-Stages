package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauSpellLockValidator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * GuiSpellBook: wrap both crafting validators (compose + paste) with the AS spell-lock
 * validator, so locked glyphs get a native validation error (red tooltip) and
 * {@code onGlyphClick} refuses them; {@code saveSpell} also refuses to send.
 * String {@code targets} so the annotation processor skips hierarchy analysis of the
 * client-only target; failure to apply degrades to presentation-only (server still gates).
 */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.gui.book.GuiSpellBook", remap = false)
public abstract class GuiSpellBookMixin {

    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/hollingsworth/arsnouveau/common/spell/validation/CombinedSpellValidator;<init>([Lcom/hollingsworth/arsnouveau/api/spell/ISpellValidator;)V",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private com.hollingsworth.arsnouveau.api.spell.ISpellValidator[] anotherStages$wrapValidators(
            com.hollingsworth.arsnouveau.api.spell.ISpellValidator[] validators) {
        com.hollingsworth.arsnouveau.api.spell.ISpellValidator[] out =
                new com.hollingsworth.arsnouveau.api.spell.ISpellValidator[validators.length + 1];
        System.arraycopy(validators, 0, out, 0, validators.length);
        out[validators.length] = ArsNouveauSpellLockValidator.INSTANCE;
        return out;
    }
}

package net.unfamily.anotherstages.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.ISpellValidator;
import com.hollingsworth.arsnouveau.api.spell.SpellValidationError;
import com.hollingsworth.arsnouveau.common.spell.validation.BaseSpellValidationError;
import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.spell.SpellStageGate;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-side AN validator adding one {@link SpellValidationError} per stage-locked
 * glyph. AN renders validator errors as red validation tooltips on the glyph/crafting
 * buttons and {@code GuiSpellBook.onGlyphClick} refuses buttons carrying errors, so
 * locked glyphs are visibly marked and cannot be composed client-side.
 * The server {@code PacketUpdateCasterMixin} stays authoritative (fail-closed).
 */
public final class ArsNouveauSpellLockValidator implements ISpellValidator {
    public static final ArsNouveauSpellLockValidator INSTANCE = new ArsNouveauSpellLockValidator();

    private ArsNouveauSpellLockValidator() {}

    @Override
    public @NotNull List<SpellValidationError> validate(@NotNull List<AbstractSpellPart> recipe) {
        List<SpellValidationError> errors = new ArrayList<>();
        for (int i = 0; i < recipe.size(); i++) {
            AbstractSpellPart part = recipe.get(i);
            if (part == null) {
                continue;
            }
            var id = part.getRegistryName();
            if (id == null) {
                continue;
            }
            if (net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlockedFor(
                    SpellStageGate.MOD_ARS_NOUVEAU, null, null, List.of(id.toString()))) {
                errors.add(new LockedGlyphValidationError(i, part));
            }
        }
        return errors;
    }

    /** Uses AS lang keys so the tooltip renders like native validation errors. */
    private record LockedGlyphValidationError(int position, AbstractSpellPart part)
            implements SpellValidationError {
        @Override
        public int getPosition() {
            return position;
        }

        @Override
        public AbstractSpellPart getSpellPart() {
            return part;
        }

        @Override
        public net.minecraft.network.chat.MutableComponent makeTextComponentExisting() {
            return Component.translatable(
                    "message.another_stages.spell_locked_glyph", part.getName());
        }

        @Override
        public net.minecraft.network.chat.MutableComponent makeTextComponentAdding() {
            return Component.translatable(
                    "message.another_stages.spell_locked_glyph_add", part.getName());
        }
    }
}

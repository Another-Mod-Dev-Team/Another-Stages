package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.event.SpellCastEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacySpellGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * AML 26.1.2 {@code SpellHelperImpl.cast} constructs {@code SpellCastEvent.Pre} and
 * aborts when {@code isCanceled()} is true, but it never posts Pre on the NeoForge bus
 * (only Post is posted, after execution). Wrapping that {@code isCanceled} check is the
 * live cast lock: player spell items, continuous casts, runes, and mob AI all funnel
 * through {@code SpellHelper.cast}.
 */
@Pseudo
@Mixin(targets = "at.minecraftschurli.mods.arsmagicalegacy.apiimpl.SpellHelperImpl", remap = false)
public abstract class SpellHelperImplCastMixin {

    @WrapOperation(
            method = "cast",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lat/minecraftschurli/mods/arsmagicalegacy/api/event/SpellCastEvent$Pre;isCanceled()Z"),
            remap = false,
            require = 1)
    private boolean anotherStages$gateUnpostedPre(
            SpellCastEvent.Pre event, Operation<Boolean> original) {
        ArsMagicaLegacySpellGate.onSpellCastPre(event);
        return original.call(event);
    }
}

package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.spell.Spell;
import at.minecraftschurli.mods.arsmagicalegacy.blockentity.InscriptionTableBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacySpellGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AML Inscription Table creative path (server, authoritative): refuse the
 * {@code InscriptionTableCreateSpellPacket} give-spell button when the composed spell
 * contains stage-locked parts. Survival creation does not use this packet; taking the
 * book out of the table slot is gated by {@code InscriptionTableSlotMixin}.
 */
@Pseudo
@Mixin(value = at.minecraftschurli.mods.arsmagicalegacy.packet.InscriptionTableCreateSpellPacket.class, remap = false)
public abstract class InscriptionTableCreateSpellPacketMixin {

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateCreate(net.neoforged.neoforge.network.handling.IPayloadContext context, CallbackInfo ci) {
        if (context == null || !(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level() == null || player.level().isClientSide()) {
            return;
        }
        var level = player.level();
        var pos = ((at.minecraftschurli.mods.arsmagicalegacy.packet.InscriptionTableCreateSpellPacket) (Object) this).pos();
        if (!level.isLoaded(pos)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof InscriptionTableBlockEntity table)) {
            return;
        }
        Spell spell = table.getMenuData().toSpell();
        if (ArsMagicaLegacySpellGate.inscriptionCreateBlocked(player, spell, level)) {
            ci.cancel();
        }
    }
}

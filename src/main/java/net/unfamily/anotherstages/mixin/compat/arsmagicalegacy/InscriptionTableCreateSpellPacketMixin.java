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

import java.util.List;

/**
 * AML Inscription Table (server, authoritative): refuse materializing a spell that
 * contains stage-locked parts ({@code block_encoding} axis). The composed spell is
 * rebuilt from the table's MenuData before the packet grants it, so a client cannot
 * smuggle locked parts past the GUI.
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
        if (spell == null || spell.isEmpty()) {
            return;
        }
        List<String> partIds = ArsMagicaLegacySpellGate.partIdsOf(spell, level);
        if (partIds.isEmpty()) {
            return;
        }
        if (net.unfamily.anotherstages.spell.StageSpellHandler.isEncodeBlocked(
                net.unfamily.anotherstages.spell.SpellStageGate.MOD_AML, player, level, partIds)) {
            ci.cancel();
        }
    }
}

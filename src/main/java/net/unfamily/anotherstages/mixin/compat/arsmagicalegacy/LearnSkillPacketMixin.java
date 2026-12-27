package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.packet.LearnSkillPacket;
import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyEncodeGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AML Occulus learn (server, authoritative): refuse learning a skill that unlocks a
 * stage-locked spell part ({@code block_encoding} axis). The learn request is silently
 * dropped — the client overlay already marks the skill, and the encode gate delivers
 * the rule feedback.
 */
@Pseudo
@Mixin(value = LearnSkillPacket.class, remap = false)
public abstract class LearnSkillPacketMixin {

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateLearn(net.neoforged.neoforge.network.handling.IPayloadContext context, CallbackInfo ci) {
        if (context == null || !(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level() == null || player.level().isClientSide()) {
            return;
        }
        LearnSkillPacket self = (LearnSkillPacket) (Object) this;
        if (ArsMagicaLegacyEncodeGate.learnBlocked(self.skill(), player)) {
            ci.cancel();
        }
    }
}

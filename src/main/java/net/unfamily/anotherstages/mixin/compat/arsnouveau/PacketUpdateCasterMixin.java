package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.item.ICasterTool;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractCaster;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.common.network.PacketUpdateCaster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauBookGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AN spellbook save (server, authoritative): {@code GuiSpellBook.saveSpell} posts
 * {@code PacketUpdateCaster} with the composed spell. When {@code block_encoding} locks
 * any glyph, the payload is rewritten with locked glyphs stripped before the book saves;
 * if the stripped spell becomes empty the update is dropped (book keeps its old spell).
 * The caster is the subject.
 */
@Pseudo
@Mixin(value = PacketUpdateCaster.class, remap = false)
public abstract class PacketUpdateCasterMixin {

    @Unique
    private static boolean anotherStages$processing;

    @Inject(method = "onServerReceived", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateBookSave(
            net.minecraft.server.MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        if (anotherStages$processing || player == null || player.level() == null || player.level().isClientSide()) {
            return;
        }
        PacketUpdateCaster self = (PacketUpdateCaster) (Object) this;
        Spell spell = anotherStages$spellOf(self);
        if (spell == null || !ArsNouveauBookGate.hasLockedPart(spell, player)) {
            return;
        }
        Spell stripped = ArsNouveauBookGate.stripLocked(spell, player);
        anotherStages$processing = true;
        try {
            if (stripped == null || stripped.isEmpty()) {
                // Nothing castable remains: refuse the save entirely (book keeps the old spell).
                ci.cancel();
                return;
            }
            String name = anotherStages$nameOf(self);
            boolean mainHand = anotherStages$mainHandOf(self);
            InteractionHand hand = mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack book = player.getItemInHand(hand);
            if (!(book.getItem() instanceof ICasterTool)) {
                return;
            }
            AbstractCaster<?> caster = SpellCasterRegistry.from(book);
            if (caster == null) {
                return;
            }
            int slot = anotherStages$slotOf(self);
            var mutable = caster.getSpell(slot).mutable();
            mutable.setRecipe(new java.util.ArrayList<>(stripped.unsafeList()));
            caster.setCurrentSlot(slot);
            caster.setSpell(mutable.immutable(), slot);
            caster.setSpellName(name, slot);
            caster.saveToStack(book);
            // Refresh the open client GUI with the sanitized book.
            com.hollingsworth.arsnouveau.common.network.Networking.sendToPlayerClient(
                    new com.hollingsworth.arsnouveau.common.network.PacketUpdateBookGUI(book), player);
            // Vanilla handler already ran its slot/name logic on the original payload only
            // if we did not cancel; skip it entirely — we applied the sanitized save above.
            ci.cancel();
        } finally {
            anotherStages$processing = false;
        }
    }

    @Unique
    private static Spell anotherStages$spellOf(PacketUpdateCaster packet) {
        try {
            var f = PacketUpdateCaster.class.getDeclaredField("spellRecipe");
            f.setAccessible(true);
            return (Spell) f.get(packet);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private static int anotherStages$slotOf(PacketUpdateCaster packet) {
        try {
            var f = PacketUpdateCaster.class.getDeclaredField("cast_slot");
            f.setAccessible(true);
            return f.getInt(packet);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @Unique
    private static String anotherStages$nameOf(PacketUpdateCaster packet) {
        try {
            var f = PacketUpdateCaster.class.getDeclaredField("spellName");
            f.setAccessible(true);
            return (String) f.get(packet);
        } catch (Throwable ignored) {
            return "";
        }
    }

    @Unique
    private static boolean anotherStages$mainHandOf(PacketUpdateCaster packet) {
        try {
            var f = PacketUpdateCaster.class.getDeclaredField("mainHand");
            f.setAccessible(true);
            return f.getBoolean(packet);
        } catch (Throwable ignored) {
            return true;
        }
    }
}

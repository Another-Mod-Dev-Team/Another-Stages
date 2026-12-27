package net.unfamily.anotherstages.mixin.compat.ironsspells;

import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.unfamily.anotherstages.compat.ironsspells.IronSpellbookClientGate;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Iron's Inscription Table (client): draw the stage-lock overlay over spell slots whose
 * spell is stage-locked (encode axis). The server {@code clickMenuButton} path already
 * refuses inscription via {@code InscribeSpellEvent} — this is presentation only.
 * {@code SpellSlotInfo} is package-private, so its fields are read reflectively.
 */
@Pseudo
@Mixin(value = InscriptionTableScreen.class, remap = false)
public abstract class InscriptionTableScreenMixin {

    @Shadow(remap = false)
    protected int leftPos;

    @Shadow(remap = false)
    protected int topPos;

    @Inject(method = "renderSpellSlot", at = @At("TAIL"), remap = false)
    private void anotherStages$renderLockOverlay(
            GuiGraphics guiGraphics,
            net.minecraft.world.phys.Vec2 pos,
            int mouseX,
            int mouseY,
            int renderTag,
            Object info,
            CallbackInfo ci) {
        SpellSlot slot = spellSlotOf(info);
        if (slot == null || !IronSpellbookClientGate.slotLocked(slot)) {
            return;
        }
        if (pos == null) {
            return;
        }
        int x = this.leftPos + (int) pos.x;
        int y = this.topPos + (int) pos.y;
        // Gray wash + lock mark, matching the AS stage_locking presentation.
        guiGraphics.fill(x - 9, y - 9, x + 9, y + 9, 0x88555555);
        guiGraphics.drawString(
                net.minecraft.client.Minecraft.getInstance().font,
                "\uD83D\uDD12",
                x - 5,
                y - 5,
                0xFFFFFF,
                false);
    }

    @Nullable
    private static SpellSlot spellSlotOf(@Nullable Object info) {
        if (info == null) {
            return null;
        }
        try {
            var f = info.getClass().getField("spellSlot");
            return (SpellSlot) f.get(info);
        } catch (Throwable ignored) {
            return null;
        }
    }
}

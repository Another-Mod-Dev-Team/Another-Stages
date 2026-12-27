package net.unfamily.anotherstages.mixin.compat.ironsspells;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.ironsspells.IronMachineGate;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Scroll Forge: locked spells never produce a scroll (result slot stays empty — silent,
 * authoritative) and quick-move attempts on a locked result are refused with feedback.
 * The interacting player is the subject (player-interactive machine, no MachineOwners).
 */
@Pseudo
@Mixin(value = ScrollForgeMenu.class, remap = false)
public abstract class ScrollForgeMenuMixin {

    /** Result production: cancel so a locked spell never materializes. */
    @Inject(method = "setupResultSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateSetup(AbstractSpell spell, CallbackInfo ci) {
        if (spell == null || spell.getSpellId() == null) {
            return;
        }
        ServerPlayer player = viewerOf(thisMenu());
        if (player == null || player.level() == null || player.level().isClientSide()) {
            return;
        }
        if (IronMachineGate.scrollForgeBlocked(player, player.level(), spell.getSpellId())) {
            ci.cancel();
        }
    }

    /** Shift-click take path: player is available, feedback delivered when blocked. */
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateQuickMove(
            Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (player == null || player.level() == null || player.level().isClientSide()) {
            return;
        }
        ScrollForgeMenu menu = thisMenu();
        SlotRef result = resultSlotOf(menu);
        if (result == null || result.index() != index) {
            return;
        }
        ItemStack resultStack = result.stack();
        var ids = net.unfamily.anotherstages.compat.ironsspells.IronSpellItemIds.idsOf(resultStack);
        if (ids.isEmpty()) {
            return;
        }
        if (IronMachineGate.scrollForgeBlocked(player, player.level(), ids.getFirst())) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    private ScrollForgeMenu thisMenu() {
        return (ScrollForgeMenu) (Object) this;
    }

    /** Best-effort viewer resolution (menu has no player field on 1.21.1). */
    @Nullable
    private static ServerPlayer viewerOf(ScrollForgeMenu menu) {
        try {
            if (menu.blockEntity != null
                    && menu.blockEntity.getLevel() != null
                    && !menu.blockEntity.getLevel().isClientSide()) {
                for (Player p : menu.blockEntity.getLevel().players()) {
                    if (p instanceof ServerPlayer sp && sp.containerMenu == menu) {
                        return sp;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Slot index without compile-time coupling to vanilla Slot internals beyond containerMenu. */
    private record SlotRef(int index, ItemStack stack) {}

    @Nullable
    private static SlotRef resultSlotOf(ScrollForgeMenu menu) {
        try {
            var slot = menu.getResultSlot();
            if (slot == null) {
                return null;
            }
            return new SlotRef(slot.getContainerSlot(), slot.getItem());
        } catch (Throwable ignored) {
            return null;
        }
    }
}

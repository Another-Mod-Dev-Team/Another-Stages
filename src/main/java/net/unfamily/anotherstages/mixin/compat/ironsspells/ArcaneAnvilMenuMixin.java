package net.unfamily.anotherstages.mixin.compat.ironsspells;

import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.ironsspells.IronMachineGate;
import net.unfamily.anotherstages.compat.ironsspells.IronSpellItemIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Arcane Anvil: block taking the upgrade result when either input carries a locked
 * spell (block_encoding axis). The interacting player is the subject.
 */
@Pseudo
@Mixin(value = ArcaneAnvilMenu.class, remap = false)
public abstract class ArcaneAnvilMenuMixin {

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (player == null || player.level() == null || player.level().isClientSide()) {
            return;
        }
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        ItemStack inputA = menu.getSlot(0).getItem();
        ItemStack inputB = menu.getSlot(1).getItem();
        if (IronSpellItemIds.idsOf(inputA).isEmpty() && IronSpellItemIds.idsOf(inputB).isEmpty()) {
            return;
        }
        if (IronMachineGate.anvilBlocked(player, player.level(), inputA, inputB)) {
            ci.cancel();
        }
    }
}

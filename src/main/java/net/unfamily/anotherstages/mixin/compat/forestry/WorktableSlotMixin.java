package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.core.content.worktable.tiles.ICrafterWorktable;
import forestry.core.content.worktable.tiles.WorktableBlockEntity;
import forestry.core.platform.gui.slots.WorktableSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;

/**
 * Forestry Worktable result slot: empty preview and refuse pickup when the
 * selected crafting recipe is stage-locked for this player.
 */
@Pseudo
@Mixin(value = WorktableSlot.class, remap = false)
public abstract class WorktableSlotMixin {
    @Shadow(remap = false)
    private ICrafterWorktable crafter;

    @Shadow(remap = false)
    private Player player;

    @WrapMethod(method = "getItem", remap = false)
    private ItemStack anotherStages$gateGetItem(Operation<ItemStack> original) {
        if (anotherStages$blocked()) {
            return ItemStack.EMPTY;
        }
        return original.call();
    }

    @WrapMethod(method = "mayPickup", remap = false)
    private boolean anotherStages$gateMayPickup(Player player, Operation<Boolean> original) {
        if (anotherStages$blocked(player)) {
            return false;
        }
        return original.call(player);
    }

    @WrapMethod(method = "onTake", remap = false)
    private void anotherStages$gateOnTake(Player player, ItemStack stack, Operation<Void> original) {
        if (anotherStages$blocked(player)) {
            return;
        }
        original.call(player, stack);
    }

    private boolean anotherStages$blocked() {
        return anotherStages$blocked(this.player);
    }

    private boolean anotherStages$blocked(Player player) {
        if (!(crafter instanceof WorktableBlockEntity tile)) {
            return false;
        }
        var memorized = tile.getCurrentRecipe();
        RecipeHolder<?> selected = memorized != null ? memorized.getSelectedRecipe() : null;
        Player subject = player != null ? player : this.player;
        return ForestryStageGate.blockedHolder(
                selected, subject, subject != null ? subject.level() : tile.getLevel());
    }
}

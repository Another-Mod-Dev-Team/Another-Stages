package net.unfamily.anotherstages.mixin.compat.forestry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import forestry.core.content.worktable.recipes.MemorizedRecipe;
import forestry.core.content.worktable.tiles.WorktableBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.forestry.ForestryStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Forestry Worktable: hide / refuse a stage-locked vanilla crafting recipe.
 * Slot preview / pickup uses the interacting player. Client checks use the
 * selected {@code RecipeHolder} so {@code outputs} matchers apply.
 */
@Pseudo
@Mixin(value = WorktableBlockEntity.class, remap = false)
public abstract class WorktableTileMixin {
    @Shadow(remap = false)
    private MemorizedRecipe currentRecipe;

    @WrapMethod(method = "getResult", remap = false)
    private ItemStack anotherStages$gateGetResult(
            CraftingContainer container, Level level, Operation<ItemStack> original) {
        if (anotherStages$selectedBlockedForMachine(level)) {
            return ItemStack.EMPTY;
        }
        return original.call(container, level);
    }

    @WrapMethod(method = "onCraftingStart", remap = false)
    private boolean anotherStages$gateCraftingStart(Player player, Operation<Boolean> original) {
        if (anotherStages$selectedBlockedForPlayer(player)) {
            return false;
        }
        return original.call(player);
    }

    @WrapMethod(method = "mayPickup", remap = false)
    private boolean anotherStages$gateMayPickup(int slot, Operation<Boolean> original) {
        Level level = ((BlockEntity) (Object) this).getLevel();
        if (anotherStages$selectedBlockedForMachine(level)) {
            return false;
        }
        return original.call(slot);
    }

    private boolean anotherStages$selectedBlockedForPlayer(Player player) {
        RecipeHolder<?> selected = anotherStages$selected();
        Level level = player != null ? player.level() : ((BlockEntity) (Object) this).getLevel();
        return ForestryStageGate.blockedHolder(selected, player, level);
    }

    private boolean anotherStages$selectedBlockedForMachine(Level level) {
        if (!ForestryStageGate.enabled()) {
            return false;
        }
        RecipeHolder<?> selected = anotherStages$selected();
        if (selected == null) {
            return false;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        return ForestryStageGate.blockedWorktableTile(selected, self, level != null ? level : self.getLevel());
    }

    private RecipeHolder<?> anotherStages$selected() {
        return currentRecipe != null ? currentRecipe.getSelectedRecipe() : null;
    }
}

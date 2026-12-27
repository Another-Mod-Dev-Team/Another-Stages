package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.utils.CraftingUtils;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * StoneWork Factory craft / saw modes resolve vanilla crafting recipes through
 * {@code CraftingUtils.getRecipeFor}. While the factory is bound, a locked
 * crafting recipe returns no match so the process does not start.
 */
@Pseudo
@Mixin(value = CraftingUtils.class, remap = false)
public abstract class CraftingUtilsMixin {
    @WrapMethod(method = "getRecipeFor", remap = false)
    private static CraftingRecipe anotherStages$gateCrafting(
            int size, ItemStack stack, Level level, Operation<CraftingRecipe> original) {
        CraftingRecipe recipe = original.call(size, stack, level);
        BlockEntity machine = IndustrialForegoingStageGate.machine();
        if (recipe != null && machine != null && IndustrialForegoingStageGate.recipeBlocked(recipe, machine)) {
            return null;
        }
        return recipe;
    }
}

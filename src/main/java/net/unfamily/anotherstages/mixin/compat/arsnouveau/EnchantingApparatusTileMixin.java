package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import com.hollingsworth.arsnouveau.common.crafting.recipes.IEnchantingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Apparatus is player-interactive: a locked recipe does not start. Pedestal insert stays allowed. */
@Pseudo
@Mixin(value = EnchantingApparatusTile.class, remap = false)
public abstract class EnchantingApparatusTileMixin {
    @WrapMethod(method = "getRecipe", remap = false)
    private IEnchantingRecipe anotherStages$gateRecipe(
            ItemStack stack, Player player, Operation<IEnchantingRecipe> original) {
        IEnchantingRecipe recipe = original.call(stack, player);
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe != null && ArsNouveauStageGate.blockedRecipe(recipe, be, be.getLevel(), player)) {
            return null;
        }
        return recipe;
    }
}

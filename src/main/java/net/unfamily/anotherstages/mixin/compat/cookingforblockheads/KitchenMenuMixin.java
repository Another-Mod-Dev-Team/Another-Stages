package net.unfamily.anotherstages.mixin.compat.cookingforblockheads;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.cookingforblockheads.CookingForBlockheadsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

/** Cooking Table: refuse a stage-locked craft for the interacting player. */
@Pseudo
@Mixin(value = KitchenMenu.class, remap = false)
public abstract class KitchenMenuMixin {
    @Shadow
    private Player player;

    @WrapMethod(
            method = "craft(Lnet/minecraft/resources/ResourceLocation;Ljava/util/List;ZZ)V",
            remap = false)
    private void anotherStages$gateCraft(
            ResourceLocation recipeId,
            List<ItemStack> lockedInputs,
            boolean stack,
            boolean usePlayerInventory,
            Operation<Void> original) {
        if (CookingForBlockheadsStageGate.craftBlocked(recipeId, this.player)) {
            return;
        }
        original.call(recipeId, lockedInputs, stack, usePlayerInventory);
    }
}

package net.unfamily.anotherstages.mixin.compat.apotheosis;

import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingMenu;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingRecipe;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingTableTile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reforging result cannot be taken while the matched recipe is locked. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apotheosis.affix.reforging.ReforgingMenu$ReforgingResultSlot", remap = false)
public abstract class ReforgingResultSlotMixin {
    @Shadow
    @Final
    ReforgingMenu this$0;

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gatePickup(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (blocked(player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (blocked(player)) {
            ci.cancel();
        }
    }

    private boolean blocked(Player player) {
        ReforgingMenu menu = this.this$0;
        if (!(((ReforgingMenuAccessor) menu).anotherStages$tile() instanceof ReforgingTableTile tile)) {
            return false;
        }
        ReforgingRecipe recipe = tile.getRecipeFor(menu.getRarity());
        return ApotheosisStageGate.recipeBlockedForPlayer(recipe, player, player.level());
    }
}

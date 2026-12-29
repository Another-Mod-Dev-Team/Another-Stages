package net.unfamily.anotherstages.mixin.compat.apotheosis;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingMenu;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/** Salvaging Table is player-interactive: locked salvage recipes do not run. */
@Pseudo
@Mixin(value = SalvagingMenu.class, remap = false)
public abstract class SalvagingMenuMixin {
    @Shadow
    @Final
    protected Player player;

    @Inject(method = "clickMenuButton", at = @At("HEAD"), remap = false)
    private void anotherStages$pushClick(Player clickPlayer, int id, CallbackInfoReturnable<Boolean> cir) {
        ApotheosisStageGate.pushPlayer(clickPlayer);
    }

    @Inject(method = "clickMenuButton", at = @At("RETURN"), remap = false)
    private void anotherStages$popClick(Player clickPlayer, int id, CallbackInfoReturnable<Boolean> cir) {
        ApotheosisStageGate.popPlayer();
    }

    @Inject(method = "salvageAll", at = @At("HEAD"), remap = false)
    private void anotherStages$pushSalvage(CallbackInfo ci) {
        ApotheosisStageGate.pushPlayer(this.player);
    }

    @Inject(method = "salvageAll", at = @At("RETURN"), remap = false)
    private void anotherStages$popSalvage(CallbackInfo ci) {
        ApotheosisStageGate.popPlayer();
    }

    @ModifyReturnValue(method = "findMatch", at = @At("RETURN"), remap = false)
    private static Collection<RecipeHolder<SalvagingRecipe>> anotherStages$filterMatch(
            Collection<RecipeHolder<SalvagingRecipe>> found, Level level, ItemStack stack) {
        return ApotheosisStageGate.filterHolders(found, ApotheosisStageGate.currentPlayer(), level);
    }
}

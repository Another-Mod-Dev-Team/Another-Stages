package net.unfamily.anotherstages.mixin.compat.apotheosis;

import dev.shadowsoffire.apotheosis.socket.gem.cutting.GemCuttingMenu;
import dev.shadowsoffire.apotheosis.socket.gem.cutting.GemCuttingRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gem Cutting Table is player-interactive: a locked cut does not run. */
@Pseudo
@Mixin(value = GemCuttingMenu.class, remap = false)
public abstract class GemCuttingMenuMixin {
    @Shadow
    @Final
    protected Player player;

    @Shadow
    @Final
    protected GemCuttingRecipe.CuttingRecipeInput rInput;

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateCut(Player clickPlayer, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != 0 || !ApotheosisStageGate.enabled()) {
            return;
        }
        Player subject = clickPlayer != null ? clickPlayer : this.player;
        Level level = subject.level();
        for (RecipeHolder<GemCuttingRecipe> holder : GemCuttingMenu.getRecipes(level)) {
            GemCuttingRecipe recipe = holder.value();
            if (recipe != null && recipe.matches(this.rInput, level)) {
                if (ApotheosisStageGate.holderBlockedForPlayer(holder, subject, level)) {
                    cir.setReturnValue(false);
                }
                return;
            }
        }
    }
}

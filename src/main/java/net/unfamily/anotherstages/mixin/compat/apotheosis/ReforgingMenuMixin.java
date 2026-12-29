package net.unfamily.anotherstages.mixin.compat.apotheosis;

import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bind the reforging player while costs / result slots are recomputed. */
@Pseudo
@Mixin(value = ReforgingMenu.class, remap = false)
public abstract class ReforgingMenuMixin {
    @Shadow
    @Final
    protected Player player;

    @Inject(method = "slotsChanged", at = @At("HEAD"), remap = false)
    private void anotherStages$push(Container container, CallbackInfo ci) {
        ApotheosisStageGate.pushPlayer(this.player);
    }

    @Inject(method = "slotsChanged", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(Container container, CallbackInfo ci) {
        ApotheosisStageGate.popPlayer();
    }
}

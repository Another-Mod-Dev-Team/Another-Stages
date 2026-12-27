package net.unfamily.anotherstages.mixin.compat.createdieselgenerators;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create: Diesel Generators wire cutters: the in-world wire cutting craft on item use
 * is cancelled when the matching WIRE_CUTTING recipe is locked for the using player.
 */
@Pseudo
@Mixin(value = com.jesz.createdieselgenerators.content.tools.wire_cutters.WireCuttersItem.class, remap = false)
public abstract class WireCuttersItemMixin {
    @Inject(
            method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateUse(
            Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (net.unfamily.anotherstages.compat.createdieselgenerators.CdgToolGate.anyHandBlocked(
                level, player, com.jesz.createdieselgenerators.CDGRecipes.WIRE_CUTTING.getType())) {
            cir.setReturnValue(InteractionResultHolder.fail(player.getItemInHand(hand)));
        }
    }
}

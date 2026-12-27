package net.unfamily.anotherstages.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.client.item.BundleGuiOverlayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks inventory / HUD item draws so {@code bundle_has_releasable} can
 * show the Stage Bundle overlay only in GUI, not in hand or world.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsBundleOverlayMixin {
    @Inject(
            method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V",
            at = @At("HEAD"),
            remap = false)
    private void anotherStages$pushBundleGuiOverlay(
            LivingEntity entity,
            Level level,
            ItemStack stack,
            int x,
            int y,
            int seed,
            int guiOffset,
            CallbackInfo ci) {
        BundleGuiOverlayContext.pushGui();
    }

    @Inject(
            method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V",
            at = @At("RETURN"),
            remap = false)
    private void anotherStages$popBundleGuiOverlay(
            LivingEntity entity,
            Level level,
            ItemStack stack,
            int x,
            int y,
            int seed,
            int guiOffset,
            CallbackInfo ci) {
        BundleGuiOverlayContext.popGui();
    }
}

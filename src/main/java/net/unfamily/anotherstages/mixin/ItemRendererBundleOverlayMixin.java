package net.unfamily.anotherstages.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.client.item.BundleGuiOverlayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code ItemRenderer.renderStatic} resolves the baked model before render.
 * GUI callers that skip {@code GuiGraphics.renderItem} still need the overlay flag.
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererBundleOverlayMixin {
    @Inject(
            method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"),
            remap = false)
    private void anotherStages$pushBundleGuiOverlay(
            LivingEntity entity,
            ItemStack itemStack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Level level,
            int combinedLight,
            int combinedOverlay,
            int seed,
            CallbackInfo ci) {
        if (displayContext == ItemDisplayContext.GUI) {
            BundleGuiOverlayContext.pushGui();
        }
    }

    @Inject(
            method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("RETURN"),
            remap = false)
    private void anotherStages$popBundleGuiOverlay(
            LivingEntity entity,
            ItemStack itemStack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Level level,
            int combinedLight,
            int combinedOverlay,
            int seed,
            CallbackInfo ci) {
        if (displayContext == ItemDisplayContext.GUI) {
            BundleGuiOverlayContext.popGui();
        }
    }
}

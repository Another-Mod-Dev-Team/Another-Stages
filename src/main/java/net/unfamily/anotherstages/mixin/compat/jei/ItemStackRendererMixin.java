package net.unfamily.anotherstages.mixin.compat.jei;

import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;
import mezz.jei.library.render.ItemStackRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * JEI's item renderer draws only {@code fakeItem} and skips {@code itemDecorations}, so NeoForge
 * {@code IItemDecorator} (stage lock badge) never runs on the ingredient list. Append decorations
 * after the stock render (JEI removed {@code SimpleItemStackBatchRenderer} in recent 26.x builds).
 */
@Mixin(value = ItemStackRenderer.class, remap = false)
public abstract class ItemStackRendererMixin {
    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;IILmezz/jei/api/ingredients/rendering/IIngredientRenderContext;)V",
            at = @At("TAIL"),
            remap = false)
    private void anotherStages$renderDecorations(
            GuiGraphicsExtractor guiGraphics,
            ItemStack stack,
            int x,
            int y,
            IIngredientRenderContext context,
            CallbackInfo ci) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Font font = ((ItemStackRenderer) (Object) this).getFontRenderer(minecraft, stack);
        guiGraphics.itemDecorations(font, stack, x, y);
    }
}

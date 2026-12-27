package net.unfamily.anotherstages.client.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.item.curio.StageBundleItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

/**
 * Client item property {@code another_stages:bundle_has_releasable}:
 * returns {@code 1.0F} only while the stage bundle is drawn in inventory GUI
 * and contains at least one item that is releasable right now (no active
 * stage_item rule blocks it). Drives the overlay layer1 through the model
 * {@code overrides} predicate system (1.21.1 style). Hand, ground, frames,
 * and every other render path keep the plain bundle model.
 */
public final class BundleHasReleasableProperty implements ClampedItemPropertyFunction {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(AnotherStages.MOD_ID, "bundle_has_releasable");

    private static boolean registered = false;

    private BundleHasReleasableProperty() {}

    /** Registers the property on the stage bundle (client only, call from client setup). */
    public static void register() {
        if (registered || FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }
        if (!net.unfamily.anotherstages.item.curio.AsCurioItems.STAGE_BUNDLE.isBound()) {
            return;
        }
        ItemProperties.register(net.unfamily.anotherstages.item.curio.AsCurioItems.STAGE_BUNDLE.get(),
                ID, new BundleHasReleasableProperty());
        registered = true;
    }

    @Override
    public float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        if (!BundleGuiOverlayContext.isGuiRender()
                || entity == null
                || stack.isEmpty()
                || !(stack.getItem() instanceof StageBundleItem)) {
            return 0.0F;
        }
        return StageBundleItem.hasReleasableItems(stack, entity) ? 1.0F : 0.0F;
    }
}

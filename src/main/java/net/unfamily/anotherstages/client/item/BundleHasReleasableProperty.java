package net.unfamily.anotherstages.client.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.item.curio.StageBundleItem;
import org.jetbrains.annotations.Nullable;

/**
 * Client conditional item model property {@code another_stages:bundle_has_releasable}:
 * returns {@code true} only when the stage bundle is drawn in inventory GUI
 * ({@link ItemDisplayContext#GUI}) and contains at least one item that is
 * releasable right now (no active stage_item rule blocks it). Drives the
 * {@code minecraft:condition} item model definition that swaps to
 * {@code stage_bundle_full} (layer1 overlay texture). Hand, ground, frames,
 * and every other display context keep the plain bundle model.
 */
public record BundleHasReleasableProperty() implements ConditionalItemModelProperty {
    public static final Identifier ID =
            Identifier.fromNamespaceAndPath(AnotherStages.MOD_ID, "bundle_has_releasable");

    public static final MapCodec<BundleHasReleasableProperty> MAP_CODEC =
            MapCodec.unit(new BundleHasReleasableProperty());

    @Override
    public MapCodec<? extends ConditionalItemModelProperty> type() {
        return MAP_CODEC;
    }

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed,
            ItemDisplayContext displayContext) {
        if (displayContext != ItemDisplayContext.GUI
                || entity == null
                || stack.isEmpty()
                || !(stack.getItem() instanceof StageBundleItem)) {
            return false;
        }
        return StageBundleItem.hasReleasableItems(stack, entity);
    }
}

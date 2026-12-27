package net.unfamily.anotherstages.compat.fluxnetworks;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate for the Flux Networks in-world flux dust recipe.
 * <p>
 * The dust creation is <strong>not</strong> a datapack recipe: when {@code
 * enableFluxRecipe} is on, {@code EventHandler.onPlayerInteract} watches
 * {@code LeftClickBlock} and converts a floating {@code minecraft:redstone} ItemEntity
 * into {@code fluxnetworks:flux_dust}. Layout: obsidian clicked on top, redstone
 * ItemEntity in the cell below it, bedrock (or flux block) two below. There is no
 * {@code RecipeManager} entry, so the gate uses the synthetic id below — match it
 * with a normal {@code stage_recipe} rule via {@code recipes: ["fluxnetworks:flux_dust"]}.
 * <p>
 * Subject is the clicking player (player-interactive world interaction, no owners).
 */
public final class FluxStageGate {
    /** Synthetic lock id for the obsidian/bedrock -> flux dust bonk conversion. */
    public static final ResourceLocation FLUX_DUST_ID =
            ResourceLocation.fromNamespaceAndPath("fluxnetworks", "flux_dust");

    private FluxStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinFluxNetworks();
    }

    /**
     * True when the clicking player must not convert the floating redstone into flux
     * dust and the clicked layout is a real conversion setup. When the layout is not a
     * conversion setup the vanilla left click (block breaking) stays untouched.
     */
    public static boolean isDustConversionBlocked(@Nullable Player player, @Nullable Level level, BlockPos pos) {
        if (!enabled() || player == null
                || !(level instanceof ServerLevel server)
                || !wouldConvert(server, pos)) {
            return false;
        }
        return RecipeStageGate.isBlockedForPlayer(FLUX_DUST_ID, player, level);
    }

    /**
     * Same layout check as {@code EventHandler.onPlayerInteract}: obsidian clicked,
     * bedrock or flux block two below, at least one redstone ItemEntity in the cell
     * between them. Mirrors the mod's own resolution so the gate only fires when the
     * conversion would really happen.
     */
    public static boolean wouldConvert(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() != Blocks.OBSIDIAN) {
            return false;
        }
        net.minecraft.world.level.block.state.BlockState baseState =
                level.getBlockState(pos.below(2));
        if (baseState.getBlock() != Blocks.BEDROCK
                && baseState.getBlock() != fluxBlock()) {
            return false;
        }
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos.below()))) {
            ItemStack stack = entity.getItem();
            if (stack.is(Items.REDSTONE) && !stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** {@code fluxnetworks:flux_block} resolved from the block registry (no hard ref). */
    private static net.minecraft.world.level.block.Block fluxBlock() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .get(ResourceLocation.fromNamespaceAndPath("fluxnetworks", "flux_block"));
    }
}

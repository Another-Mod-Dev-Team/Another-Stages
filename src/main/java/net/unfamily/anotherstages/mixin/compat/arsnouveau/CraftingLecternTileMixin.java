package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.UUID;

/**
 * Crafting Lectern is a custom crafting GUI, not {@code CraftingMenu}.
 * Locked vanilla crafting ids do not fill the result and do not craft.
 * Subject is the interacting player when online.
 */
@Pseudo
@Mixin(value = CraftingLecternTile.class, remap = false)
public abstract class CraftingLecternTileMixin {
    @WrapOperation(
            method = "updateCraftResult",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gatePreview(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original,
            UUID playerId) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        Player player = null;
        if (level instanceof ServerLevel server && playerId != null) {
            player = server.getPlayerByUUID(playerId);
        }
        BlockEntity be = (BlockEntity) (Object) this;
        if (found.isPresent() && ArsNouveauStageGate.blockedHolder(found.get(), be, level, player)) {
            return Optional.empty();
        }
        return found;
    }

    @WrapOperation(
            method = "craft",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateCraft(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original,
            ServerPlayer player,
            String tab) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        BlockEntity be = (BlockEntity) (Object) this;
        if (found.isPresent() && ArsNouveauStageGate.blockedHolder(found.get(), be, level, player)) {
            return Optional.empty();
        }
        return found;
    }
}

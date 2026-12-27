package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ritual start is player-interactive: a locked ritual recipe does not start. */
@Pseudo
@Mixin(value = GoldenSacrificialBowlBlockEntity.class, remap = false)
public abstract class GoldenSacrificialBowlBlockEntityMixin {
    @Inject(
            method = "startRitual(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void anotherStages$gateStart(
            ServerPlayer player,
            ItemStack activationItem,
            RecipeHolder<RitualRecipe> recipe,
            CallbackInfoReturnable<Boolean> cir) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (OccultismStageGate.holderBlockedForPlayer(recipe, player, be.getLevel())) {
            cir.setReturnValue(false);
        }
    }
}

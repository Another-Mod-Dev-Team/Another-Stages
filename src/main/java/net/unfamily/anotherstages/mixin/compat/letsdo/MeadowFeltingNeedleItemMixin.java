package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.satisfy.meadow.core.item.FeltingNeedleItem;
import net.satisfy.meadow.core.recipes.FeltingRecipe;
import net.satisfy.meadow.core.registry.RecipeRegistry;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Felting is player-interactive. A locked felt recipe does not convert the offhand item. */
@Pseudo
@Mixin(value = FeltingNeedleItem.class, remap = false)
public abstract class MeadowFeltingNeedleItemMixin {
    @Unique
    private static final ThreadLocal<Player> ANOTHER_STAGES_PLAYER = new ThreadLocal<>();

    @Inject(method = "finishUsingItem", at = @At("HEAD"), remap = false)
    private void anotherStages$capturePlayer(
            ItemStack stack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        ANOTHER_STAGES_PLAYER.set(entity instanceof Player player ? player : null);
    }

    @Inject(method = "finishUsingItem", at = @At("RETURN"), remap = false)
    private void anotherStages$clearPlayer(
            ItemStack stack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        ANOTHER_STAGES_PLAYER.remove();
    }

    @WrapMethod(method = "getFeltingResult", remap = false)
    private Optional<ItemStack> anotherStages$gateFelt(
            Level level, ItemStack stack, Operation<Optional<ItemStack>> original) {
        Optional<ItemStack> result = original.call(level, stack);
        if (result.isEmpty() || level == null || level.isClientSide() || stack == null || stack.isEmpty()) {
            return result;
        }
        RecipeHolder<FeltingRecipe> holder = level.getRecipeManager()
                .getRecipeFor(RecipeRegistry.FELTING.get(), new SingleRecipeInput(stack), level)
                .orElse(null);
        Player player = ANOTHER_STAGES_PLAYER.get();
        if (holder != null && LetsDoStageGate.holderBlockedForPlayer(holder, player, level)) {
            return Optional.empty();
        }
        if (holder != null && player == null && LetsDoStageGate.enabled()) {
            if (net.unfamily.anotherstages.recipe.RecipeStageGate.isBlockedForOwner(holder.id(), null, level)) {
                return Optional.empty();
            }
        }
        return result;
    }
}

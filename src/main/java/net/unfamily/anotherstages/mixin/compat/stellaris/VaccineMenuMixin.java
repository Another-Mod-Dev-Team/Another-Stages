package net.unfamily.anotherstages.mixin.compat.stellaris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.stellaris.StellarisStageGate;
import org.exodusstudio.stellaris.common.menus.laboratory.VaccineMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Laboratory vaccine combiner is player-interactive: a locked
 * {@code stellaris:vaccine} holder clears the result for the interacting player.
 */
@Pseudo
@Mixin(value = VaccineMenu.class, remap = false)
public abstract class VaccineMenuMixin {
    @ModifyExpressionValue(
            method = "createResult",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateVaccine(Optional<RecipeHolder<?>> found) {
        Player player = ((BaseItemCombinerMenuAccessor) this).anotherStages$player();
        if (found.isPresent()
                && StellarisStageGate.holderBlockedForPlayer(
                        found.get(), player, player != null ? player.level() : null)) {
            return Optional.empty();
        }
        return found;
    }
}

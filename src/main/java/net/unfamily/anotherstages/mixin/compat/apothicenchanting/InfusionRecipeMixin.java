package net.unfamily.anotherstages.mixin.compat.apothicenchanting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shadowsoffire.apothic_enchanting.table.infusion.InfusionRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** A locked infusion recipe resolves as unmatched for the interacting player. */
@Pseudo
@Mixin(value = InfusionRecipe.class, remap = false)
public abstract class InfusionRecipeMixin {
    @ModifyReturnValue(method = "findMatch", at = @At("RETURN"), remap = false)
    private static InfusionRecipe anotherStages$gate(
            InfusionRecipe found, Level level, ItemStack stack, float eterna, float quanta, float arcana) {
        Player player = ApotheosisStageGate.currentPlayer();
        if (found != null && ApotheosisStageGate.recipeBlockedForPlayer(found, player, level)) {
            return null;
        }
        return found;
    }
}

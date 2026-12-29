package net.unfamily.anotherstages.mixin.compat.apotheosis;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingRecipe;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingTableTile;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** A locked reforging recipe resolves as unmatched, so result slots stay empty. */
@Pseudo
@Mixin(value = ReforgingTableTile.class, remap = false)
public abstract class ReforgingTableTileMixin {
    @ModifyReturnValue(method = "getRecipeFor", at = @At("RETURN"), remap = false)
    private ReforgingRecipe anotherStages$gate(ReforgingRecipe recipe, LootRarity rarity) {
        if (recipe == null) {
            return null;
        }
        BlockEntity be = (BlockEntity) (Object) this;
        Player player = ApotheosisStageGate.currentPlayer();
        if (player != null) {
            return ApotheosisStageGate.recipeBlockedForPlayer(recipe, player, be.getLevel()) ? null : recipe;
        }
        return recipe;
    }
}

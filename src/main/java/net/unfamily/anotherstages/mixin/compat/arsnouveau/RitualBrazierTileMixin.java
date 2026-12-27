package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.ritual.AbstractRitual;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ritual Brazier: refuse start when the ritual registry id is stage-locked.
 * Most rituals are Java registry entries ({@code AbstractRitual.getRegistryName()}),
 * not datapack recipe ids. The interacting player is the subject when present.
 */
@Pseudo
@Mixin(value = RitualBrazierTile.class, remap = false)
public abstract class RitualBrazierTileMixin {
    @Shadow(remap = false)
    public AbstractRitual ritual;

    @Inject(method = "startRitual(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateStart(Player player, CallbackInfo ci) {
        if (this.ritual == null) {
            return;
        }
        BlockEntity be = (BlockEntity) (Object) this;
        if (ArsNouveauStageGate.blockedId(this.ritual.getRegistryName(), be, be.getLevel(), player)) {
            ci.cancel();
        }
    }
}

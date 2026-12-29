package net.unfamily.anotherstages.mixin.compat.apothicenchanting;

import dev.shadowsoffire.apothic_enchanting.Ench;
import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu;
import dev.shadowsoffire.apothic_enchanting.table.EnchantmentTableStats;
import dev.shadowsoffire.apothic_enchanting.table.infusion.InfusionRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.apotheosis.ApotheosisStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bind the enchanting-table player while infusion recipes are matched.
 * A locked infusion click is cancelled before XP / lapis are spent.
 */
@Pseudo
@Mixin(value = ApothEnchantmentMenu.class, remap = false)
public abstract class ApothEnchantmentMenuMixin {
    @Shadow
    @Final
    protected Player player;

    @Shadow
    protected EnchantmentTableStats stats;

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$pushClick(Player clickPlayer, int id, CallbackInfoReturnable<Boolean> cir) {
        Player subject = clickPlayer != null ? clickPlayer : this.player;
        ApotheosisStageGate.pushPlayer(subject);
        if (infusionBlocked(subject, id)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "clickMenuButton", at = @At("RETURN"), remap = false)
    private void anotherStages$popClick(Player clickPlayer, int id, CallbackInfoReturnable<Boolean> cir) {
        ApotheosisStageGate.popPlayer();
    }

    @Inject(method = "slotsChanged", at = @At("HEAD"), remap = false)
    private void anotherStages$pushSlots(Container container, CallbackInfo ci) {
        ApotheosisStageGate.pushPlayer(this.player);
    }

    @Inject(method = "slotsChanged", at = @At("RETURN"), remap = false)
    private void anotherStages$popSlots(Container container, CallbackInfo ci) {
        ApotheosisStageGate.popPlayer();
    }

    private boolean infusionBlocked(Player subject, int id) {
        if (!ApotheosisStageGate.enabled() || subject == null || this.stats == null) {
            return false;
        }
        int[] clues = ((EnchantmentMenuClueAccessor) this).anotherStages$enchantClue();
        if (id < 0 || clues == null || id >= clues.length) {
            return false;
        }
        int clue = clues[id];
        if (clue < 0) {
            return false;
        }
        Level level = subject.level();
        Holder<Enchantment> selected =
                level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(clue).orElse(null);
        if (selected == null || !selected.is(Ench.Enchantments.INFUSION)) {
            return false;
        }
        ItemStack stack = ((ApothEnchantmentMenu) (Object) this).getSlot(0).getItem();
        InfusionRecipe match = InfusionRecipe.findMatch(
                level, stack, this.stats.eterna(subject), this.stats.quanta(), this.stats.arcana());
        return match == null;
    }
}

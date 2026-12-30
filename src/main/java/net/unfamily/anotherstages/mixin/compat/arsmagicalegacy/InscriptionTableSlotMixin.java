package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.spell.Spell;
import at.minecraftschurli.mods.arsmagicalegacy.blockentity.InscriptionTableBlockEntity;
import at.minecraftschurli.mods.arsmagicalegacy.slot.InscriptionTableSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacySpellGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * AML Inscription Table survival creation: taking the book out of the slot writes the
 * composed spell onto a {@code SPELL_RECIPE} stack. The creative-only
 * {@code InscriptionTableCreateSpellPacket} never runs in survival, so this take path
 * is the encode gate players actually hit. A locked composition stays in the table.
 */
@Pseudo
@Mixin(value = InscriptionTableSlot.class, remap = false)
public abstract class InscriptionTableSlotMixin {

    @Shadow(remap = false)
    @Final
    private InscriptionTableBlockEntity blockEntity;

    @Inject(method = "tryRemove", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void anotherStages$gateTake(
            int amount,
            int decrement,
            Player player,
            CallbackInfoReturnable<Optional<ItemStack>> cir) {
        if (this.blockEntity == null || player == null) {
            return;
        }
        Spell spell = this.blockEntity.getMenuData() == null
                ? null
                : this.blockEntity.getMenuData().toSpell();
        if (ArsMagicaLegacySpellGate.inscriptionCreateBlocked(
                player, spell, player.level())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}

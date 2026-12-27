package net.unfamily.anotherstages.compat.ironsspells;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.spell.SpellStageGate;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Iron's machine gates (player-interactive — subject is the interacting player,
 * no MachineOwners): Alchemist Cauldron, Arcane Anvil, Scroll Forge.
 * These machines do not use the vanilla RecipeManager, so the generic recipe bridge
 * cannot cover them; dedicated checks live here.
 */
public final class IronMachineGate {
    private IronMachineGate() {}

    /** Alchemist Cauldron: block brewing when the output item is a locked spell container. */
    public static boolean brewBlocked(
            @Nullable Player player,
            @Nullable Level level,
            @Nullable ItemStack output) {
        if (!AsConfig.mixinIronsSpellbooks()) {
            return false;
        }
        List<String> ids = IronSpellItemIds.idsOf(output);
        if (ids.isEmpty()) {
            return false;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            return SpellStageGate.isEncodeBlocked(SpellStageGate.MOD_IRONS, sp, level, ids);
        }
        return false;
    }

    /** Arcane Anvil: block upgrades when either input carries a locked spell. */
    public static boolean anvilBlocked(
            @Nullable Player player,
            @Nullable Level level,
            @Nullable ItemStack inputA,
            @Nullable ItemStack inputB) {
        if (!AsConfig.mixinIronsSpellbooks()) {
            return false;
        }
        List<String> ids = IronSpellItemIds.idsOf(inputA);
        ids.addAll(IronSpellItemIds.idsOf(inputB));
        if (ids.isEmpty()) {
            return false;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            return SpellStageGate.isEncodeBlocked(SpellStageGate.MOD_IRONS, sp, level, ids);
        }
        return false;
    }

    /** Scroll Forge: block scroll production for a locked spell id. */
    public static boolean scrollForgeBlocked(
            @Nullable Player player,
            @Nullable Level level,
            @Nullable String spellId) {
        if (!AsConfig.mixinIronsSpellbooks()) {
            return false;
        }
        String normalized = IronSpellItemIds.normalize(spellId);
        if (normalized == null) {
            return false;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            return SpellStageGate.isEncodeBlocked(
                    SpellStageGate.MOD_IRONS, sp, level, List.of(normalized));
        }
        return false;
    }
}

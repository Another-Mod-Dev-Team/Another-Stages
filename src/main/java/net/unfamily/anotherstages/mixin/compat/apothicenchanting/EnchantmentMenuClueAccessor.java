package net.unfamily.anotherstages.mixin.compat.apothicenchanting;

import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** {@code enchantClue} lives on vanilla {@link EnchantmentMenu}, not on ApothEnchantmentMenu. */
@Mixin(EnchantmentMenu.class)
public interface EnchantmentMenuClueAccessor {
    @Accessor(value = "enchantClue", remap = false)
    int[] anotherStages$enchantClue();
}

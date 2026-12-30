package net.unfamily.anotherstages.mixin.compat.toms;

import com.tom.storagemod.menu.StorageTerminalMenu;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** {@code pinv} lives on the parent menu, not on {@code CraftingTerminalMenu}. */
@Mixin(value = StorageTerminalMenu.class, remap = false)
public interface StorageTerminalMenuAccessor {
    @Accessor(value = "pinv", remap = false)
    Inventory anotherStages$getPinv();
}

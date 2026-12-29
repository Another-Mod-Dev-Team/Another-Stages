package net.unfamily.anotherstages.mixin.compat.apotheosis;

import dev.shadowsoffire.placebo.menu.BlockEntityMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** {@code tile} lives on Placebo {@link BlockEntityMenu}, not on {@code ReforgingMenu}. */
@Pseudo
@Mixin(value = BlockEntityMenu.class, remap = false)
public interface ReforgingMenuAccessor {
    @Accessor("tile")
    BlockEntity anotherStages$tile();
}

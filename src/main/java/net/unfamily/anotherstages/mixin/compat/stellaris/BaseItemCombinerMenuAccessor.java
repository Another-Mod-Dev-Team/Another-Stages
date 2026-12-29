package net.unfamily.anotherstages.mixin.compat.stellaris;

import net.minecraft.world.entity.player.Player;
import org.exodusstudio.stellaris.common.menus.base.BaseItemCombinerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Access the interacting player stored on Stellaris combiner menus. */
@Pseudo
@Mixin(value = BaseItemCombinerMenu.class, remap = false)
public interface BaseItemCombinerMenuAccessor {
    @Accessor("player")
    Player anotherStages$player();
}

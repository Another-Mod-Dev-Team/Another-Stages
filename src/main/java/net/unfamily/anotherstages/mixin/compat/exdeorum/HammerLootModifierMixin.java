package net.unfamily.anotherstages.mixin.compat.exdeorum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.unfamily.anotherstages.compat.exdeorum.ExDeorumStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import thedarkcolour.exdeorum.loot.HammerLootModifier;

/** Hammer loot: bind the breaking player so a locked hammer recipe does not replace drops. */
@Pseudo
@Mixin(value = HammerLootModifier.class, remap = false)
public abstract class HammerLootModifierMixin {
    @WrapMethod(method = "doApply", remap = false)
    private ObjectArrayList<ItemStack> anotherStages$gateApply(
            ObjectArrayList<ItemStack> generatedLoot, LootContext context, Operation<ObjectArrayList<ItemStack>> original) {
        Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        Player player = entity instanceof Player p ? p : null;
        ExDeorumStageGate.pushPlayer(player);
        try {
            return original.call(generatedLoot, context);
        } finally {
            ExDeorumStageGate.popPlayer();
        }
    }
}

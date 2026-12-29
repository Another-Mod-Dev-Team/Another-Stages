package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.api.recipe.OrechidRecipe;
import velrondevs.botania.common.block.flower.functional.OrechidBlockEntity;

/** Orechid / Ignem / Marimorphosis: a locked conversion does not start. */
@Pseudo
@Mixin(value = OrechidBlockEntity.class, remap = false)
public abstract class OrechidBlockEntityMixin {
    @ModifyReturnValue(method = "findMatchingRecipe", at = @At("RETURN"), remap = false)
    private OrechidRecipe anotherStages$gate(OrechidRecipe recipe, BlockPos pos) {
        return BotaniaStageGate.gateBare(recipe, (BlockEntity) (Object) this);
    }
}

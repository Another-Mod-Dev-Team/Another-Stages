package net.unfamily.anotherstages.mixin.compat.justdirethings;

import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import com.direwolf20.justdirethings.datagen.recipes.GooSpreadRecipe;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.justdirethings.JustDireThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** A locked goo recipe does not match, so spread does not start. */
@Pseudo
@Mixin(value = GooSpreadRecipe.class, remap = false)
public abstract class GooSpreadRecipeMixin {
    @ModifyReturnValue(
            method = "matches(Lcom/direwolf20/justdirethings/common/blockentities/basebe/GooBlockBE_Base;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            remap = false)
    private boolean anotherStages$gate(boolean matched, GooBlockBE_Base goo, BlockState state) {
        if (!matched) {
            return false;
        }
        return !JustDireThingsStageGate.recipeBlocked((GooSpreadRecipe) (Object) this, (BlockEntity) goo);
    }
}

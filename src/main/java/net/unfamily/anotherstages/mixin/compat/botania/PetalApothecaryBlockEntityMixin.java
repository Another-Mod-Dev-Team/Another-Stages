package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.common.block.block_entity.PetalApothecaryBlockEntity;

import java.util.Optional;

/** Petal Apothecary: a locked recipe resolves as unmatched. Insert / throw stays allowed. */
@Pseudo
@Mixin(value = PetalApothecaryBlockEntity.class, remap = false)
public abstract class PetalApothecaryBlockEntityMixin {
    @Inject(method = "collideEntityItem", at = @At("HEAD"), remap = false)
    private void anotherStages$push(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.push((BlockEntity) (Object) this, BotaniaStageGate.throwerOf(item));
    }

    @Inject(method = "collideEntityItem", at = @At("RETURN"), remap = false)
    private void anotherStages$pop(ItemEntity item, CallbackInfoReturnable<Boolean> cir) {
        BotaniaStageGate.pop();
    }

    @ModifyExpressionValue(
            method = "collideEntityItem",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gate(Optional<RecipeHolder<?>> found) {
        return BotaniaStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

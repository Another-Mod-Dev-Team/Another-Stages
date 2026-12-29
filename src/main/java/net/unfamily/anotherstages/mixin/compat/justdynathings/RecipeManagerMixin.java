package net.unfamily.anotherstages.mixin.compat.justdynathings;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.unfamily.anotherstages.compat.justdynathings.JustDynaThingsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Paradox infusion uses {@code RecipeManager.getRecipeFor}; hide a locked holder. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @ModifyReturnValue(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("RETURN"))
    private Optional<RecipeHolder<?>> anotherStages$gate(Optional<RecipeHolder<?>> found) {
        if (!JustDynaThingsStageGate.lookupActive()) {
            return found;
        }
        return JustDynaThingsStageGate.gateHolder(found);
    }
}

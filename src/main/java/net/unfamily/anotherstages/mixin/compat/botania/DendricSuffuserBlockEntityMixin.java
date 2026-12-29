package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.module.botaniaextras.block.DendricSuffuserBlockEntity;

import java.util.Optional;

/** Dendric Suffuser: a locked tree suffusion resolves as unmatched. */
@Pseudo
@Mixin(value = DendricSuffuserBlockEntity.class, remap = false)
public abstract class DendricSuffuserBlockEntityMixin {
    @ModifyExpressionValue(
            method = "findRecipe",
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

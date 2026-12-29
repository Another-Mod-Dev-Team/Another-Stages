package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.common.block.flower.PureDaisyBlockEntity;

import java.util.List;

/** Pure Daisy: locked conversions are stripped from the candidate list. */
@Pseudo
@Mixin(value = PureDaisyBlockEntity.class, remap = false)
public abstract class PureDaisyBlockEntityMixin {
    @ModifyExpressionValue(
            method = "findRecipe",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;",
                            remap = false),
            remap = false)
    private List<RecipeHolder<?>> anotherStages$gate(List<RecipeHolder<?>> found) {
        return BotaniaStageGate.filterHolders(found, (BlockEntity) (Object) this);
    }
}

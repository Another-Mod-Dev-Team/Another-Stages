package net.unfamily.anotherstages.mixin.compat.stellaris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.st0x0ef.stellaris.common.blocks.entities.machines.WaterSeparatorBlockEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.stellaris.StellarisStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Water Separator: a locked {@code stellaris:water_seperator} holder resolves as
 * unmatched, so electrolysis never starts. Fluid insert stays allowed.
 */
@Pseudo
@Mixin(value = WaterSeparatorBlockEntity.class, remap = false)
public abstract class WaterSeparatorBlockEntityMixin {
    @ModifyExpressionValue(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateRecipe(Optional<RecipeHolder<?>> found) {
        return StellarisStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

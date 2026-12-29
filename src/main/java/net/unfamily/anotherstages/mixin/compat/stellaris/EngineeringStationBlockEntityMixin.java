package net.unfamily.anotherstages.mixin.compat.stellaris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.stellaris.StellarisStageGate;
import org.exodusstudio.stellaris.common.blocks.entities.machines.EngineeringStationBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Engineering Station: a locked {@code stellaris:rocket_station} holder resolves
 * as unmatched, so the rocket is never assembled. Insert stays allowed.
 */
@Pseudo
@Mixin(value = EngineeringStationBlockEntity.class, remap = false)
public abstract class EngineeringStationBlockEntityMixin {
    @ModifyExpressionValue(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateRecipe(Optional<RecipeHolder<?>> found) {
        return StellarisStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }
}

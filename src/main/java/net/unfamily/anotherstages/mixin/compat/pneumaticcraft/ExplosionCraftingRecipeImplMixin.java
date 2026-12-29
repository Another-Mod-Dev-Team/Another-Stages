package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.desht.pneumaticcraft.common.recipes.machine.ExplosionCraftingRecipeImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Explosion crafting: a locked {@code pneumaticcraft:explosion_crafting} holder
 * resolves as unmatched, so the blast does not convert the dropped stack.
 * There is no machine owner; world-stage locks still apply.
 */
@Pseudo
@Mixin(value = ExplosionCraftingRecipeImpl.class, remap = false)
public abstract class ExplosionCraftingRecipeImplMixin {
    @ModifyExpressionValue(
            method = "tryToCraft",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lme/desht/pneumaticcraft/common/recipes/PneumaticCraftRecipeType;findFirst(Lnet/minecraft/world/level/Level;Ljava/util/function/Predicate;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private static Optional<RecipeHolder<?>> anotherStages$gateExplosion(
            Optional<RecipeHolder<?>> found, Level level, ItemStack stack) {
        return PneumaticCraftStageGate.gateHolderWorld(found, level);
    }
}

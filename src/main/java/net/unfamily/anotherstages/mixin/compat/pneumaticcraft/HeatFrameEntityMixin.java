package net.unfamily.anotherstages.mixin.compat.pneumaticcraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.desht.pneumaticcraft.common.entity.semiblock.HeatFrameEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.pneumaticcraft.PneumaticCraftStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Heat Frame: locked {@code pneumaticcraft:heat_frame_cooling} holders and
 * locked vanilla smelting ids resolve as unmatched, so cooling / cooking never
 * starts. The frame uses the block entity under it when present; otherwise
 * world-stage locks still apply.
 */
@Pseudo
@Mixin(value = HeatFrameEntity.class, remap = false)
public abstract class HeatFrameEntityMixin {
    @ModifyExpressionValue(
            method = "tryCoolSlot",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lme/desht/pneumaticcraft/common/recipes/PneumaticCraftRecipeType;findFirst(Lnet/minecraft/world/level/Level;Ljava/util/function/Predicate;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateCooling(Optional<RecipeHolder<?>> found) {
        Entity self = (Entity) (Object) this;
        Level level = self.level();
        return PneumaticCraftStageGate.gateHolderAt(found, level, self.blockPosition());
    }

    @ModifyExpressionValue(
            method = "tryCookSlot",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lme/desht/pneumaticcraft/common/recipes/VanillaRecipeCache;getCachedRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeInput;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<SmeltingRecipe> anotherStages$gateCooking(Optional<SmeltingRecipe> found) {
        Entity self = (Entity) (Object) this;
        Level level = self.level();
        return PneumaticCraftStageGate.gateBareRecipeAt(found, level, self.blockPosition());
    }
}

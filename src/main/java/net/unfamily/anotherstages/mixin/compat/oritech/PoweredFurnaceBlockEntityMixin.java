package net.unfamily.anotherstages.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.oritech.OritechStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import rearth.oritech.block.entity.processing.PoweredFurnaceBlockEntity;

import java.util.Optional;

/**
 * 1.21.1 Powered Furnace looks up vanilla smelting in {@code serverTick}, not {@code getRecipe()}.
 * Locked smelting ids must not start cooking. Insert stays allowed.
 */
@Pseudo
@Mixin(value = PoweredFurnaceBlockEntity.class, remap = false)
public abstract class PoweredFurnaceBlockEntityMixin {
    @WrapOperation(
            method = "serverTick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateLookup(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        if (found.isPresent()
                && OritechStageGate.holderBlocked(found.get(), (BlockEntity) (Object) this, level)) {
            return Optional.empty();
        }
        return found;
    }
}

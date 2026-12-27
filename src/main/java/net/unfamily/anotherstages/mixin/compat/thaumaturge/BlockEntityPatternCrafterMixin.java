package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.leclowndu93150.thaumaturge.content.device.patterncrafter.BlockEntityPatternCrafter;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Pattern Crafter reuses vanilla crafting ids. Locked recipes do not start. */
@Pseudo
@Mixin(value = BlockEntityPatternCrafter.class, remap = false)
public abstract class BlockEntityPatternCrafterMixin {
    @WrapOperation(
            method = "craft",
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
                && ThaumaturgeStageGate.blockedHolder(
                        found.get(), (BlockEntity) (Object) this, level, null)) {
            return Optional.empty();
        }
        return found;
    }
}

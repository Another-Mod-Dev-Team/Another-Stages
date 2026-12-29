package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.common.block.block_entity.CraftyCrateBlockEntity;

import java.util.Optional;

/**
 * Crafty Crate uses vanilla crafting ids. Last-recipe lookup uses
 * {@code RecipeLookup.byKey}, so the matched holder is gated on return.
 */
@Pseudo
@Mixin(value = CraftyCrateBlockEntity.class, remap = false)
public abstract class CraftyCrateBlockEntityMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, CraftyCrateBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, CraftyCrateBlockEntity be, CallbackInfo ci) {
        BotaniaStageGate.pop();
    }

    @ModifyReturnValue(method = "getMatchingRecipe", at = @At("RETURN"), remap = false)
    private Optional<RecipeHolder<CraftingRecipe>> anotherStages$gate(
            Optional<RecipeHolder<CraftingRecipe>> found, CraftingInput input) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (found.isPresent() && BotaniaStageGate.holderBlocked(found.get(), be.getLevel())) {
            return Optional.empty();
        }
        return found;
    }
}

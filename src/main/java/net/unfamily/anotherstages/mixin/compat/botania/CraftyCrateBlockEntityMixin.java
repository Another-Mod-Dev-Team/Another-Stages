package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.common.block.block_entity.CraftyCrateBlockEntity;

import java.util.Optional;

/** Crafty Crate uses vanilla crafting ids. A locked craft does not start. */
@Pseudo
@Mixin(value = CraftyCrateBlockEntity.class, remap = false)
public abstract class CraftyCrateBlockEntityMixin {
    @ModifyReturnValue(method = "getMatchingRecipe", at = @At("RETURN"), remap = false)
    private Optional<RecipeHolder<CraftingRecipe>> anotherStages$gate(
            Optional<RecipeHolder<CraftingRecipe>> found, CraftingInput input) {
        if (found.isPresent() && BotaniaStageGate.holderBlocked(found.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return found;
    }
}

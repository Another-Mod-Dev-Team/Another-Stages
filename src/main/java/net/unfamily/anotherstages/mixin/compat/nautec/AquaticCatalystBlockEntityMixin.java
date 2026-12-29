package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.blockentities.AquaticCatalystBlockEntity;
import com.breakinblocks.nautec.content.recipes.AquaticCatalystChannelingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Aquatic Catalyst (and Advanced Aquatic Catalyst subclass): {@code getRecipeForCache}
 * returns null while the channeling recipe is locked, so channeling never starts.
 */
@Pseudo
@Mixin(value = AquaticCatalystBlockEntity.class, remap = false)
public abstract class AquaticCatalystBlockEntityMixin {
    @WrapMethod(method = "getRecipeForCache", remap = false)
    private RecipeHolder<AquaticCatalystChannelingRecipe> anotherStages$gateCache(
            ItemStack input, Operation<RecipeHolder<AquaticCatalystChannelingRecipe>> original) {
        RecipeHolder<AquaticCatalystChannelingRecipe> holder = original.call(input);
        return NautecStageGate.holderBlocked(holder, (BlockEntity) (Object) this) ? null : holder;
    }
}

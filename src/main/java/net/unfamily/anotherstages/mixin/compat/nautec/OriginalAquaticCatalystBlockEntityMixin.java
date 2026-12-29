package net.unfamily.anotherstages.mixin.compat.nautec;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.portingdeadmods.nautec.content.blockentities.AquaticCatalystBlockEntity;
import com.portingdeadmods.nautec.content.recipes.AquaticCatalystChannelingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Original NauTec aquatic catalyst: {@code getRecipeForCache} returns null while
 * the channeling recipe is locked, so channeling never starts.
 */
@Pseudo
@Mixin(value = AquaticCatalystBlockEntity.class, remap = false)
public abstract class OriginalAquaticCatalystBlockEntityMixin {
    @WrapMethod(method = "getRecipeForCache", remap = false)
    private RecipeHolder<AquaticCatalystChannelingRecipe> anotherStages$gateCache(
            ItemStack input, Operation<RecipeHolder<AquaticCatalystChannelingRecipe>> original) {
        RecipeHolder<AquaticCatalystChannelingRecipe> holder = original.call(input);
        return NautecStageGate.holderBlocked(holder, (BlockEntity) (Object) this) ? null : holder;
    }
}

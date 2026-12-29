package net.unfamily.anotherstages.mixin.compat.stellaris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.stellaris.StellarisStageGate;
import org.exodusstudio.stellaris.common.blocks.entities.machines.BlenderBlockEntity;
import org.exodusstudio.stellaris.common.data.recipes.input.BlenderInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Blender: locked {@code stellaris:blending} holders resolve as unmatched.
 * Fallback vanilla crafting recipes used by the blender are also gated by id.
 */
@Pseudo
@Mixin(value = BlenderBlockEntity.class, remap = false)
public abstract class BlenderBlockEntityMixin {
    @ModifyExpressionValue(
            method = "resolveBlend",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;",
                            remap = false),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateBlending(Optional<RecipeHolder<?>> found) {
        return StellarisStageGate.gateHolder(found, (BlockEntity) (Object) this);
    }

    @WrapMethod(method = "craftingRecipeFor", remap = false)
    private CraftingRecipe anotherStages$gateCrafting(
            ServerLevel level, BlenderInput input, Operation<CraftingRecipe> original) {
        CraftingRecipe recipe = original.call(level, input);
        return StellarisStageGate.recipeBlocked(recipe, (BlockEntity) (Object) this) ? null : recipe;
    }
}

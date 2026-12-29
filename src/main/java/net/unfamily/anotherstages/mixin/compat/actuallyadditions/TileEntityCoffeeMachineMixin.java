package net.unfamily.anotherstages.mixin.compat.actuallyadditions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.ellpeck.actuallyadditions.mod.crafting.CoffeeIngredientRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityCoffeeMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.actuallyadditions.ActuallyAdditionsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Coffee Machine: a locked {@code coffee_ingredient} recipe is not applied while
 * brewing. Bean storage itself is tag-based and stays allowed.
 */
@Pseudo
@Mixin(value = TileEntityCoffeeMachine.class, remap = false)
public abstract class TileEntityCoffeeMachineMixin {
    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void anotherStages$push(
            Level level, BlockPos pos, BlockState state, TileEntityCoffeeMachine be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.push((BlockEntity) be);
    }

    @Inject(method = "serverTick", at = @At("RETURN"), remap = false)
    private static void anotherStages$pop(
            Level level, BlockPos pos, BlockState state, TileEntityCoffeeMachine be, CallbackInfo ci) {
        ActuallyAdditionsStageGate.pop();
    }

    @ModifyExpressionValue(
            method = "brew",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lde/ellpeck/actuallyadditions/mod/items/ItemCoffee;getIngredientRecipeFromStack(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;",
                            remap = false),
            remap = false)
    private RecipeHolder<CoffeeIngredientRecipe> anotherStages$gate(RecipeHolder<CoffeeIngredientRecipe> found) {
        return ActuallyAdditionsStageGate.gateHolder(found);
    }
}

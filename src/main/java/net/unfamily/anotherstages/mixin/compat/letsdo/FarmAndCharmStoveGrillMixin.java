package net.unfamily.anotherstages.mixin.compat.letsdo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.farm_and_charm.core.block.entity.StoveBlockEntity;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Stove grill uses vanilla campfire ids. Locked grill cooks do not start; placing the item stays allowed. */
@Pseudo
@Mixin(value = StoveBlockEntity.class, remap = false)
public abstract class FarmAndCharmStoveGrillMixin {
    @WrapOperation(
            method = "tickGrill",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/satisfy/farm_and_charm/core/block/entity/StoveBlockEntity;findGrillRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<CampfireCookingRecipe>> anotherStages$gateGrill(
            Level level, ItemStack stack, Operation<Optional<RecipeHolder<CampfireCookingRecipe>>> original) {
        Optional<RecipeHolder<CampfireCookingRecipe>> recipe = original.call(level, stack);
        if (recipe.isPresent() && LetsDoStageGate.holderBlocked(recipe.get(), (BlockEntity) (Object) this)) {
            return Optional.empty();
        }
        return recipe;
    }
}

package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.satisfy.farm_and_charm.core.block.CuttingBoardBlock;
import net.satisfy.farm_and_charm.core.recipe.CuttingBoardAssemblyRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.Optional;

@Pseudo
@Mixin(value = CuttingBoardBlock.class, remap = false)
public interface CuttingBoardBlockAccessor {
    @Invoker(value = "findAssembly", remap = false)
    static Optional<RecipeHolder<CuttingBoardAssemblyRecipe>> anotherStages$findAssembly(
            Level level, List<ItemStack> items) {
        throw new AssertionError();
    }
}

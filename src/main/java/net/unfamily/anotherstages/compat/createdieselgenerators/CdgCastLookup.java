package net.unfamily.anotherstages.compat.createdieselgenerators;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Lookup helpers for Create: Diesel Generators cast paths.
 * Mirrors the mod's own resolution so the stage gate sees the same holder that would
 * craft.
 * <p>
 * {@code CastingRecipe.matches(BasinBlockEntity, FluidStack)} resolves through the
 * Ponder-typed {@code BasinBlockEntity} hierarchy, which is not on the compile
 * classpath: the call goes through reflection to avoid a hard compile dependency.
 */
public final class CdgCastLookup {
    private CdgCastLookup() {}

    /** Cached {@code CastingRecipe.matches(BasinBlockEntity, FluidStack)} handle. */
    @Nullable
    private static volatile Method matchesMethod;

    /**
     * First casting recipe the spout would execute on the basin at {@code pos}.
     * Mirrors {@code BasinSpoutCasting.fillBlock}: all CASTING holders, filtered by the
     * mold + fluid at the target basin.
     */
    @Nullable
    public static RecipeHolder<?> findCastingHolder(Level level, BlockPos pos, FluidStack fluid) {
        if (level == null || level.isClientSide()) {
            return null;
        }
        if (!(level.getBlockEntity(pos) instanceof com.simibubi.create.content.processing.basin.BasinBlockEntity basin)) {
            return null;
        }
        List<RecipeHolder<com.jesz.createdieselgenerators.content.molds.CastingRecipe>> recipes =
                level.getRecipeManager()
                        .getAllRecipesFor(com.jesz.createdieselgenerators.CDGRecipes.CASTING.getType());
        for (RecipeHolder<com.jesz.createdieselgenerators.content.molds.CastingRecipe> holder : recipes) {
            if (recipeMatches(holder.value(), basin, fluid)) {
                return holder;
            }
        }
        return null;
    }

    /**
     * Reflective bridge to {@code CastingRecipe.matches(BasinBlockEntity, FluidStack)}:
     * invoked with the basin instance and the target fluid, same semantics as the
     * direct call, no Ponder classes on the compile classpath.
     */
    private static boolean recipeMatches(Object recipe, Object basin, Object fluid) {
        Method method = matchesMethod;
        if (method == null) {
            try {
                method = Class.forName(
                        "com.jesz.createdieselgenerators.content.molds.CastingRecipe")
                        .getMethod("matches",
                                com.simibubi.create.content.processing.basin.BasinBlockEntity.class,
                                net.neoforged.neoforge.fluids.FluidStack.class);
                method.setAccessible(true);
                matchesMethod = method;
            } catch (ReflectiveOperationException e) {
                return false;
            }
        }
        try {
            return (boolean) method.invoke(recipe, basin, fluid);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}

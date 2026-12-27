package net.unfamily.anotherstages.compat.create;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.recipe.RecipeStageGate;

import java.util.Optional;
import java.util.UUID;

/**
 * Catch-all gate for Create {@link FanProcessingType} implementations.
 * <p>
 * Addon fan types (Garnished dye blowing / freezing, Dreams n' Desires seething /
 * sanding / freezing / dragon breathing, …) register the fan type and the recipe type
 * under the <strong>same registry id</strong> ({@code garnished:freezing},
 * {@code dndesires:sanding}, …). The gate resolves that id from the Create fan-type
 * registry, looks the recipe type up by id, and stage-gates the matching single-item
 * recipe. Subject is the ItemEntity thrower via {@link CreateFanSubject}.
 * <p>
 * Vanilla Create types keep their dedicated per-type mixins and are skipped here so
 * the two paths never double-gate.
 */
public final class CreateFanTypeGate {
    private CreateFanTypeGate() {}

    public static boolean isBlocked(FanProcessingType type, ItemStack stack, Level level) {
        if (level == null || level.isClientSide() || stack == null || stack.isEmpty() || type == null) {
            return false;
        }
        ResourceLocation typeId = typeIdOf(type);
        if (typeId == null || CreateRecipeIds.VANILLA_FAN_TYPES.contains(typeId)) {
            // BLASTING / SMOKING / HAUNTING / SPLASHING are handled by the dedicated mixins.
            return false;
        }
        RecipeType<?> recipeType = recipeTypeOf(typeId);
        if (recipeType == null) {
            return false;
        }
        UUID owner = CreateFanSubject.current();
        Optional<? extends net.minecraft.world.item.crafting.RecipeHolder<?>> found =
                level.getRecipeManager().getRecipeFor(
                        (RecipeType) recipeType, new SingleRecipeInput(stack), level);
        return found
                .filter(AllRecipeTypes.CAN_BE_AUTOMATED)
                .map(holder -> RecipeStageGate.isBlockedForOwner(holder.id(), owner, level))
                .orElse(false);
    }

    /** Registry id of the fan processing type, e.g. {@code garnished:freezing}. */
    private static ResourceLocation typeIdOf(FanProcessingType type) {
        Registry<FanProcessingType> registry = com.simibubi.create.api.registry.CreateBuiltInRegistries.FAN_PROCESSING_TYPE;
        return registry.getKey(type);
    }

    /** Recipe type registered under the same id as the fan type (addon convention). */
    private static RecipeType<?> recipeTypeOf(ResourceLocation typeId) {
        return net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE.get(typeId);
    }
}

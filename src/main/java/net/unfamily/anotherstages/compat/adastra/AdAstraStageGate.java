package net.unfamily.anotherstages.compat.adastra;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeInstanceIds;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Stage gate for Ad Astra process machines.
 * Machines keep bare recipe values; ids are recovered from the recipe manager.
 * No owner still applies world-stage locks.
 */
public final class AdAstraStageGate {
    private AdAstraStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinAdAstra();
    }

    public static boolean recipeBlocked(@Nullable Recipe<?> recipe, @Nullable BlockEntity be) {
        if (!enabled() || recipe == null || be == null) {
            return false;
        }
        Level level = be.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        ResourceLocation id = idOf(recipe, level);
        return id != null && RecipeStageGate.isBlockedForMachine(id, be, level);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceLocation idOf(@Nullable Recipe<?> recipe, @Nullable Level level) {
        if (recipe == null || level == null || level.isClientSide()) {
            return null;
        }
        RecipeType type = recipe.getType();
        return RecipeInstanceIds.idOf(recipe, type, level.getRecipeManager().getAllRecipesFor(type), RecipeHolder::id);
    }
}

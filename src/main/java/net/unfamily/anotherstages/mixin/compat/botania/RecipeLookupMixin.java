package net.unfamily.anotherstages.mixin.compat.botania;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.botania.BotaniaStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.common.block.RecipeLookup;

import java.util.Collection;
import java.util.Optional;

/**
 * Botania 26 {@code RecipeLookup} is the shared process lookup. A locked holder
 * resolves as unmatched so the machine never starts. Client lookups are skipped.
 */
@Pseudo
@Mixin(value = RecipeLookup.class, remap = false)
public abstract class RecipeLookupMixin {
    @ModifyReturnValue(
            method = "getRecipeFor(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;)Ljava/util/Optional;",
            at = @At("RETURN"),
            remap = false)
    private static Optional<RecipeHolder<?>> anotherStages$gateLookup(
            Optional<RecipeHolder<?>> found, Level level, RecipeType<?> type, RecipeInput input) {
        return BotaniaStageGate.gateHolder(found, level);
    }

    @ModifyReturnValue(
            method = "getRecipeFor(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("RETURN"),
            remap = false)
    private static Optional<RecipeHolder<?>> anotherStages$gateLookupLevel(
            Optional<RecipeHolder<?>> found, Level level, RecipeType<?> type, RecipeInput input, Level recipeLevel) {
        return BotaniaStageGate.gateHolder(found, recipeLevel != null ? recipeLevel : level);
    }

    @ModifyReturnValue(method = "getAllRecipesFor", at = @At("RETURN"), remap = false)
    private static Collection<RecipeHolder<?>> anotherStages$filterAll(
            Collection<RecipeHolder<?>> found, Level level, RecipeType<?> type) {
        return BotaniaStageGate.filterHolders(found, level);
    }
}

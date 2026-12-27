package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.common.spell.effect.EffectCrush;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

/**
 * Crush spell: strip stage-locked crush recipes from the lookup list.
 * {@code crushItems} has no caster UUID, so world stages apply (player-stage rules fail-closed).
 */
@Pseudo
@Mixin(value = EffectCrush.class, remap = false)
public abstract class EffectCrushMixin {
    @WrapOperation(
            method = "crushItems",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;"),
            remap = false)
    private static List<RecipeHolder<?>> anotherStages$gateCrushRecipes(
            RecipeManager manager,
            RecipeType<?> type,
            Operation<List<RecipeHolder<?>>> original,
            Level level,
            List<ItemEntity> items,
            int maxItemCrush) {
        List<RecipeHolder<?>> recipes = original.call(manager, type);
        if (recipes == null || recipes.isEmpty() || !ArsNouveauStageGate.enabled()) {
            return recipes;
        }
        List<RecipeHolder<?>> kept = new ArrayList<>(recipes.size());
        for (RecipeHolder<?> holder : recipes) {
            if (!ArsNouveauStageGate.blockedHolder(holder, null, level, null)) {
                kept.add(holder);
            }
        }
        return kept;
    }
}

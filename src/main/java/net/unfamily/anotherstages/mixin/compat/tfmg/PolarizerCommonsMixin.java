package net.unfamily.anotherstages.mixin.compat.tfmg;

import com.drmangotea.tfmg.recipes.PolarizingRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeType;
import net.unfamily.anotherstages.compat.tfmg.TfmgStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFMG Polarizer: a stage-locked {@code tfmg:polarizing} recipe is never acquired in
 * {@code onInventoryChanged} (via the static {@code PolarizerCommons.getRecipe}, which
 * also feeds the in-world lightning conversion) and {@code performRecipe} never
 * applies one mid-charge — no capacitor charge drain, no polarized output.
 * <p>
 * Gating the static lookup also blocks the {@code PolarizeByLightningEvent} path, so
 * a struck item entity of a locked recipe keeps its vanilla lightning behavior.
 */
@Pseudo
@Mixin(
        value = com.drmangotea.tfmg.content.electricity.utilities.polarizer.PolarizerCommons.class,
        remap = false)
public abstract class PolarizerCommonsMixin {
    @WrapMethod(
            method = "getRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;",
            remap = false)
    private static java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<PolarizingRecipe>> anotherStages$gateLookup(
            net.minecraft.world.level.Level level,
            net.minecraft.world.item.ItemStack stack,
            Operation<java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<PolarizingRecipe>>> original) {
        var found = original.call(level, stack);
        if (!AsConfig.mixinTfmg() || found.isEmpty()) {
            return found;
        }
        // No block entity in the static path: gate without owner (world stages still apply).
        var id = TfmgStageGate.idOf(
                found.get().value(),
                com.drmangotea.tfmg.registry.TFMGRecipeTypes.POLARIZING.getType(),
                level);
        if (id != null && net.unfamily.anotherstages.recipe.RecipeStageGate.isBlockedForOwner(id, null, level)) {
            return java.util.Optional.empty();
        }
        return found;
    }
}

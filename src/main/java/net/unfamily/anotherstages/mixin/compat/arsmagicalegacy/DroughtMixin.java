package net.unfamily.anotherstages.mixin.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellCastContext;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellModifier;
import at.minecraftschurli.mods.arsmagicalegacy.recipe.spelltransformation.SpellTransformationRecipe;
import at.minecraftschurli.mods.arsmagicalegacy.spell.component.Drought;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.unfamily.anotherstages.compat.arsmagicalegacy.ArsMagicaLegacyStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

/**
 * Drought transformation lookup: a locked {@code spell_transformation} returns empty
 * so the block is not replaced. Waterlogging still runs.
 */
@Pseudo
@Mixin(value = Drought.class, remap = false)
public abstract class DroughtMixin {
    @Unique
    private static final ThreadLocal<Player> ANOTHER_STAGES_CASTER = new ThreadLocal<>();

    @Inject(method = "castBlock", at = @At("HEAD"), remap = false)
    private void anotherStages$captureCaster(
            List<SpellModifier> modifiers,
            SpellCastContext context,
            BlockHitResult hit,
            CallbackInfoReturnable<?> cir) {
        ANOTHER_STAGES_CASTER.set(context != null && context.caster() instanceof Player player ? player : null);
    }

    @Inject(method = "castBlock", at = @At("RETURN"), remap = false)
    private void anotherStages$clearCaster(
            List<SpellModifier> modifiers,
            SpellCastContext context,
            BlockHitResult hit,
            CallbackInfoReturnable<?> cir) {
        ANOTHER_STAGES_CASTER.remove();
    }

    @WrapOperation(
            method = "castBlock",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<SpellTransformationRecipe>> anotherStages$gateLookup(
            RecipeManager manager,
            RecipeType<SpellTransformationRecipe> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<SpellTransformationRecipe>>> original) {
        Optional<RecipeHolder<SpellTransformationRecipe>> holder = original.call(manager, type, input, level);
        if (holder.isEmpty()) {
            return holder;
        }
        if (ArsMagicaLegacyStageGate.enabled()
                && ArsMagicaLegacyStageGate.transformationHolderBlocked(
                        holder.get(), ANOTHER_STAGES_CASTER.get(), level)) {
            return Optional.empty();
        }
        return holder;
    }
}

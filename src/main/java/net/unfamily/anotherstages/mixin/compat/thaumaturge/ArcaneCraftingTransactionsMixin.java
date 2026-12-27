package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.api.recipe.ArcaneCraftingTransaction;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.content.workbench.ArcaneCraftingTransactions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Server Arcane Workbench matching does not call {@code findMatchingArcaneRecipe}.
 * A locked match is returned as {@code RESEARCH_LOCKED} so preview / craft fail
 * without consuming ingredients. Subject is the interacting player.
 */
@Pseudo
@Mixin(value = ArcaneCraftingTransactions.class, remap = false)
public abstract class ArcaneCraftingTransactionsMixin {
    @Inject(method = "match", at = @At("RETURN"), cancellable = true, remap = false)
    private static void anotherStages$gateMatch(
            ServerLevel level,
            ServerPlayer player,
            IArcaneCraftingInput input,
            CallbackInfoReturnable<Object> cir) {
        Object match = cir.getReturnValue();
        if (match == null || !ThaumaturgeStageGate.enabled()) {
            return;
        }
        try {
            Method holderMethod = match.getClass().getDeclaredMethod("holder");
            holderMethod.setAccessible(true);
            Object holderObj = holderMethod.invoke(match);
            if (!(holderObj instanceof RecipeHolder<?> holder)) {
                return;
            }
            if (!ThaumaturgeStageGate.blockedHolder(holder, null, level, player)) {
                return;
            }
            Constructor<?> ctor =
                    match.getClass().getDeclaredConstructor(RecipeHolder.class, ArcaneCraftingTransaction.Failure.class);
            ctor.setAccessible(true);
            cir.setReturnValue(ctor.newInstance(holder, ArcaneCraftingTransaction.Failure.RESEARCH_LOCKED));
        } catch (ReflectiveOperationException ignored) {
            // Thaumaturge internals changed; leave the original match.
        }
    }
}

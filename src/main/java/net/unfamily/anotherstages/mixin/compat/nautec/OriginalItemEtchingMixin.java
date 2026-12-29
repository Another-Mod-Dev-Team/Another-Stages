package net.unfamily.anotherstages.mixin.compat.nautec;

import com.portingdeadmods.nautec.content.recipes.ItemEtchingRecipe;
import com.portingdeadmods.nautec.events.helper.ItemEtching;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.nautec.NautecStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.UUID;

/**
 * Original NauTec in-world item etching. The lookup has no block entity: the
 * item thrower UUID is the subject when present; otherwise world stages still
 * apply (player-scoped rules fail-closed).
 */
@Pseudo
@Mixin(value = ItemEtching.class, remap = false)
public abstract class OriginalItemEtchingMixin {
    @Inject(method = "processItemEtching", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateProcess(ItemEntity item, Level level, CallbackInfo ci) {
        if (!NautecStageGate.enabled() || level == null || level.isClientSide() || item == null) {
            return;
        }
        Optional<ItemEtchingRecipe> found = anotherStages$lookup(item.getItem(), level);
        if (found.isEmpty()) {
            return;
        }
        UUID thrower = null;
        Entity owner = item.getOwner();
        if (owner != null) {
            thrower = owner.getUUID();
        }
        if (NautecStageGate.recipeBlockedForOwner(found.get(), thrower, level)) {
            ci.cancel();
        }
    }

    @Invoker("getEtchingRecipe")
    static Optional<ItemEtchingRecipe> anotherStages$lookup(ItemStack stack, Level level) {
        throw new AssertionError();
    }
}

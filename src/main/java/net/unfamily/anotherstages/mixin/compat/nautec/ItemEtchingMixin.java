package net.unfamily.anotherstages.mixin.compat.nautec;

import com.breakinblocks.nautec.content.recipes.ItemEtchingRecipe;
import com.breakinblocks.nautec.events.helper.ItemEtching;
import net.minecraft.server.level.ServerLevel;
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
 * In-world item etching ({@code nautec:item_etching}). The lookup has no block
 * entity: the item thrower UUID is the subject when present; otherwise world
 * stages still apply (player-scoped rules fail-closed).
 */
@Pseudo
@Mixin(value = ItemEtching.class, remap = false)
public abstract class ItemEtchingMixin {
    @Inject(method = "processItemEtching", at = @At("HEAD"), cancellable = true, remap = false)
    private static void anotherStages$gateProcess(ItemEntity item, Level level, CallbackInfo ci) {
        if (!NautecStageGate.enabled() || !(level instanceof ServerLevel server) || item == null) {
            return;
        }
        Optional<ItemEtchingRecipe> found = anotherStages$lookup(item.getItem(), server);
        if (found.isEmpty()) {
            return;
        }
        UUID thrower = null;
        Entity owner = item.getOwner();
        if (owner != null) {
            thrower = owner.getUUID();
        }
        if (NautecStageGate.recipeBlockedForOwner(found.get(), thrower, server)) {
            ci.cancel();
        }
    }

    @Invoker("getEtchingRecipe")
    static Optional<ItemEtchingRecipe> anotherStages$lookup(ItemStack stack, ServerLevel level) {
        throw new AssertionError();
    }
}

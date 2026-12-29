package net.unfamily.anotherstages.mixin.compat.draconicevolution;

import com.brandon3055.draconicevolution.api.crafting.IFusionRecipe;
import com.brandon3055.draconicevolution.blocks.tileentity.TileFusionCraftingCore;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.draconicevolution.DraconicEvolutionStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fusion Crafting core: a stage-locked fusion recipe never starts.
 * {@code startCraft()} resolves the recipe, commits it as active, then checks
 * {@code canStartCraft}; we clear the active recipe right after commit so the
 * state machine never reaches START and the craft does not begin.
 */
@Mixin(value = TileFusionCraftingCore.class, remap = false)
public abstract class TileFusionCraftingCoreMixin {
    @Inject(
            method = "startCraft",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/brandon3055/draconicevolution/blocks/tileentity/TileFusionCraftingCore;setActiveRecipe(Lnet/minecraft/world/item/crafting/RecipeHolder;)V",
                    shift = At.Shift.AFTER),
            cancellable = true,
            remap = false)
    private void anotherStages$gateStart(CallbackInfo ci) {
        TileFusionCraftingCore core = (TileFusionCraftingCore) (Object) this;
        RecipeHolder<IFusionRecipe> active = core.getActiveRecipe();
        if (active == null) {
            return;
        }
        if (DraconicEvolutionStageGate.recipeBlocked(active.value(), active.id(), core)) {
            core.setActiveRecipe(null);
            ci.cancel();
        }
    }
}

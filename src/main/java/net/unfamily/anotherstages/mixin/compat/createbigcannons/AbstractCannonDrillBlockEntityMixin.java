package net.unfamily.anotherstages.mixin.compat.createbigcannons;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.createbigcannons.CbcStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Create Big Cannons cannon drill (boring): the two drill paths resolve their
 * {@code createbigcannons:drill_boring} block recipe through the static
 * {@code getBlockRecipe(BlockState, Direction)} (no level available there), so the
 * gate modifies the two call results inside the instance paths where the drill BE —
 * and its level — is in scope. A stage-locked boring recipe resolves as {@code null}:
 * the drill treats the unbored block as non-borable and stalls, exactly like an
 * unmatched block. No lubricant is drained and no block state changes.
 * <p>
 * The expression keep matches the mod's acquisition semantics; the drill re-scans
 * after a stage grant and bores normally.
 */
@Pseudo
@Mixin(value = rbasamoyai.createbigcannons.crafting.boring.AbstractCannonDrillBlockEntity.class, remap = false)
public abstract class AbstractCannonDrillBlockEntityMixin {
    @ModifyExpressionValue(
            method = "initialCollide",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lrbasamoyai/createbigcannons/crafting/boring/AbstractCannonDrillBlockEntity;getBlockRecipe(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Lrbasamoyai/createbigcannons/crafting/boring/DrillBoringBlockRecipe;",
                            remap = false),
            remap = false)
    private rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe anotherStages$gateInitialCollide(
            rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe recipe) {
        return anotherStages$gate(recipe);
    }

    @ModifyExpressionValue(
            method = "collideWithContraptionToBore",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lrbasamoyai/createbigcannons/crafting/boring/AbstractCannonDrillBlockEntity;getBlockRecipe(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Lrbasamoyai/createbigcannons/crafting/boring/DrillBoringBlockRecipe;",
                            remap = false),
            remap = false)
    private rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe anotherStages$gateCollideToBore(
            rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe recipe) {
        return anotherStages$gate(recipe);
    }

    /** Nulls the recipe when stage-locked for this drill. */
    private rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe anotherStages$gate(
            rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe recipe) {
        if (recipe == null || !AsConfig.mixinCreateBigCannons()) {
            return recipe;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        return CbcStageGate.isBlockRecipeBlocked(recipe, self, self.getLevel()) ? null : recipe;
    }
}

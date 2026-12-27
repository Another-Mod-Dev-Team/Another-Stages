package net.unfamily.anotherstages.mixin.compat.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.ResourcefulFurnaceTile;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.industrialforegoing.IndustrialForegoingStageGate;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Resourceful Furnace: clear a stage-locked vanilla smelting recipe so cooking does not start. */
@Pseudo
@Mixin(value = ResourcefulFurnaceTile.class, remap = false)
public abstract class ResourcefulFurnaceTileMixin {
    @Shadow
    private SmeltingRecipe[] recipes;

    @Inject(method = "checkForRecipe", at = @At("RETURN"), remap = false)
    private void anotherStages$gate(int slot, CallbackInfo ci) {
        if (!AsConfig.mixinIndustrialForegoing() || this.recipes == null || slot < 0 || slot >= this.recipes.length) {
            return;
        }
        SmeltingRecipe recipe = this.recipes[slot];
        BlockEntity be = (BlockEntity) (Object) this;
        Level level = be.getLevel();
        if (recipe == null || level == null || level.isClientSide()) {
            return;
        }
        ResourceLocation id = IndustrialForegoingStageGate.idOf(recipe, level);
        if (id != null && RecipeStageGate.isBlockedForMachine(id, be, level)) {
            this.recipes[slot] = null;
        }
    }
}

package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.meadow.core.block.entity.CheeseFormBlockEntity;
import net.satisfy.meadow.core.recipes.CheeseFormRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cheese Form: a locked press does not start. Adding milk / rennet stays allowed
 * because {@code recipeFor} is also used by insert checks.
 */
@Pseudo
@Mixin(value = CheeseFormBlockEntity.class, remap = false)
public abstract class MeadowCheeseFormBlockEntityMixin {
    @Shadow(remap = false)
    private ItemStack milk;

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateTurn(Level level, BlockPos pos, CallbackInfo ci) {
        if (level == null || level.isClientSide()) {
            return;
        }
        CheeseFormRecipe recipe = CheeseFormBlockEntity.recipeFor(level, this.milk);
        if (recipe != null && LetsDoStageGate.bareBlocked(recipe, (BlockEntity) (Object) this)) {
            ci.cancel();
        }
    }
}

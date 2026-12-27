package net.unfamily.anotherstages.mixin.compat.mysticalagriculture;

import com.blakebr0.cucumber.inventory.BaseItemStackHandler;
import com.blakebr0.mysticalagriculture.container.EnchanterContainer;
import com.blakebr0.mysticalagriculture.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.mysticalagriculture.MysticalAgricultureStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/** Enchanter GUI: clear a stage-locked result so the craft cannot be taken. */
@Pseudo
@Mixin(value = EnchanterContainer.class, remap = false)
public abstract class EnchanterContainerMixin {
    @Shadow
    @Final
    private Level level;

    @Shadow
    @Final
    private Container result;

    @Shadow
    @Final
    private BaseItemStackHandler inventory;

    @Inject(method = "slotsChanged", at = @At("RETURN"), remap = false)
    private void anotherStages$gateResult(Container container, CallbackInfo ci) {
        if (this.level == null || this.level.isClientSide() || this.result == null) {
            return;
        }
        ItemStack current = this.result.getItem(0);
        if (current == null || current.isEmpty()) {
            return;
        }
        CraftingInput input = this.inventory.toShapelessCraftingInput(0, 3);
        Optional<? extends RecipeHolder<?>> recipe = this.level
                .getRecipeManager()
                .getRecipeFor(ModRecipeTypes.ENCHANTER.get(), input, this.level);
        BlockPos pos = ((EnchanterContainer) (Object) this).getBlockPos();
        if (recipe.isPresent()
                && MysticalAgricultureStageGate.enchanterBlocked(recipe.get(), this.level, pos)) {
            this.result.setItem(0, ItemStack.EMPTY);
        }
    }
}

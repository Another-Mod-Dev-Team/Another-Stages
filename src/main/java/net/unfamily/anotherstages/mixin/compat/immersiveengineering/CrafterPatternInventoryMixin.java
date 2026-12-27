package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.common.blocks.metal.CrafterPatternInventory;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Assembler patterns: clear a stage-locked vanilla crafting recipe so the craft does not start. */
@Pseudo
@Mixin(value = CrafterPatternInventory.class, remap = false)
public abstract class CrafterPatternInventoryMixin {
    @Shadow
    public Recipe<CraftingInput> recipe;

    @WrapMethod(method = "recalculateOutput", remap = false)
    private void anotherStages$gateRecalculate(Level level, Operation<Void> original) {
        original.call(level);
        if (ImmersiveEngineeringStageGate.craftingBlocked(this.recipe, level)) {
            this.recipe = null;
        }
    }
}

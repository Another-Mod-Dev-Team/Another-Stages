package net.unfamily.anotherstages.mixin.compat.powah;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.powah.PowahStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import owmii.powah.block.energizing.EnergizingOrbBlockEntity;
import owmii.powah.block.energizing.EnergizingRecipe;
import owmii.powah.lib.logistics.energy.Energy;

/** After recipe match, drop a stage-locked energizing recipe and reset the orb buffer. */
@Pseudo
@Mixin(value = EnergizingOrbBlockEntity.class, remap = false)
public abstract class EnergizingOrbBlockEntityMixin {
    @Shadow
    private RecipeHolder<EnergizingRecipe> recipe;

    @Shadow
    public abstract Energy getBuffer();

    @Shadow
    public abstract void setContainRecipe(boolean containRecipe);

    @WrapMethod(method = "checkRecipe", remap = false)
    private void anotherStages$gateCheckRecipe(Operation<Void> original) {
        original.call();
        if (!PowahStageGate.orbRecipeBlocked(this.recipe, (BlockEntity) (Object) this)) {
            return;
        }
        this.recipe = null;
        Energy buffer = this.getBuffer();
        buffer.setCapacity(0);
        buffer.setStored(0);
        buffer.setTransfer(0);
        this.setContainRecipe(false);
        ((EnergizingOrbBlockEntity) (Object) this).sync(1);
    }
}

package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.entity.job.SmelterJob;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.occultism.OccultismStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

/** Smelter spirit uses vanilla cooking ids. A locked recipe does not start. */
@Pseudo
@Mixin(value = SmelterJob.class, remap = false)
public abstract class SmelterJobMixin {
    @Shadow(remap = false)
    protected Optional<RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe>> currentRecipe;

    @Shadow(remap = false)
    protected Optional<RecipeHolder<net.minecraft.world.item.crafting.BlastingRecipe>> currentRecipeBlast;

    @Shadow(remap = false)
    protected Optional<RecipeHolder<net.minecraft.world.item.crafting.SmokingRecipe>> currentRecipeSmoke;

    @Shadow(remap = false)
    protected Optional<RecipeHolder<net.minecraft.world.item.crafting.CampfireCookingRecipe>> currentRecipeCamp;

    @Shadow(remap = false)
    protected int smeltingTimer;

    @WrapMethod(method = "update", remap = false)
    private void anotherStages$gateUpdate(Operation<Void> original) {
        if (blocked()) {
            clear();
            return;
        }
        original.call();
        if (blocked()) {
            clear();
        }
    }

    private boolean blocked() {
        SpiritEntity entity = ((SpiritJobAccessor) this).anotherStages$entity();
        if (entity == null) {
            return false;
        }
        return locked(this.currentRecipe, entity)
                || locked(this.currentRecipeBlast, entity)
                || locked(this.currentRecipeSmoke, entity)
                || locked(this.currentRecipeCamp, entity);
    }

    private boolean locked(Optional<? extends RecipeHolder<?>> recipe, SpiritEntity entity) {
        return recipe != null
                && recipe.isPresent()
                && OccultismStageGate.holderBlockedForOwner(
                        recipe.get(), OccultismStageGate.spiritOwner(entity), entity.level());
    }

    private void clear() {
        this.currentRecipe = Optional.empty();
        this.currentRecipeBlast = Optional.empty();
        this.currentRecipeSmoke = Optional.empty();
        this.currentRecipeCamp = Optional.empty();
        this.smeltingTimer = 0;
    }
}

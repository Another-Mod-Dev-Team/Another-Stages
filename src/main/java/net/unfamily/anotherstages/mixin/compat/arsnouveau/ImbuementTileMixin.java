package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.api.imbuement_chamber.IImbuementRecipe;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Imbuement Chamber process: locked recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = ImbuementTile.class, remap = false)
public abstract class ImbuementTileMixin {
    @WrapMethod(method = "getRecipeNow", remap = false)
    private RecipeHolder<? extends IImbuementRecipe> anotherStages$gateRecipe(
            Operation<RecipeHolder<? extends IImbuementRecipe>> original) {
        RecipeHolder<? extends IImbuementRecipe> holder = original.call();
        BlockEntity be = (BlockEntity) (Object) this;
        if (holder != null && ArsNouveauStageGate.blockedHolder(holder, be, be.getLevel(), null)) {
            return null;
        }
        return holder;
    }
}

package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Thaumatorium process: a locked crucible recipe does not start. Catalyst insert stays allowed. */
@Pseudo
@Mixin(value = BlockEntityThaumatorium.class, remap = false)
public abstract class BlockEntityThaumatoriumMixin {
    @WrapMethod(method = "recipe", remap = false)
    private CrucibleRecipe anotherStages$gateRecipe(
            ServerLevel level, ResourceLocation id, Operation<CrucibleRecipe> original) {
        CrucibleRecipe recipe = original.call(level, id);
        if (recipe != null
                && ThaumaturgeStageGate.blockedId(id, (BlockEntity) (Object) this, level, null)) {
            return null;
        }
        return recipe;
    }
}

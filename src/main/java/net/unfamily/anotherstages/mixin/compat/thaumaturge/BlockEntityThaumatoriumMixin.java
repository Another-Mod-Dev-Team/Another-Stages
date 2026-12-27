package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Thaumatorium process: a locked crucible recipe does not start. Catalyst insert stays allowed. */
@Pseudo
@Mixin(value = BlockEntityThaumatorium.class, remap = false)
public abstract class BlockEntityThaumatoriumMixin {
    @WrapMethod(method = "findRecipe", remap = false)
    private RecipeHolder<?> anotherStages$gateFind(
            ServerLevel level, Identifier id, Operation<RecipeHolder<?>> original) {
        RecipeHolder<?> holder = original.call(level, id);
        if (holder != null
                && ThaumaturgeStageGate.blockedHolder(
                        holder, (BlockEntity) (Object) this, level, null)) {
            return null;
        }
        return holder;
    }
}

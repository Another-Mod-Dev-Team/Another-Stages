package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.common.blockentity.HellfireForgeBlockEntity;
import com.breakinblocks.neovitae.common.recipe.forge.ForgeInput;
import com.breakinblocks.neovitae.common.recipe.forge.ForgeRecipe;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.compat.neovitae.NeoVitaeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/** Hellfire Forge: locked recipes do not start. Insert stays allowed. */
@Pseudo
@Mixin(value = HellfireForgeBlockEntity.class, remap = false)
public abstract class HellfireForgeBlockEntityMixin {
    private static final ThreadLocal<HellfireForgeBlockEntity> CURRENT = new ThreadLocal<>();

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private static void anotherStages$begin(
            Level level, BlockPos pos, BlockState state, HellfireForgeBlockEntity be, CallbackInfo ci) {
        CURRENT.set(be);
    }

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private static void anotherStages$end(
            Level level, BlockPos pos, BlockState state, HellfireForgeBlockEntity be, CallbackInfo ci) {
        CURRENT.remove();
    }

    @WrapMethod(method = "findRecipe", remap = false)
    private static Optional<RecipeHolder<ForgeRecipe>> anotherStages$gateFind(
            Level level,
            ForgeInput input,
            RecipeManager.CachedCheck<ForgeInput, ForgeRecipe> cache,
            Operation<Optional<RecipeHolder<ForgeRecipe>>> original) {
        Optional<RecipeHolder<ForgeRecipe>> found = original.call(level, input, cache);
        HellfireForgeBlockEntity be = CURRENT.get();
        if (found.isPresent()
                && NeoVitaeStageGate.blockedHolder(found.get(), (BlockEntity) be, level, null)) {
            return Optional.empty();
        }
        return found;
    }
}

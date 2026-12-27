package net.unfamily.anotherstages.mixin.compat.neovitae;

import com.breakinblocks.neovitae.common.blockentity.SanguineCrafterBlockEntity;
import com.breakinblocks.neovitae.common.recipe.forge.ForgeInput;
import com.breakinblocks.neovitae.common.recipe.forge.ForgeRecipe;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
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
import java.util.UUID;

/**
 * Sanguine Crafter: locked vanilla crafting / packing / tabula / forge plans do not start.
 * Native {@code getOwner()} is preferred; no owner still applies world-stage locks.
 * Packing lookup lives in static {@code packingResult}, so a tick ThreadLocal supplies the BE.
 */
@Pseudo
@Mixin(value = SanguineCrafterBlockEntity.class, remap = false)
public abstract class SanguineCrafterBlockEntityMixin {
    private static final ThreadLocal<SanguineCrafterBlockEntity> CURRENT = new ThreadLocal<>();

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private static void anotherStages$begin(
            Level level, BlockPos pos, BlockState state, SanguineCrafterBlockEntity be, CallbackInfo ci) {
        CURRENT.set(be);
    }

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private static void anotherStages$end(
            Level level, BlockPos pos, BlockState state, SanguineCrafterBlockEntity be, CallbackInfo ci) {
        CURRENT.remove();
    }

    @WrapOperation(
            method = {"planCrafting", "planTabula"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateLookup(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        SanguineCrafterBlockEntity self = (SanguineCrafterBlockEntity) (Object) this;
        UUID owner = self.getOwner();
        if (found.isPresent()
                && NeoVitaeStageGate.blockedHolder(found.get(), (BlockEntity) (Object) this, level, owner)) {
            return Optional.empty();
        }
        return found;
    }

    @WrapOperation(
            method = "packingResult",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private static Optional<RecipeHolder<?>> anotherStages$gatePacking(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        SanguineCrafterBlockEntity be = CURRENT.get();
        UUID owner = be != null ? be.getOwner() : null;
        if (found.isPresent()
                && NeoVitaeStageGate.blockedHolder(found.get(), (BlockEntity) be, level, owner)) {
            return Optional.empty();
        }
        return found;
    }

    @WrapOperation(
            method = "planForge",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/breakinblocks/neovitae/common/blockentity/SanguineCrafterBlockEntity;findForge(Lnet/minecraft/server/level/ServerLevel;Lcom/breakinblocks/neovitae/common/recipe/forge/ForgeInput;)Ljava/util/Optional;"),
            remap = false)
    private Optional<ForgeRecipe> anotherStages$gateForge(
            ServerLevel level, ForgeInput input, Operation<Optional<ForgeRecipe>> original) {
        Optional<ForgeRecipe> found = original.call(level, input);
        SanguineCrafterBlockEntity self = (SanguineCrafterBlockEntity) (Object) this;
        if (found.isPresent()
                && NeoVitaeStageGate.blockedRecipe(
                        found.get(), (BlockEntity) (Object) this, level, self.getOwner())) {
            return Optional.empty();
        }
        return found;
    }
}

package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

/**
 * Arcane Workbench also crafts vanilla crafting recipes. Those ids are gated with
 * the interacting player, same as a crafting table.
 */
@Pseudo
@Mixin(value = MenuArcaneWorkbench.class, remap = false)
public abstract class MenuArcaneWorkbenchMixin {
    @Shadow(remap = false)
    @Final
    private Player player;

    @WrapMethod(method = "findVanillaRecipe", remap = false)
    private Optional<RecipeHolder<CraftingRecipe>> anotherStages$gateVanilla(
            ServerLevel level, CraftingInput input, Operation<Optional<RecipeHolder<CraftingRecipe>>> original) {
        Optional<RecipeHolder<CraftingRecipe>> found = original.call(level, input);
        if (found.isPresent() && ThaumaturgeStageGate.blockedHolder(found.get(), null, level, this.player)) {
            return Optional.empty();
        }
        return found;
    }
}

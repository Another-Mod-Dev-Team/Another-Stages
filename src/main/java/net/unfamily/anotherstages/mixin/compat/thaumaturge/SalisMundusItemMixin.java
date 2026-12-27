package net.unfamily.anotherstages.mixin.compat.thaumaturge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.leclowndu93150.thaumaturge.content.item.SalisMundusItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.unfamily.anotherstages.compat.thaumaturge.ThaumaturgeStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Salis Mundus dust triggers are player-interactive datapack recipes.
 * Returning empty from the lookup skips shrink / execute / FX.
 */
@Pseudo
@Mixin(value = SalisMundusItem.class, remap = false)
public abstract class SalisMundusItemMixin {
    @WrapOperation(
            method = "useOn",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            remap = false)
    private Optional<RecipeHolder<?>> anotherStages$gateDust(
            RecipeManager manager,
            RecipeType<?> type,
            RecipeInput input,
            Level level,
            Operation<Optional<RecipeHolder<?>>> original,
            UseOnContext context) {
        Optional<RecipeHolder<?>> found = original.call(manager, type, input, level);
        Player player = context.getPlayer();
        if (found.isPresent() && ThaumaturgeStageGate.blockedHolder(found.get(), null, level, player)) {
            return Optional.empty();
        }
        return found;
    }
}

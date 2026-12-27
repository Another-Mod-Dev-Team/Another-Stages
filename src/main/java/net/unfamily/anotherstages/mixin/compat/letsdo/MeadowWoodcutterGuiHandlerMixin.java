package net.unfamily.anotherstages.mixin.compat.letsdo;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.satisfy.meadow.client.gui.handler.WoodcutterGuiHandler;
import net.satisfy.meadow.core.recipes.WoodcuttingRecipe;
import net.unfamily.anotherstages.compat.letsdo.LetsDoStageGate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Woodcutter is a player GUI. A locked woodcutting recipe leaves the result empty. */
@Pseudo
@Mixin(value = WoodcutterGuiHandler.class, remap = false)
public abstract class MeadowWoodcutterGuiHandlerMixin {
    @Shadow(remap = false)
    @Final
    private Level world;

    @Shadow(remap = false)
    private List<RecipeHolder<WoodcuttingRecipe>> availableRecipes;

    @Shadow(remap = false)
    @Final
    private DataSlot selectedRecipe;

    @Shadow(remap = false)
    Slot outputSlot;

    @Shadow(remap = false)
    @Final
    ResultContainer output;

    @Unique
    private Player anotherStages$player;

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;)V",
            at = @At("TAIL"),
            remap = false)
    private void anotherStages$capturePlayerShort(int containerId, Inventory inventory, CallbackInfo ci) {
        this.anotherStages$player = inventory.player;
    }

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/SimpleContainer;)V",
            at = @At("TAIL"),
            remap = false)
    private void anotherStages$capturePlayer(
            int containerId,
            Inventory inventory,
            ContainerLevelAccess access,
            net.minecraft.world.SimpleContainer container,
            CallbackInfo ci) {
        this.anotherStages$player = inventory.player;
    }

    @Inject(method = "populateResult", at = @At("TAIL"), remap = false)
    private void anotherStages$gateResult(CallbackInfo ci) {
        if (this.availableRecipes == null || this.anotherStages$player == null) {
            return;
        }
        int selected = this.selectedRecipe == null ? -1 : this.selectedRecipe.get();
        if (selected < 0 || selected >= this.availableRecipes.size()) {
            return;
        }
        RecipeHolder<WoodcuttingRecipe> holder = this.availableRecipes.get(selected);
        if (LetsDoStageGate.holderBlockedForPlayer(holder, this.anotherStages$player, this.world)) {
            this.outputSlot.set(ItemStack.EMPTY);
            this.output.setItem(0, ItemStack.EMPTY);
        }
    }
}

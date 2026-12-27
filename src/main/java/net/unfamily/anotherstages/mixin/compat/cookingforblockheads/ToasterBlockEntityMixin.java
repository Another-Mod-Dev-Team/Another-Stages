package net.unfamily.anotherstages.mixin.compat.cookingforblockheads;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.blay09.mods.cookingforblockheads.block.entity.ToasterBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.cookingforblockheads.CookingForBlockheadsStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Toaster: skip a stage-locked toast so the item is not converted. Insert stays allowed. */
@Pseudo
@Mixin(value = ToasterBlockEntity.class, remap = false)
public abstract class ToasterBlockEntityMixin {
    @WrapMethod(method = "toastItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", remap = false)
    private ItemStack anotherStages$gateToast(ItemStack stack, Operation<ItemStack> original) {
        if (CookingForBlockheadsStageGate.toasterBlocked(stack, (BlockEntity) (Object) this)) {
            return stack;
        }
        return original.call(stack);
    }
}

package net.unfamily.anotherstages.item.curio;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/** Curios API calls. Loaded only after {@link AsCurios#loaded()} is true. */
final class AsCuriosAccess {
    private AsCuriosAccess() {}

    static ItemStack findEquippedBundle(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .map(handler -> {
                    for (var entry : handler.getCurios().values()) {
                        var stacks = entry.getStacks();
                        for (int i = 0; i < stacks.getSlots(); i++) {
                            ItemStack s = stacks.getStackInSlot(i);
                            if (!s.isEmpty() && s.getItem() instanceof StageBundleItem) {
                                return s;
                            }
                        }
                    }
                    return ItemStack.EMPTY;
                })
                .orElse(ItemStack.EMPTY);
    }

    static Map<String, Integer> equippedRuleCounts(LivingEntity entity) {
        Map<String, Integer> counts = new HashMap<>();
        var maybeInv = CuriosApi.getCuriosInventory(entity);
        if (maybeInv.isEmpty()) {
            return counts;
        }
        for (var entry : maybeInv.get().getCurios().values()) {
            var stacks = entry.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (s.isEmpty()) {
                    continue;
                }
                String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                if (CurioRuntimeRules.get(id) != null) {
                    counts.merge(id, 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    static void forEachSlot(LivingEntity entity, BiConsumer<ItemStack, Runnable> visitor) {
        var maybeInv = CuriosApi.getCuriosInventory(entity);
        if (maybeInv.isEmpty()) {
            return;
        }
        for (var entry : maybeInv.get().getCurios().values()) {
            var stacks = entry.getStacks();
            if (stacks instanceof net.neoforged.neoforge.items.IItemHandlerModifiable modifiable) {
                for (int i = 0; i < modifiable.getSlots(); i++) {
                    ItemStack stack = modifiable.getStackInSlot(i);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    int slot = i;
                    visitor.accept(stack, () -> modifiable.setStackInSlot(slot, ItemStack.EMPTY));
                }
            } else {
                // Fallback: cannot clear without a modifiable handler; skip this slot group.
            }
        }
    }
}

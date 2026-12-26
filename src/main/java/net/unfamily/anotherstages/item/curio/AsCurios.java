package net.unfamily.anotherstages.item.curio;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.function.BiConsumer;

/**
 * Optional-Curios facade. Callers never import Curios types: the implementation class
 * is loaded only when {@code curios} is present, so Another Stages still starts without it.
 */
public final class AsCurios {
    private AsCurios() {}

    public static boolean loaded() {
        return ModList.get().isLoaded("curios");
    }

    /** First equipped stage bundle, or {@link ItemStack#EMPTY}. */
    public static ItemStack findEquippedBundle(LivingEntity entity) {
        if (!loaded() || entity == null) {
            return ItemStack.EMPTY;
        }
        return AsCuriosAccess.findEquippedBundle(entity);
    }

    /** Counts equipped stacks whose item-id has a curio runtime rule. Empty when Curios is absent. */
    public static java.util.Map<String, Integer> equippedRuleCounts(LivingEntity entity) {
        if (!loaded() || entity == null) {
            return java.util.Map.of();
        }
        return AsCuriosAccess.equippedRuleCounts(entity);
    }

    /**
     * Visits every non-empty Curios slot. The consumer receives the live stack and a clearer
     * that empties that slot. Silent no-op when Curios is absent.
     */
    public static void forEachSlot(LivingEntity entity, BiConsumer<ItemStack, Runnable> visitor) {
        if (!loaded() || entity == null || visitor == null) {
            return;
        }
        AsCuriosAccess.forEachSlot(entity, visitor);
    }
}

package net.unfamily.anotherstages.item.curio;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Capability registration for Another Stages items: an IItemHandler view over the bundle's
 * unbounded storage. Registered as a class-level event listener on the mod bus.
 */
public final class AsCapabilities {
    private AsCapabilities() {}

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        modEventBus.addListener(AsCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        // Bundle storage capability on the item stack (no side restriction).
        event.registerItem(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ITEM,
                AsCapabilities::bundleHandlerView,
                AsCurioItems.STAGE_BUNDLE.get());
    }

    /** Live handler view backed by the bundle's unbounded list; writes land on the stack. */
    private static IItemHandler bundleHandlerView(ItemStack bundleStack, Void context) {
        return new BundleHandlerView(bundleStack);
    }

    /**
     * Handler over the bundle content: one slot per distinct stored stack (grows with the
     * content, unbounded). Insert appends/merges; extract removes. Mutations write back to
     * the bundle stack component.
     */
    private static final class BundleHandlerView extends ItemStackHandler {
        private final ItemStack bundleStack;

        BundleHandlerView(ItemStack bundleStack) {
            super(Math.max(1, StageBundleItem.getStorage(bundleStack).size()));
            this.bundleStack = bundleStack;
        }

        private StageBundleStorage storage() {
            return StageBundleItem.getStorage(bundleStack);
        }

        private void writeBack(StageBundleStorage storage) {
            StageBundleItem.setStorage(bundleStack, storage);
        }

        @Override
        public int getSlots() {
            return Math.max(1, storage().size());
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            var list = storage().asList();
            return slot >= 0 && slot < list.size() ? list.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack == null || stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (simulate) {
                return storage().insert(stack);
            }
            StageBundleStorage storage = storage();
            ItemStack remainder = storage.insert(stack);
            writeBack(storage);
            return remainder;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var list = storage().asList();
            if (slot < 0 || slot >= list.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack inSlot = list.get(slot);
            int taken = Math.min(amount, inSlot.getCount());
            ItemStack out = inSlot.copy();
            out.setCount(taken);
            if (!simulate) {
                ItemStack left = inSlot.copy();
                left.shrink(taken);
                rebuildWithout(slot, left.isEmpty() ? null : left);
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack != null && !stack.isEmpty();
        }

        /** Rebuilds the storage list, replacing the slot at {@code slotIdx} (null = remove). */
        private void rebuildWithout(int slotIdx, ItemStack replacement) {
            var list = new java.util.ArrayList<>(storage().asList());
            if (slotIdx < list.size()) {
                if (replacement == null) {
                    list.remove(slotIdx);
                } else {
                    list.set(slotIdx, replacement);
                }
                StageBundleStorage rebuilt = new StageBundleStorage();
                for (ItemStack s : list) {
                    rebuilt.insert(s);
                }
                StageBundleItem.setStorage(bundleStack, rebuilt);
            }
        }

        @Override
        protected void onContentsChanged(int slot) {
            // no-op: write-back happens at each mutation site (component-backed storage)
        }
    }
}

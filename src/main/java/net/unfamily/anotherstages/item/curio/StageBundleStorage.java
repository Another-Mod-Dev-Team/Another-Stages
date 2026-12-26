package net.unfamily.anotherstages.item.curio;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;

import java.util.ArrayList;

/**
 * Stack-backed <b>unbounded</b> storage for the Stage Bundle (26.1.2).
 * Serialized onto the stack through {@link net.unfamily.anotherstages.item.AsDataComponents#BUNDLE_CONTENT}
 * as vanilla {@link ItemContainerContents} (component-backed, saved with the stack).
 * There is no slot limit and no GUI: the list grows with the content (stacks merge first).
 * Also provides a plain {@link ResourceHandler} view for the item capability.
 */
public final class StageBundleStorage extends SnapshotJournal<StageBundleStorage>
        implements ResourceHandler<ItemResource> {

    private final ItemStack stack;
    private final NonNullList<ItemStack> stacks;

    private StageBundleStorage(ItemStack stack, NonNullList<ItemStack> stacks) {
        this.stack = stack;
        this.stacks = stacks;
    }

    /** Handler view over the given bundle stack (reads live component state). */
    public static StageBundleStorage of(ItemStack stack) {
        ItemContainerContents contents = stack.get(
                net.unfamily.anotherstages.item.AsDataComponents.BUNDLE_CONTENT.get());
        NonNullList<ItemStack> slots = NonNullList.create();
        if (contents != null) {
            // Expand to a plain list (length follows saved content, no fixed size)
            for (net.minecraft.world.item.ItemStackTemplate template : contents.nonEmptyItems()) {
                slots.add(template.apply(template.components()));
            }
        }
        return new StageBundleStorage(stack, slots);
    }

    /** Restores from saved contents (list length follows saved data — unbounded). */
    public static StageBundleStorage fromList(NonNullList<ItemStack> stacks) {
        NonNullList<ItemStack> copy = NonNullList.create();
        for (ItemStack s : stacks) {
            copy.add(s == null || s.isEmpty() ? ItemStack.EMPTY : s);
        }
        return new StageBundleStorage(ItemStack.EMPTY, copy);
    }

    /** Writes this storage back onto the bundle stack (no-op for detached copies). */
    public void saveToStack() {
        if (!stack.isEmpty()) {
            stack.set(net.unfamily.anotherstages.item.AsDataComponents.BUNDLE_CONTENT.get(),
                    ItemContainerContents.fromItems(stacks));
        }
    }

    /** Copies the stored stacks as a list (skipping empties). */
    public NonNullList<ItemStack> asList() {
        NonNullList<ItemStack> out = NonNullList.create();
        for (ItemStack s : stacks) {
            out.add(s == null || s.isEmpty() ? ItemStack.EMPTY : s);
        }
        return out;
    }

    /**
     * Replaces this storage with {@code contents} and writes the bound bundle stack.
     * Empty stacks are dropped. Used by right-click release after giving items back.
     */
    public void replaceContents(java.util.List<ItemStack> contents) {
        stacks.clear();
        if (contents != null) {
            for (ItemStack s : contents) {
                if (s != null && !s.isEmpty()) {
                    stacks.add(s);
                }
            }
        }
        saveToStack();
    }

    /** True when nothing is stored. */
    public boolean isEmpty() {
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Number of stored stacks (including empty gaps kept for stable slot indices). */
    public int contentSlots() {
        return stacks.size();
    }

    /** Live ItemStack view of a slot (index within the internal list). */
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < stacks.size() ? stacks.get(slot) : ItemStack.EMPTY;
    }

    /** Direct write (menu slot set), committed to the stack. */
    public void setStackInSlot(int slot, ItemStack stackIn) {
        if (slot < 0 || slot >= stacks.size()) {
            return;
        }
        stacks.set(slot, stackIn == null ? ItemStack.EMPTY : stackIn);
        saveToStack();
    }

    /**
     * Inserts a stack (server authoritative; simulate mirrors the handler contract).
     * Unbounded: merges into existing partial stacks, then appends new full stacks.
     *
     * @return the remainder (EMPTY == fully inserted).
     */
    public ItemStack insert(ItemStack stackIn, boolean simulate) {
        if (stackIn == null || stackIn.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack work = stackIn.copy();
        // Merge into existing partial stacks first
        for (int i = 0; i < stacks.size() && !work.isEmpty(); i++) {
            ItemStack inSlot = stacks.get(i);
            if (!inSlot.isEmpty() && ItemStack.isSameItemSameComponents(inSlot, work)
                    && inSlot.getCount() < inSlot.getMaxStackSize()) {
                int canAdd = Math.min(work.getCount(), inSlot.getMaxStackSize() - inSlot.getCount());
                if (canAdd > 0) {
                    if (!simulate) {
                        inSlot.grow(canAdd);
                    }
                    work.shrink(canAdd);
                }
            }
        }
        // Then append new stacks (unbounded list growth)
        while (!work.isEmpty()) {
            int amount = Math.min(work.getCount(), work.getMaxStackSize());
            if (!simulate) {
                ItemStack insert = work.copy();
                insert.setCount(amount);
                stacks.add(insert);
            }
            work.shrink(amount);
        }
        if (!simulate) {
            saveToStack();
        }
        return work.isEmpty() ? ItemStack.EMPTY : work;
    }

    /** Simulate-safe detached copy for capability inserts. */
    public StageBundleStorage copyForSimulate() {
        return StageBundleStorage.fromList(asList());
    }

    // ===== ResourceHandler view (item capability) =====

    @Override
    public int size() {
        return Math.max(1, stacks.size());
    }

    @Override
    public ItemResource getResource(int slot) {
        ItemStack inSlot = getStackInSlot(slot);
        return inSlot.isEmpty() ? ItemResource.EMPTY : ItemResource.of(inSlot);
    }

    @Override
    public long getAmountAsLong(int slot) {
        return getStackInSlot(slot).getCount();
    }

    @Override
    public long getCapacityAsLong(int slot, ItemResource resource) {
        return resource.isEmpty() ? 0 : 64;
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return !resource.isEmpty();
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount,
            net.neoforged.neoforge.transfer.transaction.TransactionContext ctx) {
        if (resource.isEmpty() || amount <= 0 || slot < 0 || slot >= size()) {
            return 0;
        }
        ItemStack probe = resource.toStack(1);
        ItemStack inSlot = getStackInSlot(slot);
        if (!inSlot.isEmpty() && !ItemStack.isSameItemSameComponents(inSlot, probe)) {
            return 0;
        }
        int canAdd = inSlot.isEmpty()
                ? Math.min(amount, probe.getMaxStackSize())
                : Math.min(amount, inSlot.getMaxStackSize() - inSlot.getCount());
        if (canAdd <= 0) {
            return 0;
        }
        if (inSlot.isEmpty()) {
            stacks.set(slot, resource.toStack(canAdd));
        } else {
            inSlot.grow(canAdd);
        }
        saveToStack();
        updateSnapshots(null);
        return canAdd;
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount,
            net.neoforged.neoforge.transfer.transaction.TransactionContext ctx) {
        if (resource.isEmpty() || amount <= 0 || slot < 0 || slot >= size()) {
            return 0;
        }
        ItemStack inSlot = getStackInSlot(slot);
        if (inSlot.isEmpty() || !ItemStack.isSameItemSameComponents(inSlot, resource.toStack(1))) {
            return 0;
        }
        int taken = Math.min(amount, inSlot.getCount());
        inSlot.shrink(taken);
        stacks.set(slot, inSlot.isEmpty() ? ItemStack.EMPTY : inSlot);
        saveToStack();
        updateSnapshots(null);
        return taken;
    }

    // ===== Snapshot support (transaction revert restores the slots) =====

    @Override
    protected StageBundleStorage createSnapshot() {
        return StageBundleStorage.fromList(asList());
    }

    @Override
    protected void revertToSnapshot(StageBundleStorage snapshot) {
        stacks.clear();
        stacks.addAll(new ArrayList<>(snapshot.asList()));
        saveToStack();
    }
}

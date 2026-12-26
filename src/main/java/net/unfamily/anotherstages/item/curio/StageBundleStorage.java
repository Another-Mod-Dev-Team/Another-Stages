package net.unfamily.anotherstages.item.curio;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Unbounded stack-backed storage for the Stage Bundle: a plain list of ItemStacks
 * serialized through the {@link net.unfamily.anotherstages.item.AsDataComponents#BUNDLE_CONTENT}
 * component (data components persist automatically on copy/save).
 *
 * <p>The bundle has NO GUI and NO slot limit — its purpose is to park everything that is
 * stage-locked. The right-click release scans this list and gives back items that are no
 * longer locked.</p>
 *
 * <p>NeoForge data components must implement {@link #equals} / {@link #hashCode}. Callers
 * must treat instances stored on an {@link ItemStack} as snapshots: mutate a working copy
 * and write it back with {@link StageBundleItem#setStorage}.</p>
 */
public final class StageBundleStorage {
    public static final StageBundleStorage EMPTY = new StageBundleStorage(List.of());

    /** Codec: unbounded list of ItemStacks (empty stacks are skipped on load). */
    public static final Codec<StageBundleStorage> CODEC = ItemStack.CODEC
            .listOf()
            .xmap(StageBundleStorage::fromList, StageBundleStorage::asList);

    private final List<ItemStack> stacks;

    private StageBundleStorage(List<ItemStack> stacks) {
        this.stacks = new ArrayList<>();
        for (ItemStack s : stacks) {
            if (s != null && !s.isEmpty()) {
                this.stacks.add(s.copy());
            }
        }
    }

    private static StageBundleStorage fromList(List<ItemStack> stacks) {
        return new StageBundleStorage(stacks);
    }

    /** Detached copy of the stored stacks (empty stacks dropped). */
    public List<ItemStack> asList() {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) {
                out.add(s.copy());
            }
        }
        return out;
    }

    public StageBundleStorage() {
        this.stacks = new ArrayList<>();
    }

    /** Detached copy used for simulated inserts (never written back). */
    public StageBundleStorage copyForSimulate() {
        StageBundleStorage copy = new StageBundleStorage();
        for (ItemStack s : stacks) {
            copy.stacks.add(s.copy());
        }
        return copy;
    }

    /** Replaces this storage's content with another storage's content (used by views). */
    public void replaceWith(StageBundleStorage other) {
        stacks.clear();
        for (ItemStack s : other.stacks) {
            stacks.add(s.copy());
        }
    }

    /** True when the bundle holds nothing. */
    public boolean isEmpty() {
        return stacks.isEmpty();
    }

    /** Number of distinct stored stacks (unbounded — informational only). */
    public int size() {
        return stacks.size();
    }

    /**
     * Inserts a stack (merges into identical stored stacks, else appends — no limit).
     *
     * @return the remainder (EMPTY == fully inserted). {@code stack} itself when nothing fit.
     */
    public ItemStack insert(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack work = stack.copy();
        // Merge into existing identical stacks first
        for (int i = 0; i < stacks.size() && !work.isEmpty(); i++) {
            ItemStack inSlot = stacks.get(i);
            if (!inSlot.isEmpty() && ItemStack.isSameItemSameComponents(inSlot, work)
                    && inSlot.getCount() < inSlot.getMaxStackSize()) {
                int canAdd = Math.min(work.getCount(), inSlot.getMaxStackSize() - inSlot.getCount());
                if (canAdd > 0) {
                    inSlot.grow(canAdd);
                    work.shrink(canAdd);
                }
            }
        }
        // No slot limit: append the remainder as new stacks
        while (!work.isEmpty()) {
            int amount = Math.min(work.getCount(), work.getMaxStackSize());
            ItemStack insert = work.copy();
            insert.setCount(amount);
            stacks.add(insert);
            work.shrink(amount);
        }
        return ItemStack.EMPTY;
    }

    /** Stream codec kept for parity with other data components (not used by any menu). */
    public static net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, StageBundleStorage> streamCodec() {
        return new net.minecraft.network.codec.StreamCodec<>() {
            @Override
            public @NotNull StageBundleStorage decode(net.minecraft.network.RegistryFriendlyByteBuf buf) {
                int size = buf.readVarInt();
                List<ItemStack> list = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    list.add(ItemStack.STREAM_CODEC.decode(buf));
                }
                return fromList(list);
            }

            @Override
            public void encode(net.minecraft.network.RegistryFriendlyByteBuf buf, StageBundleStorage storage) {
                List<ItemStack> list = storage.asList();
                buf.writeVarInt(list.size());
                for (ItemStack s : list) {
                    ItemStack.STREAM_CODEC.encode(buf, s);
                }
            }
        };
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof StageBundleStorage other)) {
            return false;
        }
        List<ItemStack> a = asList();
        List<ItemStack> b = other.asList();
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!ItemStack.matches(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        return ItemStack.hashStackList(asList());
    }

    @Override
    public String toString() {
        return "StageBundleStorage" + asList();
    }
}

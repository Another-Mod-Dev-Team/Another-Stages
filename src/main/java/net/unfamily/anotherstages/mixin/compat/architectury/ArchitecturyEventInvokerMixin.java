package net.unfamily.anotherstages.mixin.compat.architectury;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Snapshot Architectury loop listeners before dispatch so a concurrent
 * {@code Event.register} cannot throw {@link java.util.ConcurrentModificationException}.
 */
@Mixin(
        targets = {
            "dev.architectury.event.EventFactory$1",
            "dev.architectury.event.EventFactory$2",
            "dev.architectury.event.EventFactory$3",
            "dev.architectury.event.EventFactory$4",
            "dev.architectury.event.EventFactory$5"
        },
        remap = false)
public abstract class ArchitecturyEventInvokerMixin {
    @Redirect(
            method = "handleInvocation",
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"),
            remap = false)
    private Iterator<Object> anotherStages$snapshotIterator(List<Object> listeners) {
        synchronized (listeners) {
            return new ArrayList<>(listeners).iterator();
        }
    }
}

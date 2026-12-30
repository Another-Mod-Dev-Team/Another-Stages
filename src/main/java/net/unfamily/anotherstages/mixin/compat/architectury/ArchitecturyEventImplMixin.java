package net.unfamily.anotherstages.mixin.compat.architectury;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;

/**
 * Architectury stores listeners in a plain {@link ArrayList}. Client setup on worker
 * threads can register while the render thread is already iterating a tick event.
 */
@Mixin(targets = "dev.architectury.event.EventFactory$EventImpl", remap = false)
public abstract class ArchitecturyEventImplMixin {
    @Shadow(remap = false)
    private ArrayList<Object> listeners;

    @WrapMethod(method = "register", remap = false)
    private void anotherStages$syncRegister(Object listener, Operation<Void> original) {
        synchronized (listeners) {
            original.call(listener);
        }
    }

    @WrapMethod(method = "unregister", remap = false)
    private void anotherStages$syncUnregister(Object listener, Operation<Void> original) {
        synchronized (listeners) {
            original.call(listener);
        }
    }

    @WrapMethod(method = "clearListeners", remap = false)
    private void anotherStages$syncClear(Operation<Void> original) {
        synchronized (listeners) {
            original.call();
        }
    }

    @WrapMethod(method = "update", remap = false)
    private void anotherStages$syncUpdate(Operation<Void> original) {
        synchronized (listeners) {
            original.call();
        }
    }

    @WrapMethod(method = "isRegistered", remap = false)
    private boolean anotherStages$syncIsRegistered(Object listener, Operation<Boolean> original) {
        synchronized (listeners) {
            return original.call(listener);
        }
    }
}

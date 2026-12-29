package net.unfamily.anotherstages.mixin.compat.justdirethings;

import com.direwolf20.justdirethings.common.events.EntityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Pseudo
@Mixin(value = EntityEvents.class, remap = false)
public interface EntityEventsAccessor {
    @Accessor(value = "fluidCraftCache", remap = false)
    static Map<?, ?> anotherStages$fluidCraftCache() {
        throw new AssertionError();
    }
}

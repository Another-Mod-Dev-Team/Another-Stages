package net.unfamily.anotherstages.mixin.compat.occultism;

import com.klikli_dev.occultism.common.entity.job.SpiritJob;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** {@code entity} lives on {@link SpiritJob}, not on the job subclasses. */
@Pseudo
@Mixin(value = SpiritJob.class, remap = false)
public interface SpiritJobAccessor {
    @Accessor(value = "entity", remap = false)
    SpiritEntity anotherStages$entity();
}

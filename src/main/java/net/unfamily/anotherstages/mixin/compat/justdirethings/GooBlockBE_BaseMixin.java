package net.unfamily.anotherstages.mixin.compat.justdirethings;

import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import net.unfamily.anotherstages.config.AsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * Goo caches the last conversion. Clear it every server tick so a stage unlock
 * rematches without replacing the goo block.
 */
@Pseudo
@Mixin(value = GooBlockBE_Base.class, remap = false)
public abstract class GooBlockBE_BaseMixin {
    @Shadow
    public Map<?, ?> outputCache;
    @Shadow
    public Map<?, ?> durationCache;

    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private void anotherStages$clearCaches(CallbackInfo ci) {
        if (!AsConfig.mixinJustDireThings()) {
            return;
        }
        outputCache.clear();
        durationCache.clear();
    }
}

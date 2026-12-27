package net.unfamily.anotherstages.mixin.compat.immersiveengineering;

import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AdvBlastFurnaceLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AlloySmelterLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AssemblerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AutoWorkbenchLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.BlastFurnaceLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CokeOvenLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CrusherLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.FermenterLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.MetalPressLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.RefineryLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SqueezerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.bottling_machine.BottlingMachineLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.mixer.MixerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.sawmill.SawmillLogic;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.unfamily.anotherstages.compat.immersiveengineering.ImmersiveEngineeringStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Bind the multiblock master while ticking so recipe finders can apply stage locks. */
@Pseudo
@Mixin(
        value = {
            CrusherLogic.class,
            ArcFurnaceLogic.class,
            MetalPressLogic.class,
            SqueezerLogic.class,
            FermenterLogic.class,
            RefineryLogic.class,
            MixerLogic.class,
            SawmillLogic.class,
            BottlingMachineLogic.class,
            CokeOvenLogic.class,
            BlastFurnaceLogic.class,
            AdvBlastFurnaceLogic.class,
            AlloySmelterLogic.class,
            AutoWorkbenchLogic.class,
            AssemblerLogic.class
        },
        remap = false)
public abstract class MultiblockLogicTickMixin {
    @WrapMethod(method = "tickServer", remap = false)
    private void anotherStages$gateTick(IMultiblockContext<?> ctx, Operation<Void> original) {
        ImmersiveEngineeringStageGate.push(ctx);
        try {
            original.call(ctx);
        } finally {
            ImmersiveEngineeringStageGate.pop();
        }
    }
}

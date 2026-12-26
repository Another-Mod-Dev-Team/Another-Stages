package net.unfamily.anotherstages.item.curio;

import net.minecraft.server.level.ServerPlayer;
import net.unfamily.anotherstages.AnotherStages;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.iskalib.stage.StageRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Server-side application of Curio stage runtime actions.
 * Only <strong>player</strong> stages are touched. Mutations go through
 * {@link StageRegistry} so Another Stages {@code stageChanged} hooks run.
 * Actions whose requested state already matches the player are skipped.
 * {@code log: true} maps to the Library log flag (INFO line emitted; hooks still run).
 * Default is silent ({@code log = false}) for both equip and unequip.
 */
public final class CurioRuntimeApplier {
    private CurioRuntimeApplier() {}

    /** Applies one action list (equip on equip/reconcile, unequip on unequip). */
    public static void apply(@Nullable ServerPlayer player, List<CurioRuntimeRules.StageAction> actions) {
        if (player == null || player.level().isClientSide() || actions == null || actions.isEmpty()) {
            return;
        }
        for (CurioRuntimeRules.StageAction action : actions) {
            if (action == null || action.stage() == null || action.stage().isBlank()) {
                continue;
            }
            String stage = action.stage().trim();
            // Reconcile re-checks every second. Skip when the player is already in the
            // requested state so Library hooks, client sync, and JEI do not re-fire.
            boolean has = StageRegistry.playerHasStage(player, stage);
            if (action.add() == has) {
                continue;
            }
            boolean ok = action.add()
                    ? StageRegistry.addPlayerStage(player, stage, action.log())
                    : StageRegistry.removePlayerStage(player, stage, action.log());
            if (!ok && AsConfig.loggingEnabled()) {
                AnotherStages.LOGGER.debug("Curio runtime stage action no-op: {} {}", stage, action.add());
            }
        }
    }
}

package net.unfamily.anotherstages.claim;

import net.unfamily.anotherstages.recipe.StageCondition;

import java.util.ArrayList;
import java.util.List;

/**
 * Named stage policy shared by one or more Library claims.
 */
public final class StageClaimLockRule {
    public String id = "";
    public String stagesLogic = "AND";
    public final List<StageCondition> stages = new ArrayList<>();
    public String explosionStagesLogic = "AND";
    public final List<StageCondition> explosionStages = new ArrayList<>();
    public String message = StageClaimRule.DEFAULT_MESSAGE;
    /**
     * Advanced message (Library {@link net.unfamily.iskalib.text.MessageSpec}): color / channel
     * (chat, action_bar, title) / target selector. Wins over the plain string.
     * Since AS 1.1.0.0.0 (Library 1.16.0.0.0+); legacy string form unchanged.
     */
    public net.unfamily.iskalib.text.MessageSpec messageSpec;
    /** Map overlay visibility for claims that use this rule. Default true. */
    public boolean visible = true;
    /** True when {@link #visible} was set explicitly and should win on merge. */
    public boolean visibleSet = false;

    public void mergeFrom(StageClaimLockRule other) {
        if (other == null) {
            return;
        }
        if (other.stagesLogic != null && !other.stagesLogic.isBlank()) {
            stagesLogic = other.stagesLogic;
        }
        stages.addAll(other.stages);
        if (other.explosionStagesLogic != null && !other.explosionStagesLogic.isBlank()) {
            explosionStagesLogic = other.explosionStagesLogic;
        }
        explosionStages.addAll(other.explosionStages);
        if (other.messageSpec != null) {
            messageSpec = other.messageSpec;
        }
        if (other.message != null) {
            message = other.message;
        }
        if (other.visibleSet) {
            visible = other.visible;
            visibleSet = true;
        }
    }

    public static StageClaimLockRule copyOf(StageClaimLockRule src) {
        StageClaimLockRule out = new StageClaimLockRule();
        if (src == null) {
            return out;
        }
        out.id = src.id;
        out.stagesLogic = src.stagesLogic;
        out.stages.addAll(src.stages);
        out.explosionStagesLogic = src.explosionStagesLogic;
        out.explosionStages.addAll(src.explosionStages);
        out.message = src.message;
        out.messageSpec = src.messageSpec;
        out.visible = src.visible;
        out.visibleSet = src.visibleSet;
        return out;
    }
}

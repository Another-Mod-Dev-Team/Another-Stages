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
        if (other.message != null) {
            message = other.message;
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
        return out;
    }
}

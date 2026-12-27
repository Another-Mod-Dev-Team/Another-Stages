package net.unfamily.anotherstages.claim;

import net.unfamily.anotherstages.recipe.StageCondition;

import java.util.ArrayList;
import java.util.List;

/**
 * Bind of a Library admin claim id to a stage lock. Geometry is read live from the Library claim.
 */
public final class StageClaimRule {
    public static final String DEFAULT_MESSAGE = "message.another_stages.claim_locked";

    public String id = "";
    /** Library {@code /iska_lib_claim} id. Required for volume binds. */
    public String claimId = "";
    /** Named {@link StageClaimLockRule} id. Empty = use inline {@link #stages}. */
    public String ruleId = "";
    public String stagesLogic = "AND";
    public final List<StageCondition> stages = new ArrayList<>();
    public String explosionStagesLogic = "AND";
    public final List<StageCondition> explosionStages = new ArrayList<>();
    public String message = DEFAULT_MESSAGE;
    /**
     * Advanced message (Library {@link net.unfamily.iskalib.text.MessageSpec}): color / channel
     * (chat, action_bar, title) / target selector. Wins over the plain string.
     * Since AS 1.1.0.0.0 (Library 1.16.0.0.0+); legacy string form unchanged.
     */
    public net.unfamily.iskalib.text.MessageSpec messageSpec;
    /**
     * Map visibility override for this bind. {@code null} inherits the resolved lock rule
     * (rule default {@code true}).
     */
    public Boolean visible;
}

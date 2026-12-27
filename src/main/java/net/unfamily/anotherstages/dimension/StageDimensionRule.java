package net.unfamily.anotherstages.dimension;

import net.minecraft.network.chat.Component;
import net.unfamily.anotherstages.recipe.StageCondition;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** One restriction rule from a stage_dimension JSON file or Kube builder. */
public final class StageDimensionRule {
    public static final String DEFAULT_MESSAGE = "message.another_stages.dimension_locked";

    public String id = "";
    /**
     * When several rules lock the same dimension, higher {@code priority} wins for the
     * exclusive message and for that locking rule's {@link #fallback}. Default {@code 0}.
     * Ties keep load order.
     */
    public int priority = 0;
    public String stagesLogic = "AND";
    public final List<StageCondition> stages = new ArrayList<>();
    /** Dimension registry ids such as {@code minecraft:the_nether}. */
    public final List<String> dimensions = new ArrayList<>();
    /**
     * Optional return dimension when the origin is missing, locked, or the player re-entered in a loop.
     * Blank = keep the implicit overworld last resort.
     */
    public String fallback = "";
    /**
     * Lang key (dotted, no spaces) or literal shown when travel is blocked or the player is ejected.
     * Blank with no {@link #messageComponent} → default {@link #DEFAULT_MESSAGE}.
     */
    public String message = "";
    /** Kube {@code Text}/{@code Component}; wins over {@link #message} when set. */
    @Nullable
    public Component messageComponent;
    /**
     * Advanced message (Library {@link net.unfamily.iskalib.text.MessageSpec}): color / channel
     * (chat, action_bar, title) / target selector. Wins over string and plain Component.
     * Since AS 1.1.0.0.0 (Library 1.16.0.0.0+); legacy string form unchanged.
     */
    @Nullable
    public net.unfamily.iskalib.text.MessageSpec messageSpec;
}

package net.unfamily.anotherstages.compat.arsmagicalegacy;

import at.minecraftschurli.mods.arsmagicalegacy.api.constants.AMRegistries;
import at.minecraftschurli.mods.arsmagicalegacy.api.ritual.Ritual;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.Spell;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellPart;
import at.minecraftschurli.mods.arsmagicalegacy.api.spell.SpellShapeGroup;
import at.minecraftschurli.mods.arsmagicalegacy.init.AMRecipes;
import at.minecraftschurli.mods.arsmagicalegacy.recipe.spelltransformation.SpellTransformationInput;
import at.minecraftschurli.mods.arsmagicalegacy.recipe.spelltransformation.SpellTransformationRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.unfamily.anotherstages.config.AsConfig;
import net.unfamily.anotherstages.recipe.RecipeStageGate;
import org.jetbrains.annotations.Nullable;

/**
 * Ars Magica: Legacy gates.
 * Spell-part altar crafts use the spell-part registry id ({@code arsmagicalegacy:drought}).
 * Rituals use datapack ritual ids. Spell transformations use {@code arsmagicalegacy:spell_transformation} holders.
 */
public final class ArsMagicaLegacyStageGate {
    private ArsMagicaLegacyStageGate() {}

    public static boolean enabled() {
        return AsConfig.mixinArsMagicaLegacy();
    }

    public static boolean spellCraftBlocked(@Nullable Spell spell, @Nullable BlockEntity altar, @Nullable Level level) {
        if (!enabled() || spell == null || spell.isEmpty() || level == null || level.isClientSide()) {
            return false;
        }
        Registry<SpellPart> parts = AMRegistries.SPELL_PARTS;
        for (SpellShapeGroup group : spell.shapeGroups()) {
            if (group == null) {
                continue;
            }
            for (SpellPart part : group.parts()) {
                Identifier id = parts.getKey(part);
                if (id != null && RecipeStageGate.isBlockedForMachine(id, altar, level)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean ritualBlocked(@Nullable Ritual<?> ritual, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || ritual == null || level == null || level.isClientSide()) {
            return false;
        }
        Identifier id = AMRegistries.rituals(level.registryAccess()).getKey(ritual);
        if (id == null) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(id, player, level);
        }
        return RecipeStageGate.isBlockedForOwner(id, null, level);
    }

    public static boolean transformationBlocked(
            @Nullable Level level, @Nullable BlockState state, @Nullable Holder<SpellPart> part, @Nullable Player player) {
        if (!enabled() || level == null || level.isClientSide() || state == null || part == null) {
            return false;
        }
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)) {
            return false;
        }
        RecipeHolder<SpellTransformationRecipe> holder = server.recipeAccess()
                .getRecipeFor(
                        AMRecipes.SPELL_TRANSFORMATION_TYPE.get(),
                        new SpellTransformationInput(state, part),
                        server)
                .orElse(null);
        if (holder == null) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(holder.id(), player, server);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id().identifier(), null, server);
    }

    public static boolean transformationHolderBlocked(
            @Nullable RecipeHolder<?> holder, @Nullable Player player, @Nullable Level level) {
        if (!enabled() || holder == null || level == null || level.isClientSide()) {
            return false;
        }
        if (player != null) {
            return RecipeStageGate.isBlockedForPlayer(holder.id(), player, level);
        }
        return RecipeStageGate.isBlockedForOwner(holder.id().identifier(), null, level);
    }
}

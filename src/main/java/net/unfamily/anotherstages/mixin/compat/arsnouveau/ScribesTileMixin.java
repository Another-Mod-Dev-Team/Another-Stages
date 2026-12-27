package net.unfamily.anotherstages.mixin.compat.arsnouveau;

import com.hollingsworth.arsnouveau.common.block.tile.ScribesTile;
import com.hollingsworth.arsnouveau.common.crafting.recipes.GlyphRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.unfamily.anotherstages.compat.arsnouveau.ArsNouveauStageGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Scribes Table: refuse a locked glyph recipe. The interacting player is the subject. */
@Pseudo
@Mixin(value = ScribesTile.class, remap = false)
public abstract class ScribesTileMixin {
    @Shadow(remap = false)
    public RecipeHolder<GlyphRecipe> recipe;

    @Shadow(remap = false)
    ResourceLocation recipeID;

    @Shadow(remap = false)
    public boolean crafting;

    @Inject(method = "setRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateSet(
            RecipeHolder<GlyphRecipe> recipe, Player player, CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (recipe != null && ArsNouveauStageGate.blockedHolder(recipe, be, be.getLevel(), player)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void anotherStages$gateTick(CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        ResourceLocation id = this.recipe != null ? this.recipe.id() : this.recipeID;
        if (this.crafting && ArsNouveauStageGate.blockedId(id, be, be.getLevel(), null)) {
            ci.cancel();
        }
    }
}

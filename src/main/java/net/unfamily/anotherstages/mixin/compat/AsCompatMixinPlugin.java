package net.unfamily.anotherstages.mixin.compat;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Applies Fast* mixins only when the corresponding mod is present. */
public final class AsCompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String lower = mixinClassName == null ? "" : mixinClassName.toLowerCase();
        if (lower.contains("fastbench")) {
            return isLoaded("fastbench");
        }
        if (lower.contains("polymorph")) {
            // Polymorph+ (polymorph_plus) or classic Illusive (polymorph) — never both at runtime.
            return isLoaded("polymorph_plus") || isLoaded("polymorph");
        }
        if (lower.contains(".jei.") || lower.contains("simpleitemstackbatchrenderer")) {
            return isLoaded("jei");
        }
        if (lower.contains(".architectury.") || lower.contains("architecturyevent")) {
            return isLoaded("architectury");
        }
        if (lower.contains("fastfurnace") && lower.contains("compat")) {
            // Gate FastFurnace's merged getRecipe(ServerLevel) on AbstractFurnaceBlockEntity
            return isLoaded("fastfurnace");
        }
        // Vanilla CachedCheck redirect fights FastFurnace's redirect on the same call — skip when FF present
        if (lower.contains("abstractfurnaceblockentitymixin")) {
            return !isLoaded("fastfurnace");
        }
        if (lower.contains("ironfurnaces") || lower.contains("iron_furnaces")) {
            return isLoaded("ironfurnaces");
        }
        if (lower.contains(".ae2.") || lower.contains("compat.ae2")) {
            return isLoaded("ae2");
        }
        if (lower.contains(".refinedstorage") || lower.contains("compat.rs2") || lower.contains("compat.refinedstorage")) {
            return isLoaded("refinedstorage");
        }
        if (lower.contains("toms_storage") || lower.contains("tomsstorage") || lower.contains("compat.toms")) {
            return isLoaded("toms_storage");
        }
        if (lower.contains("sophisticated")) {
            return isLoaded("sophisticatedbackpacks") || isLoaded("sophisticatedstorage");
        }
        if (lower.contains("createaddition") || lower.contains("compat.createaddition")) {
            return isLoaded("createaddition");
        }
        if (lower.contains("createdragonsplus") || lower.contains("compat.createdragonsplus")) {
            return isLoaded("create_dragons_plus") && isLoaded("create");
        }
        if (lower.contains("sliceanddice") || lower.contains("compat.sliceanddice")) {
            return isLoaded("sliceanddice");
        }
        if (lower.contains("createenchantmentindustry")
                || lower.contains("compat.createenchantmentindustry")) {
            return isLoaded("create_enchantment_industry");
        }
        if (lower.contains("createnewage") || lower.contains("compat.createnewage")) {
            return isLoaded("create_new_age");
        }
        if (lower.contains("createcentralkitchen")) {
            return isLoaded("create_central_kitchen");
        }
        if (lower.contains(".create.") || lower.contains("compat.create")) {
            return isLoaded("create");
        }
        if (lower.contains("enderio")) {
            return isLoaded("enderio");
        }
        if (lower.contains("energizedpower") || lower.contains("energized_power")) {
            return isLoaded("energizedpower");
        }
        if (lower.contains("craftingstation")) {
            return isLoaded("craftingstation");
        }
        if (lower.contains("mekanism")) {
            return isLoaded("mekanism");
        }
        if (lower.contains("integratedcrafting")) {
            return isLoaded("integratedcrafting");
        }
        if (lower.contains("integratedterminals")) {
            return isLoaded("integratedterminals");
        }
        if (lower.contains("integrateddynamics")) {
            return isLoaded("integrateddynamics");
        }
        if (lower.contains("forestry")) {
            return isLoaded("forestry");
        }
        if (lower.contains("mynethersdelight") || lower.contains("mynethers_delight")) {
            // My Nether's Delight stove inherits the FD AbstractStoveBlockEntity mixin;
            // only the Blazier mixin is MND-specific.
            return isLoaded("mynethersdelight") && isLoaded("farmersdelight");
        }
        if (lower.contains("expandeddelight")) {
            // Expanded Delight Juicer mixin; stove-like blocks inherit the FD mixin.
            return isLoaded("expandeddelight") && isLoaded("farmersdelight");
        }
        if (lower.contains("farmersdelight")) {
            return isLoaded("farmersdelight");
        }
        if (lower.contains("arsadditions") || lower.contains("ars_additions")) {
            return isLoaded("ars_additions") && isLoaded("ars_nouveau");
        }
        if (lower.contains("brewinandchewin") || lower.contains("brewin_and_chewin")) {
            return isLoaded("brewinandchewin");
        }
        if (lower.contains("createdieselgenerators") || lower.contains("create_diesel_generators")) {
            return isLoaded("createdieselgenerators") && isLoaded("create");
        }
        if (lower.contains("fluxnetworks")) {
            return isLoaded("fluxnetworks");
        }
        if (lower.contains("mechanicalextruder")) {
            return isLoaded("create_mechanical_extruder") && isLoaded("create");
        }
        if (lower.contains("tfmg")) {
            return isLoaded("tfmg") && isLoaded("create");
        }
        if (lower.contains("createbigcannons")) {
            return isLoaded("createbigcannons") && isLoaded("create");
        }
        if (lower.contains("draconicevolution")) {
            return isLoaded("draconicevolution");
        }
        if (lower.contains("adastra") || lower.contains("ad_astra")) {
            return isLoaded("ad_astra");
        }
        if (lower.contains(".nautec.") || lower.contains("compat.nautec")) {
            return isLoaded("nautec");
        }
        if (lower.contains(".stellaris.") || lower.contains("compat.stellaris")) {
            return isLoaded("stellaris");
        }
        if (lower.contains("pneumaticcraft")) {
            return isLoaded("pneumaticcraft");
        }
        if (lower.contains("apothicenchanting") || lower.contains("apothic_enchanting")) {
            return isLoaded("apothic_enchanting");
        }
        if (lower.contains(".apotheosis.") || lower.contains("compat.apotheosis")) {
            return isLoaded("apotheosis");
        }
        if (lower.contains("forbiddenarcanus") || lower.contains("forbidden_arcanus")) {
            return isLoaded("forbidden_arcanus");
        }
        if (lower.contains(".botania.") || lower.contains("compat.botania")) {
            return isLoaded("botania");
        }
        if (lower.contains("actuallyadditions") || lower.contains("actually_additions")) {
            return isLoaded("actuallyadditions");
        }
        if (lower.contains("justdynathings") || lower.contains("just_dyna")) {
            return isLoaded("justdynathings");
        }
        if (lower.contains("justdirethings") || lower.contains("just_dire")) {
            return isLoaded("justdirethings");
        }
        if (lower.contains("arstechnica") || lower.contains("ars_technica")) {
            return isLoaded("ars_technica");
        }
        if (lower.contains(".powah.") || lower.contains("compat.powah")) {
            return isLoaded("powah");
        }
        if (lower.contains("mysticalagriculture")) {
            return isLoaded("mysticalagriculture");
        }
        if (lower.contains("oritech")) {
            return isLoaded("oritech");
        }
        if (lower.contains("thaumaturge")) {
            return isLoaded("thaumaturge");
        }
        if (lower.contains("neovitae")) {
            return isLoaded("neovitae");
        }
        if (lower.contains("arselemental") || lower.contains("ars_elemental")) {
            return isLoaded("ars_elemental");
        }
        if (lower.contains("arsnouveau") || lower.contains("ars_nouveau")) {
            return isLoaded("ars_nouveau");
        }
        if (lower.contains("ironsspells") || lower.contains("irons_spellbooks")) {
            return isLoaded("irons_spellbooks");
        }
        if (lower.contains("occultism")) {
            return isLoaded("occultism");
        }
        if (lower.contains(".letsdo.") || lower.contains("compat.letsdo")) {
            return isLoaded("vinery")
                    || isLoaded("bakery")
                    || isLoaded("brewery")
                    || isLoaded("candlelight")
                    || isLoaded("meadow")
                    || isLoaded("farm_and_charm");
        }
        if (lower.contains("astralsorcery")) {
            return isLoaded("astralsorcery");
        }
        if (lower.contains("cookingforblockheads")) {
            return isLoaded("cookingforblockheads");
        }
        if (lower.contains("exdeorum")) {
            return isLoaded("exdeorum");
        }
        if (lower.contains("immersiveengineering")) {
            return isLoaded("immersiveengineering");
        }
        if (lower.contains("industrialforegoing") || lower.contains("titaniumrecipeutil")) {
            return isLoaded("industrialforegoing");
        }
        if (lower.contains("extendedae") || lower.contains("expatternprovider")) {
            return isLoaded("extendedae") || isLoaded("expatternprovider");
        }
        if (lower.contains("advancedae")) {
            return isLoaded("advanced_ae") || isLoaded("advancedae");
        }
        // Magnet gating compat: one mixin per magnet mod.
        if (lower.contains("magnetitemmixin")) {
            return isLoaded("simplemagnets");
        }
        if (lower.contains("magnetupgradewrappermixin")) {
            return isLoaded("sophisticatedcore");
        }
        if (lower.contains("electromagnetitemmixin")) {
            return isLoaded("enderio");
        }
        if (lower.contains("demagnetmixin")) {
            return isLoaded("draconicevolution");
        }
        if (lower.contains("magnetismmobeffectmixin")) {
            return isLoaded("artifacts");
        }
        if (lower.contains("aaemagnethelpersmixin")) {
            return isLoaded("advanced_ae") || isLoaded("advancedae");
        }
        if (lower.contains("entitymagnetspellmixin")) {
            return isLoaded("ars_elemental");
        }
        return true;
    }

    private static boolean isLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}

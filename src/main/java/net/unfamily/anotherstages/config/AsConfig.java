package net.unfamily.anotherstages.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config (Library-style: comment + push/define, no Spec translation keys).
 * Logging under {@code logging}; mixin gates under {@code mixins}.
 */
public final class AsConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("Verbose Another Stages logging.").push("logging");
    }

    public static final ModConfigSpec.BooleanValue LOGGING_ENABLED = BUILDER
            .comment("Enable verbose Another Stages log lines (loaders, reloads, item checks).")
            .define("enabled", false);

    static {
        BUILDER.pop();
        BUILDER.comment(
                        "Toggle recipe/block gating mixins. Off = vanilla/compat hooks skipped (early-return).",
                        "Defaults are on. FastFurnace already skips the vanilla furnace mixin when loaded.")
                .push("mixins");
    }

    public static final ModConfigSpec.BooleanValue MIXIN_CRAFTING = BUILDER
            .comment("Gate vanilla CraftingMenu recipe selection.")
            .gameRestart()
            .define("crafting", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FURNACE = BUILDER
            .comment("Gate vanilla AbstractFurnaceBlockEntity (skipped when FastFurnace is loaded).")
            .gameRestart()
            .define("furnace", true);

    public static final ModConfigSpec.BooleanValue MIXIN_STONECUTTER = BUILDER
            .comment("Gate StonecutterMenu results.")
            .gameRestart()
            .define("stonecutter", true);

    public static final ModConfigSpec.BooleanValue MIXIN_SMITHING = BUILDER
            .comment("Gate SmithingMenu results.")
            .gameRestart()
            .define("smithing", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CRAFTER = BUILDER
            .comment("Gate CrafterBlock recipe selection.")
            .gameRestart()
            .define("crafter", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CAMPFIRE = BUILDER
            .comment("Gate CampfireBlockEntity cooking.")
            .gameRestart()
            .define("campfire", true);

    public static final ModConfigSpec.BooleanValue MIXIN_RECIPE_BOOK_PLACE = BUILDER
            .comment("Gate ServerPlaceRecipe (recipe book click-to-place).")
            .gameRestart()
            .define("recipe_book_place", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FASTBENCH = BUILDER
            .comment("Gate FastWorkbench FastBenchUtil hooks.")
            .gameRestart()
            .define("fastbench", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FASTFURNACE = BUILDER
            .comment("Gate FastFurnace getRecipe cache.")
            .gameRestart()
            .define("fastfurnace", true);

    public static final ModConfigSpec.BooleanValue MIXIN_POLYMORPH = BUILDER
            .comment("Filter stage-locked recipes from Polymorph / Polymorph+ conflict candidates / selectRecipe.")
            .gameRestart()
            .define("polymorph", true);

    public static final ModConfigSpec.BooleanValue MIXIN_BLOCK_APPEARANCE = BUILDER
            .comment("Client mimic appearance for stage_block.")
            .gameRestart()
            .define("block_appearance", true);

    public static final ModConfigSpec.BooleanValue MIXIN_BLOCK_STOP_TICK = BUILDER
            .comment(
                    "DANGEROUS: honor stage_block stop_tick (skip BE / scheduled / random ticks).",
                    "Disable if a compat crash occurs. Default true; stop_tick itself defaults false per rule.")
            .gameRestart()
            .define("block_stop_tick", true);

    public static final ModConfigSpec.BooleanValue MIXIN_GUI_SLOTS = BUILDER
            .comment("Gate AbstractContainerMenu.clicked for stage_gui blocked slots/items.")
            .gameRestart()
            .define("gui_slots", true);

    public static final ModConfigSpec.BooleanValue MIXIN_IRONFURNACES = BUILDER
            .comment("Gate Iron Furnaces cook start (getRecipeNonCached); insert remains allowed.")
            .gameRestart()
            .define("ironfurnaces", true);

    public static final ModConfigSpec.BooleanValue MIXIN_AE2 = BUILDER
            .comment(
                    "Gate Applied Energistics 2 path coverage: pattern encode, autocraft submit,",
                    "Molecular Assembler push, Crafting Terminal, Inscriber/Charger process, in-world transform.",
                    "ExtendedAE/AdvancedAE share AE2 encode/submit when on the same grid.")
            .gameRestart()
            .define("ae2", true);

    public static final ModConfigSpec.BooleanValue MIXIN_REFINEDSTORAGE = BUILDER
            .comment("Gate Refined Storage 2 autocraft / crafting grid path coverage.")
            .gameRestart()
            .define("refinedstorage", true);

    public static final ModConfigSpec.BooleanValue MIXIN_TOMS_STORAGE = BUILDER
            .comment("Gate Tom's Simple Storage crafting terminal path coverage.")
            .gameRestart()
            .define("toms_storage", true);

    public static final ModConfigSpec.BooleanValue MIXIN_SOPHISTICATED = BUILDER
            .comment("Gate Sophisticated Backpacks/Storage crafting (and related) path coverage.")
            .gameRestart()
            .define("sophisticated", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE = BUILDER
            .comment("Gate Create Mechanical Crafter / processing path coverage (when Create is present).")
            .gameRestart()
            .define("create", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATEADDITION = BUILDER
            .comment("Gate Create Crafts & Additions Rolling Mill / Tesla Coil / Liquid Blaze Burner recipes.")
            .gameRestart()
            .define("createaddition", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_DRAGONS_PLUS = BUILDER
            .comment("Gate Create Dragons Plus fan ending / freezing recipes.")
            .gameRestart()
            .define("create_dragons_plus", true);

    public static final ModConfigSpec.BooleanValue MIXIN_SLICEANDDICE = BUILDER
            .comment("Gate Create Slice & Dice Slicer (basin path also uses Create basin gate).")
            .gameRestart()
            .define("sliceanddice", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_ENCHANTMENT_INDUSTRY = BUILDER
            .comment("Gate Create Enchantment Industry Printer / Grindstone Drain recipes.")
            .gameRestart()
            .define("create_enchantment_industry", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_NEW_AGE = BUILDER
            .comment("Gate Create New Age Energiser recipes.")
            .gameRestart()
            .define("create_new_age", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ENDERIO = BUILDER
            .comment("Gate Ender IO Crafter path coverage.")
            .gameRestart()
            .define("enderio", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ENERGIZEDPOWER = BUILDER
            .comment("Gate Energized Power auto crafter / stonecutter / smithing path coverage.")
            .gameRestart()
            .define("energizedpower", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CRAFTINGSTATION = BUILDER
            .comment("Gate Crafting Station menu path coverage.")
            .gameRestart()
            .define("craftingstation", true);

    public static final ModConfigSpec.BooleanValue MIXIN_MEKANISM = BUILDER
            .comment("Gate Mekanism Formulaic Assemblicator / QIO crafting path coverage.")
            .gameRestart()
            .define("mekanism", true);

    public static final ModConfigSpec.BooleanValue MIXIN_INTEGRATEDDYNAMICS = BUILDER
            .comment("Gate Integrated Dynamics / Crafting / Terminals path coverage.")
            .gameRestart()
            .define("integrateddynamics", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FARMERSDELIGHT = BUILDER
            .comment("Gate Farmer's Delight Cooking Pot / Skillet / Cutting Board recipes.")
            .gameRestart()
            .define("farmersdelight", true);

    public static final ModConfigSpec.BooleanValue MIXIN_POWAH = BUILDER
            .comment("Gate Powah Energizing Orb recipes.")
            .gameRestart()
            .define("powah", true);

    public static final ModConfigSpec.BooleanValue MIXIN_MYSTICALAGRICULTURE = BUILDER
            .comment("Gate Mystical Agriculture machine and Enchanter recipes.")
            .gameRestart()
            .define("mysticalagriculture", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ORITECH = BUILDER
            .comment("Gate Oritech process machine, generator, laser, drill, particle, and reactor recipes.")
            .gameRestart()
            .define("oritech", true);

    public static final ModConfigSpec.BooleanValue MIXIN_THAUMATURGE = BUILDER
            .comment("Gate Thaumaturge Arcane Workbench / Crucible / Infusion / Thaumatorium / Infernal Furnace / Pattern Crafter / dust recipes.")
            .gameRestart()
            .define("thaumaturge", true);

    public static final ModConfigSpec.BooleanValue MIXIN_NEOVITAE = BUILDER
            .comment("Gate Neo Vitae Ara Vitae / Vitae Link / Tabula / Hellfire Forge / Athanor / Alchemy Array / Sanguine Crafter / meteor recipes.")
            .gameRestart()
            .define("neovitae", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ARS_NOUVEAU = BUILDER
            .comment("Gate Ars Nouveau Apparatus / Imbuement / Scribes / Ritual Brazier / Crush / Wixie / Crafting Lectern recipes.")
            .gameRestart()
            .define("ars_nouveau", true);

    public static final ModConfigSpec.BooleanValue MIXIN_IRONS_SPELLBOOKS = BUILDER
            .comment("Gate Iron's Spells 'n Spellbooks casts, Inscription Table, Alchemist Cauldron, Arcane Anvil, and Scroll Forge.")
            .gameRestart()
            .define("irons_spellbooks", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ASTRALSORCERY = BUILDER
            .comment("Gate Astral Sorcery Altar / Infuser / Lightwell / Crystallizer / Attunement recipes.")
            .gameRestart()
            .define("astralsorcery", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FORESTRY = BUILDER
            .comment("Gate Forestry CE Worktable and machine recipe path coverage.")
            .gameRestart()
            .define("forestry", true);

    public static final ModConfigSpec.BooleanValue MIXIN_COOKINGFORBLOCKHEADS = BUILDER
            .comment("Gate Cooking for Blockheads Cooking Table / Oven / Toaster recipes.")
            .gameRestart()
            .define("cookingforblockheads", true);

    public static final ModConfigSpec.BooleanValue MIXIN_EXDEORUM = BUILDER
            .comment("Gate Ex Deorum Sieve / Hammer / Crucible / Barrel recipes.")
            .gameRestart()
            .define("exdeorum", true);

    public static final ModConfigSpec.BooleanValue MIXIN_IMMERSIVEENGINEERING = BUILDER
            .comment("Gate Immersive Engineering crusher / arc furnace / press / squeezer / fermenter / refinery / mixer / sawmill / coke oven / blast furnace / alloy smelter / bottling / cloche / workbench / assembler recipes.")
            .gameRestart()
            .define("immersiveengineering", true);

    public static final ModConfigSpec.BooleanValue MIXIN_INDUSTRIALFOREGOING = BUILDER
            .comment("Gate Industrial Foregoing Dissolution Chamber / Fluid Extractor / Laser Drill / StoneWork Factory / Resourceful Furnace recipes.")
            .gameRestart()
            .define("industrialforegoing", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATECENTRALKITCHEN = BUILDER
            .comment("Gate Create: Central Kitchen cutting-board conversions on Deployer / Saw.")
            .gameRestart()
            .define("create_central_kitchen", true);

    public static final ModConfigSpec.BooleanValue MIXIN_OCCULTISM = BUILDER
            .comment("Gate Occultism rituals, Spirit Fire, Crusher / Crystallizer / Smelter spirits, and Miner.")
            .gameRestart()
            .define("occultism", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ARS_ELEMENTAL = BUILDER
            .comment("Gate Ars Elemental Head Cut drops. Apparatus / Imbuement / rituals inherit Ars Nouveau mixins.")
            .gameRestart()
            .define("ars_elemental", true);

    public static final ModConfigSpec.BooleanValue MIXIN_LETSDO = BUILDER
            .comment("Gate Let's Do Vinery / Bakery / Brewery / Candlelight / Meadow / Farm & Charm machines.")
            .gameRestart()
            .define("letsdo", true);

    public static final ModConfigSpec.BooleanValue MIXIN_DELIGHT_ADDONS = BUILDER
            .comment("Gate Delight addon machines: My Nether's Delight Blazier, Expanded Delight Juicer (stoves inherit the Farmer's Delight gate).")
            .gameRestart()
            .define("delight_addons", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ARS_ADDITIONS = BUILDER
            .comment("Gate Ars Additions Enchanting Wixie Cauldron (other recipes inherit Ars Nouveau mixins).")
            .gameRestart()
            .define("ars_additions", true);

    public static final ModConfigSpec.BooleanValue MIXIN_BREWIN_CHEWIN = BUILDER
            .comment("Gate Brewin' And Chewin' Keg fermentation.")
            .gameRestart()
            .define("brewin_and_chewin", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_FAN_TYPES = BUILDER
            .comment("Gate addon Create fan processing types by registry id (Garnished dye blowing / freezing, Dreams n' Desires seething / sanding / freezing / dragon breathing, ...). Vanilla Create fan types keep their own gates.")
            .gameRestart()
            .define("create_fan_types", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_DIESEL_GENERATORS = BUILDER
            .comment("Gate Create: Diesel Generators Distillation Tank, Bulk Fermenter, Basin Spout Casting, wire cutters and hammer.")
            .gameRestart()
            .define("create_diesel_generators", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FLUX_NETWORKS = BUILDER
            .comment("Gate the Flux Networks in-world flux dust recipe (obsidian bonk). Crafting recipes inherit the vanilla lock.")
            .gameRestart()
            .define("flux_networks", true);

    public static final ModConfigSpec.BooleanValue MIXIN_MECHANICAL_EXTRUDER = BUILDER
            .comment("Gate Create: Mechanical Extruder extruding recipes.")
            .gameRestart()
            .define("mechanical_extruder", true);

    public static final ModConfigSpec.BooleanValue MIXIN_TFMG = BUILDER
            .comment("Gate Create: The Factory Must Grow machine recipes (coke oven, blast furnace/stove, casting basin, distillation tower, winding machine, vat, polarizer).")
            .gameRestart()
            .define("tfmg", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CREATE_BIG_CANNONS = BUILDER
            .comment("Gate Create Big Cannons block recipes (cannon drill boring, built-up heating, cannon casting). Melting and munition crafting inherit the Create/vanilla locks.")
            .gameRestart()
            .define("create_big_cannons", true);

    public static final ModConfigSpec.BooleanValue MIXIN_DRACONIC_EVOLUTION = BUILDER
            .comment("Gate Draconic Evolution Fusion Crafting recipes (core never starts a locked fusion craft).")
            .gameRestart()
            .define("draconic_evolution", true);

    public static final ModConfigSpec.BooleanValue MIXIN_AD_ASTRA = BUILDER
            .comment("Gate Ad Astra machine recipes (compressor, oxygen loader, fuel refinery, cryo freezer, NASA workbench, etrionic blast furnace).")
            .gameRestart()
            .define("ad_astra", true);

    public static final ModConfigSpec.BooleanValue MIXIN_NAUTEC = BUILDER
            .comment("Gate NauTec 2 and original NauTec machine recipes (mixer, incubator, mutator, catalyst, augmentation, etching, transformation, plus Nautec 2 pressure forge / laser matrix / resonance / enchanter / purification / colony feeding / combustion additive).")
            .gameRestart()
            .define("nautec", true);

    public static final ModConfigSpec.BooleanValue MIXIN_STELLARIS = BUILDER
            .comment("Gate Stellaris machine recipes (fuel refinery, water separator, rocket station).")
            .gameRestart()
            .define("stellaris", true);

    public static final ModConfigSpec.BooleanValue MIXIN_PNEUMATICCRAFT = BUILDER
            .comment("Gate PneumaticCraft: Repressurized machine recipes (pressure chamber, assembly, thermo plant, refinery, fluid mixer, heat frame, explosion crafting).")
            .gameRestart()
            .define("pneumaticcraft", true);

    public static final ModConfigSpec.BooleanValue MIXIN_APOTHEOSIS = BUILDER
            .comment("Gate Apotheosis salvaging, reforging, gem cutting, and Apothic Enchanting infusion.")
            .gameRestart()
            .define("apotheosis", true);

    public static final ModConfigSpec.BooleanValue MIXIN_FORBIDDEN_ARCANUS = BUILDER
            .comment("Gate Forbidden & Arcanus Clibano combustion and Hephaestus rituals.")
            .gameRestart()
            .define("forbidden_arcanus", true);

    public static final ModConfigSpec.BooleanValue MIXIN_BOTANIA = BUILDER
            .comment("Gate Botania Revived process recipes (petal, runic, brewery, mana pool, terra plate, pure daisy, orechid, alfheim, crafty crate, dendric suffuser).")
            .gameRestart()
            .define("botania", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ACTUALLY_ADDITIONS = BUILDER
            .comment("Gate Actually Additions crusher, empowerer, fermenting barrel, canola press, coffee machine, and atomic reconstructor lenses.")
            .gameRestart()
            .define("actuallyadditions", true);

    public static final ModConfigSpec.BooleanValue MIXIN_JUSTDIRETHINGS = BUILDER
            .comment("Gate Just Dire Things goo spread and fluid drop conversions.")
            .gameRestart()
            .define("justdirethings", true);

    public static final ModConfigSpec.BooleanValue MIXIN_JUSTDYNATHINGS = BUILDER
            .comment("Gate Just Dyna Things paradox mixer and reforger.")
            .gameRestart()
            .define("justdynathings", true);

    public static final ModConfigSpec.BooleanValue MIXIN_ARS_TECHNICA = BUILDER
            .comment("Gate Ars Technica spell glyphs that execute Create processing recipes in-world.")
            .gameRestart()
            .define("ars_technica", true);

    public static final ModConfigSpec.BooleanValue MIXIN_CLAIM_INTERACT = BUILDER
            .comment("Gate break / place / use / explosions inside stage-locked Library claims.")
            .gameRestart()
            .define("claim_interact", true);

    public static final ModConfigSpec.BooleanValue MIXIN_DIMENSION_TRAVEL = BUILDER
            .comment("Gate stage-locked dimension travel, portal cancel, and eject.")
            .gameRestart()
            .define("dimension_travel", true);

    static {
        BUILDER.pop();
        BUILDER.comment("Stage Curios items (require the Curios mod).").push("items");
    }

    /** When false the stage bundle is completely inert: no redirect, no release. */
    public static final ModConfigSpec.BooleanValue ITEM_BUNDLE = BUILDER
            .comment("Stage Bundle enabled (curio storage that parks locked items, right-click releases unlocked ones).")
            .gameRestart()
            .define("bundle", true);

    /** Master switch of the Curio stage runtime (curio_runtime rules on any item id). */
    public static final ModConfigSpec.BooleanValue ITEM_RING = BUILDER
            .comment("Curio stage runtime enabled (equip/unequip stage rules for item ids in Curios slots).")
            .gameRestart()
            .define("ring", true);

    static {
        BUILDER.pop();
        BUILDER.comment(
                        "Optional player feedback. Recipe locks are silent by default (GUI/JEI already show the lock).",
                        "Enable action-bar tips mainly for machines without a useful GUI cue.")
                .push("feedback");
    }

    public static final ModConfigSpec.BooleanValue RECIPE_BLOCKED_ACTIONBAR = BUILDER
            .comment(
                    "When true, show an action-bar message if a stage-blocked recipe runs while the owner has no menu open.",
                    "Skipped when a container GUI is open. Default false.")
            .define("recipe_blocked_actionbar", false);

    static {
        BUILDER.pop();
        BUILDER.comment(
                        "Stage Generator GUI (/another_stages edit). Internal preference flags;",
                        "kubejs_prompt_seed is a one-shot like Another Dynamics cableFacadesConfigSeed.")
                .push("stage_generator");
    }

    public static final ModConfigSpec.BooleanValue PREFER_KUBEJS = BUILDER
            .comment(
                    "When true, Stage Generator writes fixed KubeJS server_scripts files;",
                    "when false, writes JSON under the first iska_lib bootstrap.datapack_paths entry.",
                    "Set by the first-open KubeJS preference dialog (or manually).")
            .define("prefer_kubejs", false);

    public static final ModConfigSpec.BooleanValue KUBEJS_PROMPT_SEED = BUILDER
            .comment(
                    "One-shot: when KubeJS is present and the generator opens, ask whether to manage",
                    "stages with KubeJS, then set prefer_kubejs and clear this flag.",
                    "Left true while KubeJS is absent so the prompt runs after KubeJS is added later.")
            .define("kubejs_prompt_seed", true);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private AsConfig() {}

    /** Persist common config after programmatic {@link ModConfigSpec.ConfigValue#set} updates. */
    public static void saveCommon() {
        SPEC.save();
    }

    public static boolean preferKubejs() {
        return loaded(PREFER_KUBEJS, false);
    }

    public static boolean kubejsPromptSeed() {
        return loaded(KUBEJS_PROMPT_SEED, true);
    }

    public static void setPreferKubejs(boolean prefer) {
        PREFER_KUBEJS.set(prefer);
    }

    public static void clearKubejsPromptSeed() {
        KUBEJS_PROMPT_SEED.set(false);
    }

    public static boolean loggingEnabled() {
        return loaded(LOGGING_ENABLED, false);
    }

    public static boolean recipeBlockedActionbar() {
        return loaded(RECIPE_BLOCKED_ACTIONBAR, false);
    }

    public static boolean mixinCrafting() {
        return loaded(MIXIN_CRAFTING, true);
    }

    public static boolean mixinFurnace() {
        return loaded(MIXIN_FURNACE, true);
    }

    public static boolean mixinStonecutter() {
        return loaded(MIXIN_STONECUTTER, true);
    }

    public static boolean mixinSmithing() {
        return loaded(MIXIN_SMITHING, true);
    }

    public static boolean mixinCrafter() {
        return loaded(MIXIN_CRAFTER, true);
    }

    public static boolean mixinCampfire() {
        return loaded(MIXIN_CAMPFIRE, true);
    }

    public static boolean mixinRecipeBookPlace() {
        return loaded(MIXIN_RECIPE_BOOK_PLACE, true);
    }

    public static boolean mixinFastbench() {
        return loaded(MIXIN_FASTBENCH, true);
    }

    public static boolean mixinFastfurnace() {
        return loaded(MIXIN_FASTFURNACE, true);
    }

    public static boolean mixinPolymorph() {
        return loaded(MIXIN_POLYMORPH, true);
    }

    public static boolean mixinBlockAppearance() {
        return loaded(MIXIN_BLOCK_APPEARANCE, true);
    }

    public static boolean mixinBlockStopTick() {
        return loaded(MIXIN_BLOCK_STOP_TICK, true);
    }

    public static boolean mixinGuiSlots() {
        return loaded(MIXIN_GUI_SLOTS, true);
    }

    public static boolean mixinIronFurnaces() {
        return loaded(MIXIN_IRONFURNACES, true);
    }

    public static boolean mixinAe2() {
        return loaded(MIXIN_AE2, true);
    }

    public static boolean mixinRefinedStorage() {
        return loaded(MIXIN_REFINEDSTORAGE, true);
    }

    public static boolean mixinTomsStorage() {
        return loaded(MIXIN_TOMS_STORAGE, true);
    }

    public static boolean mixinSophisticated() {
        return loaded(MIXIN_SOPHISTICATED, true);
    }

    public static boolean mixinCreate() {
        return loaded(MIXIN_CREATE, true);
    }

    public static boolean mixinCreateAddition() {
        return loaded(MIXIN_CREATEADDITION, true);
    }

    public static boolean mixinCreateDragonsPlus() {
        return loaded(MIXIN_CREATE_DRAGONS_PLUS, true);
    }

    public static boolean mixinSliceAndDice() {
        return loaded(MIXIN_SLICEANDDICE, true);
    }

    public static boolean mixinCreateEnchantmentIndustry() {
        return loaded(MIXIN_CREATE_ENCHANTMENT_INDUSTRY, true);
    }

    public static boolean mixinCreateNewAge() {
        return loaded(MIXIN_CREATE_NEW_AGE, true);
    }

    public static boolean mixinEnderio() {
        return loaded(MIXIN_ENDERIO, true);
    }

    public static boolean mixinEnergizedPower() {
        return loaded(MIXIN_ENERGIZEDPOWER, true);
    }

    public static boolean mixinCraftingStation() {
        return loaded(MIXIN_CRAFTINGSTATION, true);
    }

    public static boolean mixinMekanism() {
        return loaded(MIXIN_MEKANISM, true);
    }

    public static boolean mixinIntegratedDynamics() {
        return loaded(MIXIN_INTEGRATEDDYNAMICS, true);
    }

    public static boolean mixinForestry() {
        return loaded(MIXIN_FORESTRY, true);
    }

    public static boolean mixinFarmersDelight() {
        return loaded(MIXIN_FARMERSDELIGHT, true);
    }

    public static boolean mixinPowah() {
        return loaded(MIXIN_POWAH, true);
    }

    public static boolean mixinMysticalAgriculture() {
        return loaded(MIXIN_MYSTICALAGRICULTURE, true);
    }

    public static boolean mixinOritech() {
        return loaded(MIXIN_ORITECH, true);
    }

    public static boolean mixinThaumaturge() {
        return loaded(MIXIN_THAUMATURGE, true);
    }

    public static boolean mixinNeoVitae() {
        return loaded(MIXIN_NEOVITAE, true);
    }

    public static boolean mixinArsNouveau() {
        return loaded(MIXIN_ARS_NOUVEAU, true);
    }

    public static boolean mixinIronsSpellbooks() {
        return loaded(MIXIN_IRONS_SPELLBOOKS, true);
    }

    public static boolean mixinAstralSorcery() {
        return loaded(MIXIN_ASTRALSORCERY, true);
    }

    public static boolean mixinCookingForBlockheads() {
        return loaded(MIXIN_COOKINGFORBLOCKHEADS, true);
    }

    public static boolean mixinExDeorum() {
        return loaded(MIXIN_EXDEORUM, true);
    }

    public static boolean mixinImmersiveEngineering() {
        return loaded(MIXIN_IMMERSIVEENGINEERING, true);
    }

    public static boolean mixinIndustrialForegoing() {
        return loaded(MIXIN_INDUSTRIALFOREGOING, true);
    }

    public static boolean mixinCreateCentralKitchen() {
        return loaded(MIXIN_CREATECENTRALKITCHEN, true);
    }

    public static boolean mixinOccultism() {
        return loaded(MIXIN_OCCULTISM, true);
    }

    public static boolean mixinArsElemental() {
        return loaded(MIXIN_ARS_ELEMENTAL, true);
    }

    public static boolean mixinLetsDo() {
        return loaded(MIXIN_LETSDO, true);
    }

    public static boolean mixinDelightAddons() {
        return loaded(MIXIN_DELIGHT_ADDONS, true);
    }

    public static boolean mixinArsAdditions() {
        return loaded(MIXIN_ARS_ADDITIONS, true);
    }

    public static boolean mixinBrewinChewin() {
        return loaded(MIXIN_BREWIN_CHEWIN, true);
    }

    public static boolean mixinCreateFanTypes() {
        return loaded(MIXIN_CREATE_FAN_TYPES, true);
    }

    public static boolean mixinCreateDieselGenerators() {
        return loaded(MIXIN_CREATE_DIESEL_GENERATORS, true);
    }

    public static boolean mixinFluxNetworks() {
        return loaded(MIXIN_FLUX_NETWORKS, true);
    }

    public static boolean mixinMechanicalExtruder() {
        return loaded(MIXIN_MECHANICAL_EXTRUDER, true);
    }

    public static boolean mixinTfmg() {
        return loaded(MIXIN_TFMG, true);
    }

    public static boolean mixinCreateBigCannons() {
        return loaded(MIXIN_CREATE_BIG_CANNONS, true);
    }

    public static boolean mixinDraconicEvolution() {
        return loaded(MIXIN_DRACONIC_EVOLUTION, true);
    }

    public static boolean mixinAdAstra() {
        return loaded(MIXIN_AD_ASTRA, true);
    }

    public static boolean mixinNautec() {
        return loaded(MIXIN_NAUTEC, true);
    }

    public static boolean mixinStellaris() {
        return loaded(MIXIN_STELLARIS, true);
    }

    public static boolean mixinPneumaticCraft() {
        return loaded(MIXIN_PNEUMATICCRAFT, true);
    }

    public static boolean mixinApotheosis() {
        return loaded(MIXIN_APOTHEOSIS, true);
    }

    public static boolean mixinForbiddenArcanus() {
        return loaded(MIXIN_FORBIDDEN_ARCANUS, true);
    }

    public static boolean mixinBotania() {
        return loaded(MIXIN_BOTANIA, true);
    }

    public static boolean mixinActuallyAdditions() {
        return loaded(MIXIN_ACTUALLY_ADDITIONS, true);
    }

    public static boolean mixinJustDireThings() {
        return loaded(MIXIN_JUSTDIRETHINGS, true);
    }

    public static boolean mixinJustDynaThings() {
        return loaded(MIXIN_JUSTDYNATHINGS, true);
    }

    public static boolean mixinArsTechnica() {
        return loaded(MIXIN_ARS_TECHNICA, true);
    }

    public static boolean mixinClaimInteract() {
        return loaded(MIXIN_CLAIM_INTERACT, true);
    }

    public static boolean mixinDimensionTravel() {
        return loaded(MIXIN_DIMENSION_TRAVEL, true);
    }

    public static boolean itemBundleEnabled() {
        return loaded(ITEM_BUNDLE, true);
    }

    public static boolean itemRingEnabled() {
        return loaded(ITEM_RING, true);
    }

    private static boolean loaded(ModConfigSpec.BooleanValue value, boolean defaultIfUnloaded) {
        if (!SPEC.isLoaded()) {
            return defaultIfUnloaded;
        }
        return value.getAsBoolean();
    }
}

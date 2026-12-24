/*
 * Copyright (c) 2019-2026 Team Galacticraft
 * Copyright (c) 2026 Colin Vaughn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod.data;

import dev.galacticraft.api.data.TranslationProvider;
import dev.galacticraft.api.rocket.part.RocketPart;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry.DecorationSet;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.GCRocketParts;
import dev.galacticraft.mod.content.GCStats;
import dev.galacticraft.mod.content.entity.damage.GCDamageTypes;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.tag.GCItemTags;
import dev.galacticraft.mod.tag.GCFluidTags;
import dev.galacticraft.mod.world.biome.GCBiomes;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dev.galacticraft.mod.Constant.Cape;
import static dev.galacticraft.mod.util.Translations.*;

public class GCTranslationProvider extends TranslationProvider {
    public GCTranslationProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void generateTranslations(HolderLookup.@NotNull Provider registries) {
        this.add("config.galacticraft.seamless_space_travel", "Experimental physical spaceflight");
        this.add("config.galacticraft.seamless_space_travel.description", "Server setting. Continuous rocket flight between built-in planets with your crew. Stations and addon routes continue to use classic travel.");
        this.add("ui.galacticraft.space.departure", "Spaceflight engaged. Steer toward a planet to enter its atmosphere.");
        this.add("ui.galacticraft.space.controls", "%1$s/%2$s pitch | %3$s/%4$s turn | %5$s boost (double-tap to lock) | %6$s brake");
        this.add("ui.galacticraft.space.boost_locked", "BOOST LOCKED - double-tap %1$s or press %2$s to release");
        this.add("ui.galacticraft.space.fuel", "Fuel: %s%%");
        this.add("ui.galacticraft.space.system", "SOL SYSTEM");
        this.add("ui.galacticraft.space.range", "%s m");
        this.add("ui.galacticraft.space.speed", "%s m/s");
        this.add("ui.galacticraft.space.unreachable", "This destination is outside your rocket’s reach.");
        this.add("ui.galacticraft.space.denied", "Atmospheric entry was denied.");
        this.add("tooltip.galacticraft.pressure_rating", "Pressure limit: P%s");
        this.add("tooltip.galacticraft.pressure_controller", "Equip in an accessory slot. Sneak-use to ascend; fully recharge to restore the emergency charge.");
        this.add("message.galacticraft.jupiter.overpressure", "Overpressure: P%s / P%s - ascend!");
        this.add("message.galacticraft.jupiter.low_charge", "Pressure field charge is low - return or ascend!");
        this.add("message.galacticraft.jupiter.ascent_unavailable", "Emergency ascent needs a fully rearmed controller, 4,000 energy, and open air on Jupiter.");
        this.add("message.galacticraft.jupiter.ascent", "Emergency buoyancy engaged. Watch for cloud ceilings.");
        this.add("message.galacticraft.jupiter.entry_shield", "Jupiter requires an Atmospheric Entry Shield in your inventory.");
        this.add("message.galacticraft.jupiter.no_landing", "No clear arrival site is available. Your current location is safe.");
        this.add("gui.galacticraft.jupiter.pressure", "Pressure P%s / P%s  |  Field %s%%");
        this.add("death.attack.pressure", "%1$s was crushed by Jupiter's atmosphere");
        dev.galacticraft.mod.content.block.jupiter.JupiterText.ENGLISH.forEach(this::add);
        dev.galacticraft.mod.content.block.jupiter.JupiterMachineStatuses.ENGLISH.forEach(this::add);
        this.add("death.attack.pressure.player", "%1$s was driven into crushing pressure by %2$s");
        this.add("flag_design.galacticraft.fuck_trump", "Fuck Trump Flag");
        this.add("flag_design.galacticraft.palestine", "Palestine Flag");
        this.add("flag_design.galacticraft.ukraine", "Ukraine Flag");
        this.add("flag_design.galacticraft.ukraine_victory", "Ukraine Victory Flag");
        this.add("entity.galacticraft.cloud_diver", "Cloud Diver");
        this.add("entity.galacticraft.cloud_diver.wreck", "Buoyant Cloud Diver Wreck");
        this.add("container.galacticraft.cloud_diver", "Cloud Diver Cargo");
        this.add("gui.galacticraft.jupiter.diver", "Cloud Diver | Hull %s/300 | Power %s%% | Oxygen %s%%%s");
        this.generateBlockTranslations();
        this.generateItemTranslations();
        this.generateItemTagTranslations();
        this.generateFluidTagTranslations();
        this.generateGasTranslations();
        this.generateEntityTranslations();
        this.generateBannerPatternTranslations();
        this.generateCelestialBodyTranslations();
        this.generateBiomeTranslations();
        this.generateChatTranslations();
        this.generateRocketPartTranslations();
        this.generateSmithingTranslations();
        this.generateSubtitleTranslations();
        this.generateTooltipTranslations();
        this.generateConfigTranslations();
        this.generateSpaceRaceTranslations();
        this.generateSolarPanelTranslations();
        this.generateMachineStatusTranslations();
        this.generateCelestialSelectionTranslations();
        this.generateUiTranslations();
        this.generateWailaTranslations();
        this.generateCompatTranslations();
        this.generateStatsTranslations();
        this.generateAdvancementsTranslations();

        // Tabs in the creative inventory
        this.add(ItemGroup.BLOCKS, "Galacticraft Nova - Overworld");
        this.add(ItemGroup.MOON, "Galacticraft Nova - Moon");
        this.add(ItemGroup.MARS, "Galacticraft Nova - Mars");
        this.add(ItemGroup.VENUS, "Galacticraft Nova - Venus");
        this.add(ItemGroup.MERCURY, "Galacticraft Nova - Mercury");
        this.add(ItemGroup.JUPITER, "Galacticraft Nova - Jupiter");
        this.add(ItemGroup.ASTEROIDS, "Galacticraft Nova - Asteroids");
        this.add(ItemGroup.ITEMS, "Galacticraft Nova - Items");
        this.add(ItemGroup.MACHINES, "Galacticraft Nova - Machines");
        this.add(ItemGroup.CANNED_FOOD, "Galacticraft Nova - Canned Food");

        this.add(RecipeCategory.CIRCUIT_FABRICATOR, "Circuit Fabrication");
        this.add(RecipeCategory.COMPRESSOR, "Compressing");
        this.add(RecipeCategory.ELECTRIC_COMPRESSOR, "Compressing (Electric)");
        this.add(RecipeCategory.ELECTRIC_FURNACE, "Smelting (Electric)");
        this.add(RecipeCategory.ELECTRIC_ARC_FURNACE, "Blasting (Electric)");
        this.add(RecipeCategory.CANNING, "Canning");
        this.add(RecipeCategory.ROCKET_WORKBENCH, "Rocket Crafting");
    }

    protected void generateBlockTranslations() {
        // TORCHES
        this.block(GCBlocks.GLOWSTONE_TORCH, "Glowstone Torch");
        this.block(GCBlocks.GLOWSTONE_WALL_TORCH, "Glowstone Torch");
        this.block(GCBlocks.UNLIT_TORCH, "Unlit Torch");
        this.block(GCBlocks.UNLIT_WALL_TORCH, "Unlit Torch");
        this.block(GCBlocks.UNLIT_SOUL_TORCH, "Unlit Soul Torch");
        this.block(GCBlocks.UNLIT_SOUL_WALL_TORCH, "Unlit Soul Torch");

        // LANTERNS
        this.block(GCBlocks.GLOWSTONE_LANTERN, "Glowstone Lantern");
        this.block(GCBlocks.UNLIT_LANTERN, "Unlit Lantern");
        this.block(GCBlocks.UNLIT_SOUL_LANTERN, "Unlit Soul Lantern");

        // FLUIDS
        this.block(GCBlocks.CRUDE_OIL, "Crude Oil");
        this.block(GCBlocks.FUEL, "Fuel");
        this.block(GCBlocks.SULFURIC_ACID, "Sulfuric Acid");

        // DECORATION BLOCKS
        this.decorationSet(GCBlocks.ALUMINUM_DECORATION, "Aluminum Decoration");
        this.decorationSet(GCBlocks.BRONZE_DECORATION, "Bronze Decoration");
        this.decorationSet(GCBlocks.COPPER_DECORATION, "Copper Decoration");
        this.decorationSet(GCBlocks.IRON_DECORATION, "Iron Decoration");
        this.decorationSet(GCBlocks.METEORIC_IRON_DECORATION, "Meteoric Iron Decoration");
        this.decorationSet(GCBlocks.STEEL_DECORATION, "Steel Decoration");
        this.decorationSet(GCBlocks.TIN_DECORATION, "Tin Decoration");
        this.decorationSet(GCBlocks.TITANIUM_DECORATION, "Titanium Decoration");
        this.decorationSet(GCBlocks.DARK_DECORATION, "Dark Decoration");

        this.block(GCBlocks.VESICULAR_LUNAR_BASALT, "Vesicular Lunar Basalt");
        this.block(GCBlocks.ICE_BEARING_BRECCIA, "Ice Bearing Breccia");
        this.block(GCBlocks.LUNAR_BREAKDOWN_RUBBLE, "Lunar Breakdown Rubble");
        this.block(GCBlocks.LUNAR_SCATTERED_FRAGMENTS, "Lunar Scattered Fragments");
        this.block(GCBlocks.LUNAR_FALLEN_ROOF_SLAB, "Lunar Fallen Roof Slab");
        this.block(GCBlocks.LUNAR_FRACTURED_OUTCROP, "Lunar Fractured Outcrop");
        this.block(GCBlocks.LUNAR_BASALT_WALL_SHELF, "Lunar Basalt Wall Shelf");
        this.block(GCBlocks.LUNAR_CEILING_BREAKDOWN, "Lunar Ceiling Breakdown");
        this.block(GCBlocks.LUNAR_BASALT_BREAKDOWN_RUBBLE, "Lunar Basalt Breakdown Rubble");
        this.block(GCBlocks.LUNAR_FROSTED_BREAKDOWN_RUBBLE, "Lunar Frosted Breakdown Rubble");
        this.block(GCBlocks.ABANDONED_SURVEY_BEACON, "Abandoned Survey Beacon");
        this.block(GCBlocks.HELION_NODULES, "Helion Nodules");
        this.block(GCBlocks.HELION_WALL_CRUST, "Helion Wall Crust");
        this.block(GCBlocks.HELIUM_3_VENT, "Helium-3 Vent");
        this.block(GCBlocks.BURROWER_EGG_CLUSTER, "Burrower Egg Cluster");
        this.block(GCBlocks.LUNAR_BURROWER_EGG, "Lunar Burrower Egg");
        this.add("entity.galacticraft.lunar_burrower.cargo", "Burrower Cargo");
        this.add("entity.galacticraft.lunar_burrower.tunnel_on", "Tunneling ON [%s] · Look to aim, move forward to dig");
        this.add("entity.galacticraft.lunar_burrower.tunnel_off", "Tunneling OFF [%s]");
        this.block(GCBlocks.BURROWER_BROKEN_EGGSHELL, "Burrower Broken Eggshell");
        this.block(GCBlocks.BURROWER_EXCAVATED_TAILINGS, "Excavated Lunar Dirt");
        this.block(GCBlocks.BURROWER_DEN_SCRAPS, "Burrower Den Scraps");
        this.block(GCBlocks.HELIUM_3, "Helium-3 Condensate");
        this.add("item.galacticraft.helium_3_bucket", "Helium-3 Condensate Bucket");

        // MOON NATURAL
        this.block(GCBlocks.MOON_TURF, "Moon Turf");
        this.block(GCBlocks.MOON_ROCKY_REGOLITH, "Moon Rocky Regolith");
        this.block(GCBlocks.MOON_ICY_REGOLITH, "Icy Lunar Regolith");
        this.block(GCBlocks.MOON_MARE_REGOLITH, "Moon Mare Regolith");
        this.block(GCBlocks.MOON_ANORTHOSITE, "Moon Anorthosite");
        this.block(GCBlocks.MOON_IMPACT_BRECCIA, "Moon Impact Breccia");
        this.block(GCBlocks.MOON_DIRT, "Moon Dirt");
        this.block(GCBlocks.MOON_DIRT_PATH, "Moon Dirt Path");
        this.block(GCBlocks.MOON_DUNGEON_BRICK, "Moon Dungeon Brick");

        this.block(GCBlocks.MOON_SURFACE_ROCK, "Moon Surface Rock");
        this.block(GCBlocks.MOON_SURFACE_ROCK_SLAB, "Moon Surface Rock Slab");
        this.block(GCBlocks.MOON_SURFACE_ROCK_STAIRS, "Moon Surface Rock Stairs");
        this.block(GCBlocks.MOON_SURFACE_ROCK_WALL, "Moon Surface Rock Wall");

        this.block(GCBlocks.MOON_ROCK, "Moon Rock");
        this.block(GCBlocks.MOON_ROCK_SLAB, "Moon Rock Slab");
        this.block(GCBlocks.MOON_ROCK_STAIRS, "Moon Rock Stairs");
        this.block(GCBlocks.MOON_ROCK_WALL, "Moon Rock Wall");

        this.block(GCBlocks.MOON_ROCK_BRICK, "Moon Rock Brick");
        this.block(GCBlocks.MOON_ROCK_BRICK_SLAB, "Moon Rock Brick Slab");
        this.block(GCBlocks.MOON_ROCK_BRICK_STAIRS, "Moon Rock Brick Stairs");
        this.block(GCBlocks.MOON_ROCK_BRICK_WALL, "Moon Rock Brick Wall");

        this.block(GCBlocks.CRACKED_MOON_ROCK_BRICK, "Cracked Moon Rock Brick");
        this.block(GCBlocks.CRACKED_MOON_ROCK_BRICK_SLAB, "Cracked Moon Rock Brick Slab");
        this.block(GCBlocks.CRACKED_MOON_ROCK_BRICK_STAIRS, "Cracked Moon Rock Brick Stairs");
        this.block(GCBlocks.CRACKED_MOON_ROCK_BRICK_WALL, "Cracked Moon Rock Brick Wall");

        this.block(GCBlocks.POLISHED_MOON_ROCK, "Polished Moon Rock");
        this.block(GCBlocks.POLISHED_MOON_ROCK_SLAB, "Polished Moon Rock Slab");
        this.block(GCBlocks.POLISHED_MOON_ROCK_STAIRS, "Polished Moon Rock Stairs");
        this.block(GCBlocks.POLISHED_MOON_ROCK_WALL, "Polished Moon Rock Wall");

        this.block(GCBlocks.CHISELED_MOON_ROCK_BRICK, "Chiseled Moon Rock Brick");
        this.block(GCBlocks.MOON_ROCK_PILLAR, "Moon Rock Pillar");

        this.block(GCBlocks.COBBLED_MOON_ROCK, "Cobbled Moon Rock");
        this.block(GCBlocks.COBBLED_MOON_ROCK_SLAB, "Cobbled Moon Rock Slab");
        this.block(GCBlocks.COBBLED_MOON_ROCK_STAIRS, "Cobbled Moon Rock Stairs");
        this.block(GCBlocks.COBBLED_MOON_ROCK_WALL, "Cobbled Moon Rock Wall");

        this.block(GCBlocks.LUNASLATE, "Lunaslate");
        this.block(GCBlocks.LUNASLATE_SLAB, "Lunaslate Slab");
        this.block(GCBlocks.LUNASLATE_STAIRS, "Lunaslate Stairs");
        this.block(GCBlocks.LUNASLATE_WALL, "Lunaslate Wall");

        this.block(GCBlocks.COBBLED_LUNASLATE, "Cobbled Lunaslate");
        this.block(GCBlocks.COBBLED_LUNASLATE_SLAB, "Cobbled Lunaslate Slab");
        this.block(GCBlocks.COBBLED_LUNASLATE_STAIRS, "Cobbled Lunaslate Stairs");
        this.block(GCBlocks.COBBLED_LUNASLATE_WALL, "Cobbled Lunaslate Wall");

        this.block(GCBlocks.MOON_BASALT, "Moon Basalt");
        this.block(GCBlocks.MOON_BASALT_SLAB, "Moon Basalt Slab");
        this.block(GCBlocks.MOON_BASALT_STAIRS, "Moon Basalt Stairs");
        this.block(GCBlocks.MOON_BASALT_WALL, "Moon Basalt Wall");

        this.block(GCBlocks.MOON_BASALT_BRICK, "Moon Basalt Brick");
        this.block(GCBlocks.MOON_BASALT_BRICK_SLAB, "Moon Basalt Brick Slab");
        this.block(GCBlocks.MOON_BASALT_BRICK_STAIRS, "Moon Basalt Brick Stairs");
        this.block(GCBlocks.MOON_BASALT_BRICK_WALL, "Moon Basalt Brick Wall");

        this.block(GCBlocks.CRACKED_MOON_BASALT_BRICK, "Cracked Moon Basalt Brick");
        this.block(GCBlocks.CRACKED_MOON_BASALT_BRICK_SLAB, "Cracked Moon Basalt Brick Slab");
        this.block(GCBlocks.CRACKED_MOON_BASALT_BRICK_STAIRS, "Cracked Moon Basalt Brick Stairs");
        this.block(GCBlocks.CRACKED_MOON_BASALT_BRICK_WALL, "Cracked Moon Basalt Brick Wall");

        // MOON PLANTS

        this.block(GCBlocks.MOON_WEED, "Moon Weed");
        this.block(GCBlocks.MOON_SHRUBS, "Moon Shrubs");
        this.block(GCBlocks.MOON_MOSS, "Moon Moss");
        this.block(GCBlocks.MOON_TANGLE, "Moon Tangle");

        this.block(GCBlocks.FALLEN_METEOR, "Fallen Meteor");

        // MARS NATURAL
        this.block(GCBlocks.MARS_SURFACE_ROCK, "Mars Surface Rock");
        this.block(GCBlocks.MARS_ROCKY_REGOLITH, "Mars Rocky Regolith");
        this.block(GCBlocks.MARS_BASALTIC_SAND, "Mars Basaltic Sand");
        this.block(GCBlocks.MARS_WEATHERED_BASALT, "Mars Weathered Basalt");
        this.block(GCBlocks.MARS_SEDIMENTARY_ROCK, "Mars Sedimentary Rock");
        this.block(GCBlocks.MARS_WATER_ICE, "Martian Water Ice");
        this.block(GCBlocks.MARS_LAYERED_ICE, "Polar Layered Ice");
        this.block(GCBlocks.MARS_DRY_ICE, "CO\u2082 Frost");
        this.block(GCBlocks.MARS_FROZEN_BRINE, "Frozen Brine");
        this.block(GCBlocks.MARS_DUST_LAYER, "Martian Dust");
        this.block(GCBlocks.MARS_SUB_SURFACE_ROCK, "Mars Sub-Surface Rock");

        this.block(GCBlocks.MARS_STONE, "Mars Stone");
        this.block(GCBlocks.MARS_STONE_SLAB, "Mars Stone Slab");
        this.block(GCBlocks.MARS_STONE_STAIRS, "Mars Stone Stairs");
        this.block(GCBlocks.MARS_STONE_WALL, "Mars Stone Wall");

        this.block(GCBlocks.MARS_COBBLESTONE, "Mars Cobblestone");
        this.block(GCBlocks.MARS_COBBLESTONE_SLAB, "Mars Cobblestone Slab");
        this.block(GCBlocks.MARS_COBBLESTONE_STAIRS, "Mars Cobblestone Stairs");
        this.block(GCBlocks.MARS_COBBLESTONE_WALL, "Mars Cobblestone Wall");

        dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.NAMES.forEach(this::block);
        // JUPITER CLOUDLANDS
        this.block(GCBlocks.DENSE_CLOUD, "Dense Cloud");
        this.block(GCBlocks.PACKED_CLOUD, "Packed Cloud");
        this.block(GCBlocks.AMMONIA_FROST, "Ammonia Frost");
        this.add("biome.galacticraft.jupiter_cloudlands", "Jupiter White Zones");
        this.add("biome.galacticraft.jupiter_amber_belts", "Jupiter Amber Belts");
        this.add("biome.galacticraft.jupiter_crystal_fronts", "Jupiter Crystal Fronts");
        this.add("biome.galacticraft.jupiter_calm_eye", "Jupiter Calm Eye");
        this.add("biome.galacticraft.jupiter_red_vortex", "Jupiter Red Vortex");

        // ASTEROID NATURAL
        this.block(GCBlocks.ASTEROID_ROCK, "Asteroid Rock");
        this.block(GCBlocks.ASTEROID_ROCK_1, "Asteroid Rock");
        this.block(GCBlocks.ASTEROID_ROCK_2, "Asteroid Rock");

        // VENUS NATURAL
        this.block(GCBlocks.SOFT_VENUS_ROCK, "Soft Venus Rock");
        this.block(GCBlocks.HARD_VENUS_ROCK, "Hard Venus Rock");
        this.block(GCBlocks.SCORCHED_VENUS_ROCK, "Scorched Venus Rock");
        this.block(GCBlocks.VENUS_PLAINS_BASALT, "Venus Plains Basalt");
        this.block(GCBlocks.VENUS_TESSERA_ROCK, "Venus Tessera Rock");
        this.block(GCBlocks.VENUS_FLOW_BASALT, "Venus Flow Basalt");
        this.block(GCBlocks.VENUS_STONY_REGOLITH, "Venus Stony Regolith");
        this.block(GCBlocks.VOLCANIC_ROCK, "Volcanic Rock");
        this.block(GCBlocks.PUMICE, "Pumice");
        this.block(GCBlocks.VAPOR_SPOUT, "Vapor Spout");
        this.block(GCBlocks.VOLCANO_VENT, "Volcano Vent");
        this.block(GCBlocks.FUMAROLE, "Fumarole");
        this.block(GCBlocks.HOT_LAVA_ROCK, "Hot Lava Rock");
        this.block(GCBlocks.FRESH_VOLCANIC_ROCK, "Fresh Volcanic Rock");
        this.block(GCBlocks.LAVA_BOMB_CORE, "Lava Bomb Core");
        this.block(GCBlocks.VOLCANIC_GLASS, "Volcanic Glass");

        // MERCURY NATURAL
        this.block(GCBlocks.MERCURY_ROCKY_REGOLITH, "Mercury Rocky Regolith");
        this.block(GCBlocks.MERCURY_PLAINS_ROCK, "Mercury Plains Rock");
        this.block(GCBlocks.MERCURY_IMPACT_BRECCIA, "Mercury Impact Breccia");
        this.block(GCBlocks.MERCURY_DARK_REGOLITH, "Mercury Dark Regolith");
        this.block(GCBlocks.MERCURY_SURFACE_ROCK, "Mercury Surface Rock");
        this.block(GCBlocks.MERCURY_SUB_SURFACE_ROCK, "Mercury Sub-Surface Rock");
        this.block(GCBlocks.MERCURY_STONE, "Mercury Stone");
        this.block(GCBlocks.MERCURY_SCARP_ROCK, "Mercury Scarp Rock");
        this.block(GCBlocks.MERCURY_CRYSTAL_CLUSTER, "Mercury Crystal Cluster");
        this.block(GCBlocks.POLAR_ICE, "Polar Ice");
        this.block(GCBlocks.HOLLOW_DEPOSIT, "Hollow Deposit");
        this.block(GCBlocks.HEAT_SINK, "Heat Sink");
        this.block(GCBlocks.TELESCOPE, "Telescope");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.HELP, "Left-click: lock on / release  \u00B7  Scroll: zoom  \u00B7  Sneak: step back");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.NO_SKY, "The telescope needs a clear view of the sky");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.SUN_WARNING, "Never point a telescope at the Sun!");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.LOST, "Lost the target below the horizon");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.RELEASED, "Released");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.NOTHING, "Nothing in the field of view to lock onto");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.TRACKING, "Tracking %s");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.TRACKING_LABEL, "Tracking: %s");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.LOGGED, "Observation of %s logged");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.ALREADY_LOGGED, "Already in your observation log");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.ZOOM_TO_OBSERVE, "Zoom to at least %s to observe");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.LOG, "Observed:");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.DAYLIGHT, "Daylight washes out the planets - come back at night");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.TRAVEL_LOCKED, "This server requires observing %s through a telescope before you can travel there");
        this.add(dev.galacticraft.mod.util.Translations.Telescope.SCREEN_LOCKED, "Observe it through a telescope first");
        this.block(GCBlocks.SURGE_ARRESTOR, "Surge Arrestor");
        this.block(GCBlocks.CALORIS_VAULT_BRICKS, "Caloris Vault Bricks");
        this.block(GCBlocks.CHISELED_CALORIS_VAULT_BRICKS, "Chiseled Caloris Vault Bricks");
        this.block(GCBlocks.CALORIS_VAULT_LAMP, "Caloris Vault Lamp");

        // MISC DECOR
        this.block(GCBlocks.WALKWAY, "Walkway");
        this.block(GCBlocks.FLUID_PIPE_WALKWAY, "Fluid Pipe Walkway");
        this.block(GCBlocks.WIRE_WALKWAY, "Wire Walkway");
        this.block(GCBlocks.HEAVY_WIRE_WALKWAY, "Heavy Wire Walkway");
        this.block(GCBlocks.TIN_LADDER, "Tin Ladder");
        this.block(GCBlocks.IRON_GRATING, "Iron Grating");
        this.block(GCBlocks.METEORIC_IRON_DOOR, "Meteoric Iron Door");

        // SPECIAL
        GCBlocks.COLORED_ALUMINUM_WIRES.forEach((color, wire) -> this.block(wire, TranslationProvider.normalizeName(color.getName()) + " Aluminum Wire"));
        GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES.forEach((color, wire) -> this.block(wire, TranslationProvider.normalizeName(color.getName()) + " Heavy Aluminum Wire"));
        this.block(GCBlocks.SEALABLE_ALUMINUM_WIRE, "Sealable Aluminum Wire");
        this.block(GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE, "Heavy Sealable Aluminum Wire");
        this.block(GCBlocks.GLASS_FLUID_PIPE, "Glass Fluid Pipe");
        this.block(GCBlocks.SEALABLE_GLASS_FLUID_PIPE, "Sealable Glass Fluid Pipe");
        this.block(GCBlocks.FUELING_PAD, "Fueling Pad");
        this.block(GCBlocks.ROCKET_LAUNCH_PAD, "Rocket Launch Pad");
        this.block(GCBlocks.ROCKET_WORKBENCH, "Rocket Workbench");
        this.block(GCBlocks.PARACHEST, "Parachest");

        for (Map.Entry<PipeColor, Block> entry : GCBlocks.GLASS_FLUID_PIPES.entrySet()) {
            PipeColor color = entry.getKey();
            if (color != PipeColor.CLEAR) {
                this.block(entry.getValue(), TranslationProvider.normalizeName(color.getName()) + " Stained Glass Fluid Pipe");
            }
        }

        for (Map.Entry<PipeColor, Block> entry : GCBlocks.SEALABLE_GLASS_FLUID_PIPES.entrySet()) {
            PipeColor color = entry.getKey();
            if (color != PipeColor.CLEAR) {
                this.block(entry.getValue(), TranslationProvider.normalizeName(color.getName()) + " Sealable Stained Glass Fluid Pipe");
            }
        }

        // VACUUM GLASS
        this.block(GCBlocks.VACUUM_GLASS, "Vacuum Glass");
        this.block(GCBlocks.CLEAR_VACUUM_GLASS, "Vacuum Glass (Clear)");
        this.block(GCBlocks.STRONG_VACUUM_GLASS, "Vacuum Glass (Strong)");

        // MOON GLASSES
        this.block(GCBlocks.OLIVINE_GLASS, "Olivine Glass");
        this.block(GCBlocks.OLIVINE_GLASS_PANE, "Olivine Glass Pane");
        this.block(GCBlocks.MOON_GLASS, "Moon Glass");
        this.block(GCBlocks.MOON_GLASS_PANE, "Moon Glass Pane");

        // ORES
        this.block(GCBlocks.MARS_IRON_ORE, "Mars Iron Ore");
        this.block(GCBlocks.ASTEROID_IRON_ORE, "Asteroid Iron Ore");

        this.block(GCBlocks.MOON_COPPER_ORE, "Moon Copper Ore");
        this.block(GCBlocks.LUNASLATE_COPPER_ORE, "Lunaslate Copper Ore");
        this.block(GCBlocks.MARS_COPPER_ORE, "Mars Copper Ore");
        this.block(GCBlocks.VENUS_COPPER_ORE, "Venus Copper Ore");

        this.block(GCBlocks.SILICON_ORE, "Silicon Ore");
        this.block(GCBlocks.DEEPSLATE_SILICON_ORE, "Deepslate Silicon Ore");

        this.block(GCBlocks.TIN_ORE, "Tin Ore");
        this.block(GCBlocks.DEEPSLATE_TIN_ORE, "Deepslate Tin Ore");
        this.block(GCBlocks.MOON_TIN_ORE, "Moon Tin Ore");
        this.block(GCBlocks.LUNASLATE_TIN_ORE, "Lunaslate Tin Ore");
        this.block(GCBlocks.MARS_TIN_ORE, "Mars Tin Ore");
        this.block(GCBlocks.VENUS_TIN_ORE, "Venus Tin Ore");

        this.block(GCBlocks.ALUMINUM_ORE, "Aluminum Ore");
        this.block(GCBlocks.DEEPSLATE_ALUMINUM_ORE, "Deepslate Aluminum Ore");
        this.block(GCBlocks.ASTEROID_ALUMINUM_ORE, "Asteroid Aluminum Ore");
        this.block(GCBlocks.VENUS_ALUMINUM_ORE, "Venus Aluminum Ore");

        this.block(GCBlocks.MOON_CHEESE_ORE, "Moon Cheese Ore");

        this.block(GCBlocks.LUNAR_SAPPHIRE_ORE, "Lunar Sapphire Ore");

        this.block(GCBlocks.DESH_ORE, "Desh Ore");

        this.block(GCBlocks.ILMENITE_ORE, "Ilmenite Ore");

        this.block(GCBlocks.GALENA_ORE, "Galena Ore");

        this.block(GCBlocks.SOLAR_ORE, "Solar Ore");

        this.block(GCBlocks.OLIVINE_CLUSTER, "Olivine Cluster");
        this.block(GCBlocks.OLIVINE_BASALT, "Olivine Basalt");
        this.block(GCBlocks.RICH_OLIVINE_BASALT, "Rich Olivine Basalt");

        // COMPACT MINERAL BLOCKS
        this.block(GCBlocks.SILICON_BLOCK, "Block of Silicon");
        this.block(GCBlocks.METEORIC_IRON_BLOCK, "Block of Meteoric Iron");
        this.block(GCBlocks.DESH_BLOCK, "Block of Desh");
        this.block(GCBlocks.ALUMINUM_BLOCK, "Block of Aluminum");
        this.block(GCBlocks.TIN_BLOCK, "Block of Tin");
        this.block(GCBlocks.TITANIUM_BLOCK, "Block of Titanium");
        this.block(GCBlocks.LEAD_BLOCK, "Block of Lead");
        this.block(GCBlocks.LUNAR_SAPPHIRE_BLOCK, "Block of Lunar Sapphire");
        this.block(GCBlocks.OLIVINE_BLOCK, "Block of Olivine");
        this.block(GCBlocks.BUDDING_OLIVINE, "Budding Olivine");
        this.block(GCBlocks.RAW_METEORIC_IRON_BLOCK, "Block of Raw Meteoric Iron");
        this.block(GCBlocks.RAW_DESH_BLOCK, "Block of Raw Desh");
        this.block(GCBlocks.RAW_ALUMINUM_BLOCK, "Block of Raw Aluminum");
        this.block(GCBlocks.RAW_TIN_BLOCK, "Block of Raw Tin");
        this.block(GCBlocks.RAW_TITANIUM_BLOCK, "Block of Raw Titanium");
        this.block(GCBlocks.RAW_LEAD_BLOCK, "Block of Raw Lead");

        // CHEESE BLOCKS
        this.block(GCBlocks.MOON_CHEESE_BLOCK, "Moon Cheese Block");
        this.block(GCBlocks.MOON_CHEESE_LOG, "Moon Cheese Log");
        this.block(GCBlocks.MOON_CHEESE_LEAVES, "Moon Cheese Leaves");

        this.block(GCBlocks.MOON_CHEESE_WHEEL, "Moon Cheese Wheel");
        this.block(GCBlocks.CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Candle");
        this.block(GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with White Candle");
        this.block(GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Orange Candle");
        this.block(GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Magenta Candle");
        this.block(GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Light Blue Candle");
        this.block(GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Yellow Candle");
        this.block(GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Lime Candle");
        this.block(GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Pink Candle");
        this.block(GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Gray Candle");
        this.block(GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Light Gray Candle");
        this.block(GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Cyan Candle");
        this.block(GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Purple Candle");
        this.block(GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Blue Candle");
        this.block(GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Brown Candle");
        this.block(GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Green Candle");
        this.block(GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Red Candle");
        this.block(GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL, "Moon Cheese Wheel with Black Candle");

        // MOON VILLAGER SPECIAL
        this.block(GCBlocks.LUNAR_CARTOGRAPHY_TABLE, "Lunar Cartography Table");

        // MISC WORLD GEN
        this.block(GCBlocks.CAVERNOUS_VINES, "Cavernous Vines");
        this.block(GCBlocks.CAVERNOUS_VINES_PLANT, "Cavernous Vines Plant");
        this.block(GCBlocks.BOSS_SPAWNER, "Boss Spawner");
        this.block(GCBlocks.TREASURE_CHEST_TIER_1, "Tier 1 Treasure Chest");
        this.block(GCBlocks.TREASURE_CHEST_TIER_2, "Tier 2 Treasure Chest");
        this.block(GCBlocks.TREASURE_CHEST_TIER_3, "Tier 3 Treasure Chest");

        // MULTIBLOCK PARTS
        this.block(GCBlocks.SOLAR_PANEL_PART, "Solar Panel");
        this.block(GCBlocks.CRYOGENIC_CHAMBER_PART, "Cryogenic Chamber");

        // MISC MACHINES
        this.block(GCBlocks.CRYOGENIC_CHAMBER, "Cryogenic Chamber");
        this.block(GCBlocks.PLAYER_TRANSPORT_TUBE, "Player Transport Tube");

        // MACHINES
        this.block(GCBlocks.CIRCUIT_FABRICATOR, "Circuit Fabricator");
        this.block(GCBlocks.COMPRESSOR, "Compressor");
        this.block(GCBlocks.ELECTRIC_COMPRESSOR, "Electric Compressor");
        this.block(GCBlocks.COAL_GENERATOR, "Coal Generator");
        this.block(GCBlocks.GEOTHERMAL_GENERATOR, "Geothermal Generator");
        this.block(GCBlocks.SHORT_RANGE_TELEPAD, "Short Range Telepad");
        this.blockDesc(GCBlocks.SHORT_RANGE_TELEPAD, "Links unique addresses in the same dimension, less than 256 blocks apart. Stand in the center for 150 ticks. Uses 50 gJ/t while enabled and 2,500 gJ from each pad per teleport; accepts power above the top-center block or from a battery.");
        this.add("ui.galacticraft.telepad.address", "Address:");
        this.add("ui.galacticraft.telepad.destination", "Destination:");
        this.add("ui.galacticraft.telepad.enable", "Enable");
        this.add("ui.galacticraft.telepad.disable", "Disable");
        this.add("ui.galacticraft.telepad.disabled", "Disabled");
        this.add("ui.galacticraft.telepad.invalid_address", "Address unset or in use");
        this.add("ui.galacticraft.telepad.no_energy", "Needs 2,500 gJ to teleport");
        this.add("ui.galacticraft.telepad.receiving", "Receiving active");
        this.add("ui.galacticraft.telepad.sending", "Sending active");
        this.add("ui.galacticraft.telepad.progress", "Sending: %s%%");
        this.add("ui.galacticraft.telepad.target.1", "Target address not found");
        this.add("ui.galacticraft.telepad.target.2", "Target beyond %s blocks");
        this.add("ui.galacticraft.telepad.target.3", "Target in another dimension");
        this.add("ui.galacticraft.telepad.target.4", "Target disabled");
        this.add("ui.galacticraft.telepad.target.5", "Target needs 2,500 gJ");
        this.add("ui.galacticraft.telepad.target.6", "Target landing area blocked");
        this.add("ui.galacticraft.telepad.target.7", "Target is this telepad");
        this.blockDesc(GCBlocks.GEOTHERMAL_GENERATOR, "Generates 30–200 gJ/t above a vapor spout with a clear shaft to sulfuric acid, less than 20 blocks below.");
        this.add("ui.galacticraft.machine.status.invalid_spout", "Invalid Vapor Spout");
        this.add("ui.galacticraft.geothermal.spout_hint", "Clear shaft to sulfuric acid");
        this.add("ui.galacticraft.geothermal.generating", "Generating: %s gJ/t");
        this.add("ui.galacticraft.geothermal.enable", "Enable");
        this.add("ui.galacticraft.geothermal.disable", "Disable");
        this.add("ui.galacticraft.geothermal.disabled", "Disabled");
        this.block(GCBlocks.BASIC_SOLAR_PANEL, "Basic Solar Panel");
        this.block(GCBlocks.ADVANCED_SOLAR_PANEL, "Advanced Solar Panel");
        this.block(GCBlocks.ENERGY_STORAGE_MODULE, "Energy Storage Module");
        this.block(GCBlocks.ENERGY_STORAGE_CLUSTER, "Energy Storage Cluster");
        this.block(GCBlocks.OXYGEN_DETECTOR, "Oxygen Detector");
        this.block(GCBlocks.ELECTRIC_FURNACE, "Electric Furnace");
        this.block(GCBlocks.ELECTRIC_ARC_FURNACE, "Electric Arc Furnace");
        this.block(GCBlocks.REFINERY, "Refinery");
        this.block(GCBlocks.GAS_LIQUEFIER, "Gas Liquefier");
        this.block(GCBlocks.METHANE_SYNTHESIZER, "Methane Synthesizer");
        this.add("fluid.galacticraft.liquid_oxygen", "Liquid Oxygen");
        this.add("fluid.galacticraft.liquid_nitrogen", "Liquid Nitrogen");
        this.add("fluid.galacticraft.liquid_argon", "Liquid Argon");
        this.add("fluid.galacticraft.argon", "Argon");
        this.add("fluid.galacticraft.atmospheric_gases", "Atmospheric Gases");
        this.add("ui.galacticraft.gas_machine.start", "Start");
        this.add("ui.galacticraft.gas_machine.stop", "Stop");
        this.add("ui.galacticraft.machine.status.liquefying", "Liquefying");
        this.add("ui.galacticraft.machine.status.synthesizing", "Synthesizing");
        this.add("ui.galacticraft.machine.status.missing_gas", "No Gas");
        this.add("ui.galacticraft.machine.status.missing_carbon", "Needs Carbon");
        this.blockDesc(GCBlocks.GAS_LIQUEFIER, "Liquefies methane into rocket fuel and separates atmospheric gases into cryogenic liquids.");
        this.blockDesc(GCBlocks.METHANE_SYNTHESIZER, "Synthesizes methane from hydrogen and carbon fragments or atmospheric carbon dioxide.");
        this.block(GCBlocks.WATER_ELECTROLYZER, "Water Electrolyzer");
        this.blockDesc(GCBlocks.WATER_ELECTROLYZER, "Splits water into oxygen and twice as much hydrogen. Feed the oxygen to sealers and tanks, and the hydrogen to a Methane Synthesizer.");
        this.block(GCBlocks.WATER_PUMP, "Water Pump");
        this.blockDesc(GCBlocks.WATER_PUMP, "Pumps one bucket of water every half second from the water directly beneath it. Pools that refill themselves are never drained.");
        this.block(GCBlocks.MOISTURE_CONDENSER, "Moisture Condenser");
        this.blockDesc(GCBlocks.MOISTURE_CONDENSER, "Slowly condenses water from humid air drawn through its top intake. Works best in rain and wet biomes; on airless worlds it only works inside a sealed habitat.");
        this.add("ui.galacticraft.machine.status.pumping", "Pumping");
        this.add("ui.galacticraft.machine.status.no_water_source", "No Water Below");
        this.add("ui.galacticraft.machine.status.condensing", "Condensing");
        this.add("ui.galacticraft.machine.status.too_dry", "Air Too Dry");
        this.add("ui.galacticraft.machine.status.intake_blocked", "Intake Blocked");
        this.add("ui.galacticraft.machine.status.overheated", "Overheated");
        this.add("ui.galacticraft.machine.status.flare_tripped", "Tripped by Solar Flare");
        this.add("ui.galacticraft.machine.status.running_hot", "Running Hot");
        this.add("ui.galacticraft.machine.status.electrolyzing", "Electrolyzing");
        this.add("ui.galacticraft.water_pump.sources", "Water sources: %s");
        this.add("ui.galacticraft.water_pump.unlimited", "Source refills itself");
        this.add("ui.galacticraft.water_pump.no_source", "Place above water");
        this.add("ui.galacticraft.water_pump.stroke", "Pump stroke (%s buckets/s)");
        this.add("ui.galacticraft.moisture_condenser.rate", "Output: %s mB/s");
        this.add("ui.galacticraft.moisture_condenser.humidity", "Humidity: %s%%");
        this.block(GCBlocks.OXYGEN_COLLECTOR, "Oxygen Collector");
        this.block(GCBlocks.OXYGEN_SEALER, "Oxygen Sealer");
        this.block(GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR, "Bubble Distributor");
        this.block(GCBlocks.TERRAFORMER, "Terraformer");
        this.block(GCBlocks.OXYGEN_COMPRESSOR, "Oxygen Compressor");
        this.block(GCBlocks.OXYGEN_STORAGE_MODULE, "Oxygen Storage Module");
        this.block(GCBlocks.FUEL_LOADER, "Fuel Loader");
        this.block(GCBlocks.CARGO_LOADER, "Cargo Loader");
        this.block(GCBlocks.LAUNCH_CONTROLLER, "Launch Controller");
        this.block(GCBlocks.CARGO_UNLOADER, "Cargo Unloader");
        this.block(GCBlocks.ASTRO_MINER_BASE, "Astro Miner Base");
        this.block(GCBlocks.FLUID_TANK, "Fluid Tank");
        this.block(GCBlocks.PAINTER, "Painter");
        this.block(GCBlocks.DECONSTRUCTOR, "Deconstructor");

        this.block(GCBlocks.AIR_LOCK_CONTROLLER, "Airlock Controller");
        this.block(GCBlocks.AIR_LOCK_FRAME, "Airlock Frame");
        this.block(GCBlocks.AIR_LOCK_SEAL, "Airlock Seal");
    }

    protected void generateItemTranslations() {
        // MATERIALS
        this.item(GCItems.SILICON, "Silicon");

        this.item(GCItems.RAW_METEORIC_IRON, "Raw Meteoric Iron");
        this.item(GCItems.METEORIC_IRON_INGOT, "Meteoric Iron Ingot");
        this.item(GCItems.METEORIC_IRON_NUGGET, "Meteoric Iron Nugget");
        this.item(GCItems.COMPRESSED_METEORIC_IRON, "Compressed Meteoric Iron");

        this.item(GCItems.OLIVINE_SHARD, "Olivine Shard");

        this.item(GCItems.RAW_DESH, "Raw Desh");
        this.item(GCItems.DESH_INGOT, "Desh Ingot");
        this.item(GCItems.DESH_NUGGET, "Desh Nugget");
        this.item(GCItems.COMPRESSED_DESH, "Compressed Desh");

        this.item(GCItems.RAW_LEAD, "Raw Lead");
        this.item(GCItems.LEAD_INGOT, "Lead Ingot");
        this.item(GCItems.LEAD_NUGGET, "Lead Nugget");

        this.item(GCItems.RAW_ALUMINUM, "Raw Aluminum");
        this.item(GCItems.ALUMINUM_INGOT, "Aluminum Ingot");
        this.item(GCItems.ALUMINUM_NUGGET, "Aluminum Nugget");
        this.item(GCItems.COMPRESSED_ALUMINUM, "Compressed Aluminum");

        this.item(GCItems.RAW_TIN, "Raw Tin");
        this.item(GCItems.TIN_INGOT, "Tin Ingot");
        this.item(GCItems.TIN_NUGGET, "Tin Nugget");
        this.item(GCItems.COMPRESSED_TIN, "Compressed Tin");

        this.item(GCItems.RAW_TITANIUM, "Raw Titanium");
        this.item(GCItems.TITANIUM_INGOT, "Titanium Ingot");
        this.item(GCItems.TITANIUM_NUGGET, "Titanium Nugget");
        this.item(GCItems.COMPRESSED_TITANIUM, "Compressed Titanium");

        this.item(GCItems.COMPRESSED_BRONZE, "Compressed Bronze");
        this.item(GCItems.COMPRESSED_COPPER, "Compressed Copper");
        this.item(GCItems.COMPRESSED_IRON, "Compressed Iron");
        this.item(GCItems.COMPRESSED_STEEL, "Compressed Steel");

        this.item(GCItems.LUNAR_SAPPHIRE, "Lunar Sapphire");
        this.item(GCItems.DESH_STICK, "Desh Stick");
        this.item(GCItems.CARBON_FRAGMENTS, "Carbon Fragments");
        this.item(GCItems.SOLAR_DUST, "Solar Dust");
        this.item(GCItems.VOLCANIC_GLASS_SHARD, "Volcanic Glass Shard");
        this.item(GCItems.MERCURY_CRYSTAL_SHARD, "Mercury Crystal Shard");
        this.item(GCItems.HOLLOW_SALTS, "Hollow Salts");
        this.item(GCItems.REFLECTIVE_COATING, "Reflective Coating");
        this.add("tooltip.galacticraft.reflective_coating", "Reflective coating");
        this.item(GCItems.BASIC_WAFER, "Basic Wafer");
        this.item(GCItems.ADVANCED_WAFER, "Advanced Wafer");
        this.item(GCItems.BEAM_CORE, "Beam Core");
        this.item(GCItems.CANVAS, "Canvas");

        this.item(GCItems.FLUID_MANIPULATOR, "Fluid Manipulator");
        this.item(GCItems.OXYGEN_CONCENTRATOR, "Oxygen Concentrator");
        this.item(GCItems.OXYGEN_FAN, "Oxygen Fan");
        this.item(GCItems.OXYGEN_VENT, "Oxygen Vent");
        this.item(GCItems.SENSOR_LENS, "Sensor Lens");
        this.item(GCItems.BLUE_SOLAR_WAFER, "Blue Solar Wafer");
        this.item(GCItems.SINGLE_SOLAR_MODULE, "Single Solar Module");
        this.item(GCItems.FULL_SOLAR_PANEL, "Full Solar Panel");
        this.item(GCItems.SOLAR_ARRAY_WAFER, "Solar Array Wafer");
        this.item(GCItems.SOLAR_ARRAY_PANEL, "Solar Array Panel");
        this.item(GCItems.STEEL_POLE, "Steel Pole");
        this.item(GCItems.COPPER_CANISTER, "Copper Canister");
        this.item(GCItems.TIN_CANISTER, "Tin Canister");
        this.item(GCItems.THERMAL_CLOTH, "Thermal Cloth");
        this.item(GCItems.ISOTHERMAL_FABRIC, "Isothermal Fabric");
        this.item(GCItems.ORION_DRIVE, "Orion Drive");
        this.item(GCItems.ATMOSPHERIC_VALVE, "Atmospheric Valve");
        this.item(GCItems.AMBIENT_THERMAL_CONTROLLER, "Ambient Thermal Controller");

        // FOOD
        this.add(Items.CANNED_FOOD_TEMPLATE, "Canned %s");
        this.item(GCItems.CANNED_FOOD, "Canned Food");
        this.item(GCItems.EMPTY_CAN, "Empty Can");

        this.item(GCItems.MOON_CHEESE_CURD, "Moon Cheese Curd");
        this.item(GCItems.MOON_CHEESE_SLICE, "Moon Cheese Slice");

        this.item(GCItems.CRACKER, "Cracker");
        this.item(GCItems.CHEESE_CRACKER, "Cracker with Moon Cheese");

        this.item(GCItems.BURGER_BUN, "Burger Bun");
        this.item(GCItems.GROUND_BEEF, "Raw Beef Patty");
        this.item(GCItems.BEEF_PATTY, "Cooked Beef Patty");
        this.item(GCItems.CHEESEBURGER, "Cheeseburger");
        this.item(GCItems.MOON_TANGLE_FRUIT, "Moon Tangle Fruit");

        // ROCKET PLATES
        this.item(GCItems.TIER_1_HEAVY_DUTY_PLATE, "Heavy Plating");
        this.item(GCItems.TIER_2_HEAVY_DUTY_PLATE, "Thick Heavy Plating");
        this.item(GCItems.TIER_3_HEAVY_DUTY_PLATE, "Reinforced Heavy Plating");

        // THROWABLE METEOR CHUNKS
        this.item(GCItems.THROWABLE_METEOR_CHUNK, "Throwable Meteor Chunk");
        this.item(GCItems.HOT_THROWABLE_METEOR_CHUNK, "Hot Throwable Meteor Chunk");

        // ARMOR
        this.item(GCItems.HEAVY_DUTY_HELMET, "Heavy Duty Helmet");
        this.item(GCItems.HEAVY_DUTY_CHESTPLATE, "Heavy Duty Chestplate");
        this.item(GCItems.HEAVY_DUTY_LEGGINGS, "Heavy Duty Leggings");
        this.item(GCItems.HEAVY_DUTY_BOOTS, "Heavy Duty Boots");

        this.item(GCItems.DESH_HELMET, "Desh Helmet");
        this.item(GCItems.DESH_CHESTPLATE, "Desh Chestplate");
        this.item(GCItems.DESH_LEGGINGS, "Desh Leggings");
        this.item(GCItems.DESH_BOOTS, "Desh Boots");

        this.item(GCItems.TITANIUM_HELMET, "Titanium Helmet");
        this.item(GCItems.TITANIUM_CHESTPLATE, "Titanium Chestplate");
        this.item(GCItems.TITANIUM_LEGGINGS, "Titanium Leggings");
        this.item(GCItems.TITANIUM_BOOTS, "Titanium Boots");

        this.item(GCItems.SENSOR_GLASSES, "Sensor Glasses");

        // TOOLS + WEAPONS
        this.item(GCItems.HEAVY_DUTY_SWORD, "Heavy Duty Sword");
        this.item(GCItems.HEAVY_DUTY_SHOVEL, "Heavy Duty Shovel");
        this.item(GCItems.HEAVY_DUTY_PICKAXE, "Heavy Duty Pickaxe");
        this.item(GCItems.HEAVY_DUTY_AXE, "Heavy Duty Axe");
        this.item(GCItems.HEAVY_DUTY_HOE, "Heavy Duty Hoe");

        this.item(GCItems.DESH_SWORD, "Desh Sword");
        this.item(GCItems.DESH_SHOVEL, "Desh Shovel");
        this.item(GCItems.DESH_PICKAXE, "Desh Pickaxe");
        this.item(GCItems.DESH_AXE, "Desh Axe");
        this.item(GCItems.DESH_HOE, "Desh Hoe");

        this.item(GCItems.TITANIUM_SWORD, "Titanium Sword");
        this.item(GCItems.TITANIUM_SHOVEL, "Titanium Shovel");
        this.item(GCItems.TITANIUM_PICKAXE, "Titanium Pickaxe");
        this.item(GCItems.TITANIUM_AXE, "Titanium Axe");
        this.item(GCItems.TITANIUM_HOE, "Titanium Hoe");

        this.item(GCItems.STANDARD_WRENCH, "Standard Wrench");

        this.item(GCItems.FLUID_CANISTER, "Empty Canister");
        this.add(Items.FLUID_CANISTER_FILLED, "%s Canister");
        this.add(Items.FLUID_CANISTER_INFINITE, "Infinite %s Canister");
        this.add(Items.TEAM_FLAG, "Team Flag");
        this.add(Items.TEAM_FLAG_OF, "%s Flag");

        // SMITHING TEMPLATES
        this.item(GCItems.TITANTIUM_UPGRADE_SMITHING_TEMPLATE, "Smithing Template");

        // BATTERIES
        dev.galacticraft.mod.content.item.jupiter.JupiterItems.NAMES.forEach(this::item);
        this.item(GCItems.BATTERY, "Battery");
        this.item(GCItems.INFINITE_BATTERY, "Infinite Battery");

        // PICTURES
        this.item(GCItems.ASTEROID_PICTURE, "Asteroid Picture");
        this.item(GCItems.EARTH_PICTURE, "Earth Picture");
        this.item(GCItems.MOON_PICTURE, "Moon Picture");
        this.item(GCItems.MARS_PICTURE, "Mars Picture");
        this.item(GCItems.VENUS_PICTURE, "Venus Picture");
        this.item(GCItems.MERCURY_PICTURE, "Mercury Picture");
        this.item(GCItems.JUPITER_PICTURE, "Jupiter Picture");

        // FLUID BUCKETS
        this.item(GCItems.CRUDE_OIL_BUCKET, "Oil Bucket");
        this.item(GCItems.FUEL_BUCKET, "Fuel Bucket");
        this.item(GCItems.SULFURIC_ACID_BUCKET, "Sulfuric Acid Bucket");

        // GALACTICRAFT INVENTORY
        this.item(GCItems.PARACHUTE, "Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.WHITE), "White Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.ORANGE), "Orange Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.MAGENTA), "Magenta Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.LIGHT_BLUE), "Light Blue Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.YELLOW), "Yellow Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.LIME), "Lime Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.PINK), "Pink Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.GRAY), "Gray Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.LIGHT_GRAY), "Light Gray Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.CYAN), "Cyan Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.PURPLE), "Purple Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.BLUE), "Blue Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.BROWN), "Brown Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.GREEN), "Green Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.RED), "Red Parachute");
        this.item(GCItems.DYED_PARACHUTES.get(DyeColor.BLACK), "Black Parachute");

        this.item(GCItems.OXYGEN_MASK, "Oxygen Mask");
        this.item(GCItems.OXYGEN_GEAR, "Oxygen Gear");

        this.item(GCItems.SMALL_OXYGEN_TANK, "Small Oxygen Tank");
        this.item(GCItems.MEDIUM_OXYGEN_TANK, "Medium Oxygen Tank");
        this.item(GCItems.LARGE_OXYGEN_TANK, "Large Oxygen Tank");
        this.item(GCItems.INFINITE_OXYGEN_TANK, "Infinite Oxygen Tank");

        this.item(GCItems.SHIELD_CONTROLLER, "Shield Controller");
        this.item(GCItems.FREQUENCY_MODULE, "Frequency Module");

        this.item(GCItems.TIER_1_DUNGEON_KEY, "Tier 1 Dungeon Key");
        this.item(GCItems.TIER_2_DUNGEON_KEY, "Tier 2 Dungeon Key");
        this.item(GCItems.TIER_3_DUNGEON_KEY, "Tier 3 Dungeon Key");

        this.item(GCItems.THERMAL_PADDING_HELMET, "Thermal Padding Helm");
        this.item(GCItems.THERMAL_PADDING_CHESTPIECE, "Thermal Padding Chestpiece");
        this.item(GCItems.THERMAL_PADDING_LEGGINGS, "Thermal Padding Leggings");
        this.item(GCItems.THERMAL_PADDING_BOOTS, "Thermal Padding Boots");

        this.item(GCItems.ISOTHERMAL_PADDING_HELMET, "Isothermal Padding Helm");
        this.item(GCItems.ISOTHERMAL_PADDING_CHESTPIECE, "Isothermal Padding Chestpiece");
        this.item(GCItems.ISOTHERMAL_PADDING_LEGGINGS, "Isothermal Padding Leggings");
        this.item(GCItems.ISOTHERMAL_PADDING_BOOTS, "Isothermal Padding Boots");

        // VEHICLES
        this.item(GCItems.BUGGY, "Buggy");
        this.item(GCItems.ASTRO_MINER, "Astro Miner");
        this.item(GCItems.CARGO_ROCKET, "Cargo Rocket");
        this.item(GCItems.ROCKET, "Rocket");

        // ROCKET PARTS
        this.item(GCItems.NOSE_CONE, "Nose Cone");
        this.item(GCItems.HEAVY_NOSE_CONE, "Heavy Nose Cone");
        this.item(GCItems.ROCKET_FIN, "Rocket Fin");
        this.item(GCItems.HEAVY_ROCKET_FIN, "Heavy Rocket Fin");
        this.item(GCItems.ROCKET_ENGINE, "Rocket Engine");
        this.item(GCItems.HEAVY_ROCKET_ENGINE, "Heavy Rocket Engine");
        this.item(GCItems.ROCKET_BOOSTER, "Rocket Booster");
        for (var module : GCItems.ROCKET_MODULES) {
            String name = switch (module.type()) {
                case CONE -> "Nose Cone";
                case BODY -> "Body";
                case FIN -> "Fins and Landing Legs";
                case ENGINE -> "Engine";
                default -> throw new IllegalArgumentException("Unsupported rocket module " + module.type());
            };
            this.item(module, "Tier " + module.tier() + " Rocket " + name);
        }
        this.item(GCItems.ROCKET_MODULE, "Rocket Module");
        this.item(GCItems.ROCKET_SCHEMATIC, "Rocket Schematic");
        this.add(dev.galacticraft.mod.recipe.ModularRocketRecipe.TITLE, "Rocket");
        this.add("tooltip.galacticraft.rocket_module", "Assemble on the Rocket Workbench's Rocket page");
        this.add("gui.galacticraft.rocket_refit.title", "Rocket Refit");
        this.add("gui.galacticraft.rocket_refit.label", "Refit");
        this.add("gui.galacticraft.rocket_refit.insert", "Insert a rocket to remove or replace its modules.");
        this.add("gui.galacticraft.rocket_refit.clear", "Clear the assembly and upgrade wells first.");
        this.add("gui.galacticraft.rocket_refit.incomplete", "Incomplete rocket — cannot be placed on a launch pad");
        this.add("gui.galacticraft.rocket_refit.missing", "Missing: %s");
        this.add("gui.galacticraft.rocket_refit.remove", "Click to remove. Insert a matching module to swap.");
        this.add("gui.galacticraft.rocket_refit.install", "Insert a matching module to install.");
        this.add("gui.galacticraft.rocket_refit.unsupported", "This installed part has no detachable module item.");
        this.add("gui.galacticraft.rocket_refit.take", "Take the refitted rocket.");
        this.add("gui.galacticraft.rocket_refit.research", "Research required to install: %s");
        this.add(RocketWorkbench.REFIT_RESEARCH_SOURCE, "Research required to install %s. %s");
        this.add("gui.galacticraft.rocket_paint.title", "Rocket Paint");
        this.add("gui.galacticraft.rocket_paint.open", "Paint");
        this.add("gui.galacticraft.rocket_paint.whole", "Whole rocket");
        this.add("gui.galacticraft.rocket_paint.custom", "Custom RGB");
        this.add("gui.galacticraft.rocket_paint.swatches", "Swatches");
        this.add("gui.galacticraft.rocket_paint.hex", "Paint RGB color");
        this.add("gui.galacticraft.rocket_paint.hex_hint", "Enter six RGB digits, for example #426BA8. Paint is opaque.");
        this.add("gui.galacticraft.rocket_paint.back", "Back");
        this.add("gui.galacticraft.rocket_paint.original", "Original finish");
        this.add("gui.galacticraft.rocket_paint.reset_all", "Reset all");
        this.add("gui.galacticraft.rocket_paint.apply", "Apply");
        this.add("gui.galacticraft.rocket_paint.saving", "Saving...");
        this.add("gui.galacticraft.rocket_paint.saved", "Paint applied");
        this.add("gui.galacticraft.rocket_paint.changed", "Input changed; try again");
        this.add("gui.galacticraft.rocket_paint.input", "Input");
        this.add("gui.galacticraft.rocket_paint.invalid", "Use six RGB digits");
        this.add("gui.galacticraft.rocket_paint.color", "Paint: %s");
        this.add("gui.galacticraft.rocket_paint.channel.0", "Red: %s");
        this.add("gui.galacticraft.rocket_paint.channel.1", "Green: %s");
        this.add("gui.galacticraft.rocket_paint.channel.2", "Blue: %s");
        this.add("gui.galacticraft.rocket_workbench.module.cone", "Cone");
        this.add("gui.galacticraft.rocket_workbench.module.body", "Body");
        this.add("gui.galacticraft.rocket_workbench.module.fin", "Fins");
        this.add("gui.galacticraft.rocket_workbench.module.engine", "Engine");

        // BUGGY PARTS
        this.item(GCItems.BUGGY_WHEEL, "Buggy Wheel");
        this.item(GCItems.BUGGY_SEAT, "Buggy Seat");
        this.item(GCItems.BUGGY_STORAGE, "Buggy Storage");

        // SCHEMATICS
        this.item(GCItems.BASIC_ROCKET_CONE_SCHEMATIC, "Tier 1 Rocket Cone Schematic");
        this.item(GCItems.BASIC_ROCKET_BODY_SCHEMATIC, "Tier 1 Rocket Body Schematic");
        this.item(GCItems.BASIC_ROCKET_FINS_SCHEMATIC, "Tier 1 Rocket Fins Schematic");
        this.item(GCItems.BASIC_ROCKET_ENGINE_SCHEMATIC, "Tier 1 Rocket Engine Schematic");

        this.item(GCItems.TIER_2_ROCKET_SCHEMATIC, "Tier 2 Rocket Schematic");
        this.item(GCItems.CARGO_ROCKET_SCHEMATIC, "Cargo Rocket Schematic");
        this.item(GCItems.MOON_BUGGY_SCHEMATIC, "Moon Buggy Schematic");
        this.item(GCItems.TIER_3_ROCKET_SCHEMATIC, "Tier 3 Rocket Schematic");
        this.item(GCItems.ASTRO_MINER_SCHEMATIC, "Astro Miner Schematic");

        // LEGACY_MUSIC_DISCS
        this.musicDisc(GCItems.LEGACY_MUSIC_DISC_MARS, "Legacy Music Disc", "Jackson Cordes - Mars");
        this.add(JukeboxSong.LEGACY_MARS, "Jackson Cordes - Mars");
        this.musicDisc(GCItems.LEGACY_MUSIC_DISC_MIMAS, "Legacy Music Disc", "Jackson Cordes - Mimas");
        this.add(JukeboxSong.LEGACY_MIMAS, "Jackson Cordes - Mimas");
        this.musicDisc(GCItems.LEGACY_MUSIC_DISC_ORBIT, "Legacy Music Disc", "Jackson Cordes - Orbit");
        this.add(JukeboxSong.LEGACY_ORBIT, "Jackson Cordes - Orbit");
        this.musicDisc(GCItems.LEGACY_MUSIC_DISC_SPACERACE, "Legacy Music Disc", "Jackson Cordes - Space Race");
        this.add(JukeboxSong.LEGACY_SPACERACE, "Jackson Cordes - Space Race");

        // SPAWN EGGS
        this.item(GCItems.MOON_VILLAGER_SPAWN_EGG, "Moon Villager Spawn Egg");
        this.item(GCItems.EVOLVED_ZOMBIE_SPAWN_EGG, "Evolved Zombie Spawn Egg");
        this.item(GCItems.EVOLVED_CREEPER_SPAWN_EGG, "Evolved Creeper Spawn Egg");
        this.item(GCItems.EVOLVED_SKELETON_SPAWN_EGG, "Evolved Skeleton Spawn Egg");
        this.item(GCItems.EVOLVED_SPIDER_SPAWN_EGG, "Evolved Spider Spawn Egg");
        this.item(GCItems.EVOLVED_ENDERMAN_SPAWN_EGG, "Evolved Enderman Spawn Egg");
        this.item(GCItems.EVOLVED_WITCH_SPAWN_EGG, "Evolved Witch Spawn Egg");
        this.item(GCItems.EVOLVED_PILLAGER_SPAWN_EGG, "Evolved Pillager Spawn Egg");
        this.item(GCItems.EVOLVED_EVOKER_SPAWN_EGG, "Evolved Evoker Spawn Egg");
        this.item(GCItems.EVOLVED_VINDICATOR_SPAWN_EGG, "Evolved Vindicator Spawn Egg");
        this.item(GCItems.CLOUD_RAY_SPAWN_EGG, "Cloud Ray Spawn Egg");
        this.item(GCItems.DUSK_SKITTER_SPAWN_EGG, "Dusk Skitter Spawn Egg");
        this.item(GCItems.MAGMA_EEL_SPAWN_EGG, "Magma Eel Spawn Egg");
        this.item(GCItems.CALORIS_SENTINEL_SPAWN_EGG, "Caloris Sentinel Spawn Egg");
        this.item(GCItems.SLIMELING_SPAWN_EGG, "Slimeling Spawn Egg");
        this.item(GCItems.SLIMELING_INVENTORY_BAG, "Slimeling Inventory Bag");
        this.item(GCItems.STICKY_DESH_PICKAXE, "Sticky Desh Pickaxe");
        this.block(GCBlocks.RED_SLIMELING_EGG, "Red Slimeling Egg");
        this.block(GCBlocks.BLUE_SLIMELING_EGG, "Blue Slimeling Egg");
        this.block(GCBlocks.YELLOW_SLIMELING_EGG, "Yellow Slimeling Egg");
        this.block(GCBlocks.CREEPER_EGG, "Creeper Egg");
        this.block(GCBlocks.BACTERIAL_SLUDGE, "Bacterial Sludge");
        this.item(GCItems.BACTERIAL_SLUDGE_BUCKET, "Bacterial Sludge Bucket");
        this.item(GCItems.SLUDGELING_SPAWN_EGG, "Sludgeling Spawn Egg");
        this.entity(GCEntityTypes.SLUDGELING, "Sludgeling");
        this.entity(GCEntityTypes.SLIMELING, "Slimeling");
        this.add(Slimeling.NAME, "Name");
        this.add(Slimeling.UNNAMED, "Unnamed");
        this.add(Slimeling.OWNER, "Owner");
        this.add(Slimeling.KILLS, "Kills");
        this.add(Slimeling.SCALE, "Scale");
        this.add(Slimeling.DAMAGE, "Attack Damage");
        this.add(Slimeling.FOOD, "Favorite food");
        this.add(Slimeling.SITTING, "Sitting");
        this.add(Slimeling.FOLLOWING, "Following");
        this.add(Slimeling.SIT, "Sit");
        this.add(Slimeling.FOLLOW, "Follow");
        this.add(Slimeling.GROW, "Grow");
        this.add(Slimeling.BREED, "Breed");
        this.add(Slimeling.STRENGTHEN, "Strengthen");
        this.add(Slimeling.HEAL, "Heal");
        this.add(Slimeling.WRONG_PLAYER, "This isn't my Slimeling!");
        this.add(Slimeling.EGG_DESCRIPTION, "Crack it with your bare hands and it will soon hatch into a pet.");
        this.add(Slimeling.STICKY_DESH_PICKAXE_DESCRIPTION, "Can harvest Creeper Eggs");
        this.add(Slimeling.CREEPER_EGG_DESCRIPTION, "Only a Sticky Desh Pickaxe can pry it loose. Something stirs inside...");
        this.item(GCItems.STATIC_JELLY_SPAWN_EGG, "Static Jelly Spawn Egg");
        this.item(GCItems.SALVAGE_DRONE_SPAWN_EGG, "Salvage Drone Spawn Egg");
        this.item(GCItems.STORMHEART_LEVIATHAN_SPAWN_EGG, "Stormheart Leviathan Spawn Egg");
        this.item(GCItems.CURIOSITY_ROVER_SPAWN_EGG, "Curiosity Rover Spawn Egg");
        this.item(GCItems.GAZER_SPAWN_EGG, "Gazer Spawn Egg");
        this.item(GCItems.RUMBLER_SPAWN_EGG, "Rumbler Spawn Egg");
        this.item(GCItems.COMET_CUBE_SPAWN_EGG, "Comet Cube Spawn Egg");
        this.item(GCItems.OLI_GRUB_SPAWN_EGG, "Oli Grub Spawn Egg");
        this.item(GCItems.GREY_SPAWN_EGG, "Grey Spawn Egg");
        this.item(GCItems.ARCH_GREY_SPAWN_EGG, "Arch Grey Spawn Egg");
    }

    protected void generateItemTagTranslations() {
        this.tag(GCItemTags.WRENCHES, "Wrenches");
        this.tag(GCItemTags.CUTS_CHEESE, "Cuts Cheese");

        this.tag(GCItemTags.THERMAL_HEAD, "Thermal Padding Helmets");
        this.tag(GCItemTags.THERMAL_CHEST, "Thermal Padding Chestpieces");
        this.tag(GCItemTags.THERMAL_PANTS, "Thermal Padding Pants");
        this.tag(GCItemTags.THERMAL_BOOTS, "Thermal Padding Boots");
        this.tag(GCItemTags.OXYGEN_MASKS, "Oxygen Masks");
        this.tag(GCItemTags.OXYGEN_GEAR, "Oxygen Gear");
        this.tag(GCItemTags.OXYGEN_TANKS, "Oxygen Tanks");
        this.tag(GCItemTags.ACCESSORIES, "Galacticraft Accessories");
        this.tag(GCItemTags.PARACHUTES, "Parachutes");
        this.tag(GCItemTags.FREQUENCY_MODULES, "Frequency Modules");
        this.tag(GCItemTags.SHIELD_CONTROLLERS, "Shield Controllers");

        this.tag(GCItemTags.ACID_RESISTANT, "Sulfuric Acid Resistant Items");

        this.tag(GCItemTags.GLASS_FLUID_PIPES, "Glass Fluid Pipes");
        this.tag(GCItemTags.STAINED_GLASS_FLUID_PIPES, "Stained Glass Fluid Pipes");

        this.tag(GCItemTags.FLAGS, "Flags");

        this.tag(GCItemTags.BATTERIES, "Batteries");

        this.tag(GCItemTags.SILICONS, "Silicon");
        this.tag(GCItemTags.OLIVINE_SHARDS, "Olivine Shards");
        this.tag(GCItemTags.LUNAR_SAPPHIRES, "Lunar Sapphires");

        this.tag(GCItemTags.ALUMINUM_ORES, "Aluminum Ores");
        this.tag(GCItemTags.CHEESE_ORES, "Cheese Ores");
        this.tag(GCItemTags.DESH_ORES, "Desh Ores");
        this.tag(GCItemTags.LEAD_ORES, "Lead Ores");
        this.tag(GCItemTags.LUNAR_SAPPHIRE_ORES, "Lunar Sapphire Ores");
        this.tag(GCItemTags.METEORIC_IRON_ORES, "Meteoric Iron Ores");
        this.tag(GCItemTags.OLIVINE_ORES, "Olivine Ores");
        this.tag(GCItemTags.SILICON_ORES, "Silicon Ores");
        this.tag(GCItemTags.SOLAR_ORES, "Solar Dust Ores");
        this.tag(GCItemTags.TIN_ORES, "Tin Ores");
        this.tag(GCItemTags.TITANIUM_ORES, "Titanium Ores");

        this.tag(GCItemTags.ALUMINUM_BLOCKS, "Aluminum Blocks");
        this.tag(GCItemTags.DESH_BLOCKS, "Desh Blocks");
        this.tag(GCItemTags.LEAD_BLOCKS, "Lead Blocks");
        this.tag(GCItemTags.METEORIC_IRON_BLOCKS, "Meteoric Iron Blocks");
        this.tag(GCItemTags.TIN_BLOCKS, "Tin Blocks");
        this.tag(GCItemTags.TITANIUM_BLOCKS, "Titanium Blocks");

        this.tag(GCItemTags.SILICON_BLOCKS, "Silicon Blocks");
        this.tag(GCItemTags.CHEESE_BLOCKS, "Cheese Blocks");
        this.tag(GCItemTags.LUNAR_SAPPHIRE_BLOCKS, "Lunar Sapphire Blocks");
        this.tag(GCItemTags.OLIVINE_BLOCKS, "Olivine Blocks");

        this.tag(GCItemTags.RAW_ALUMINUM_BLOCKS, "Raw Aluminum Blocks");
        this.tag(GCItemTags.RAW_DESH_BLOCKS, "Raw Desh Blocks");
        this.tag(GCItemTags.RAW_LEAD_BLOCKS, "Raw Lead Blocks");
        this.tag(GCItemTags.RAW_METEORIC_IRON_BLOCKS, "Raw Meteoric Iron Blocks");
        this.tag(GCItemTags.RAW_TIN_BLOCKS, "Raw Tin Blocks");
        this.tag(GCItemTags.RAW_TITANIUM_BLOCKS, "Raw Titanium Blocks");

        this.tag(GCItemTags.ALUMINUM_INGOTS, "Aluminum Ingots");
        this.tag(GCItemTags.BRONZE_INGOTS, "Bronze Ingots");
        this.tag(GCItemTags.DESH_INGOTS, "Desh Ingots");
        this.tag(GCItemTags.LEAD_INGOTS, "Lead Ingots");
        this.tag(GCItemTags.METEORIC_IRON_INGOTS, "Meteoric Iron Ingots");
        this.tag(GCItemTags.STEEL_INGOTS, "Steel Ingots");
        this.tag(GCItemTags.TIN_INGOTS, "Tin Ingots");
        this.tag(GCItemTags.TITANIUM_INGOTS, "Titanium Ingots");

        this.tag(GCItemTags.ALUMINUM_RAW_MATERIALS, "Raw Aluminum");
        this.tag(GCItemTags.DESH_RAW_MATERIALS, "Raw Desh");
        this.tag(GCItemTags.LEAD_RAW_MATERIALS, "Raw Lead");
        this.tag(GCItemTags.METEORIC_IRON_RAW_MATERIALS, "Raw Meteoric Iron");
        this.tag(GCItemTags.TIN_RAW_MATERIALS, "Raw Tin");
        this.tag(GCItemTags.TITANIUM_RAW_MATERIALS, "Raw Titanium");

        this.tag(GCItemTags.ALUMINUM_NUGGETS, "Aluminum Nuggets");
        this.tag(GCItemTags.DESH_NUGGETS, "Desh Nuggets");
        this.tag(GCItemTags.LEAD_NUGGETS, "Lead Nuggets");
        this.tag(GCItemTags.METEORIC_IRON_NUGGETS, "Meteoric Iron Nuggets");
        this.tag(GCItemTags.TIN_NUGGETS, "Tin Nuggets");
        this.tag(GCItemTags.TITANIUM_NUGGETS, "Titanium Nuggets");

        this.tag(GCItemTags.PLATES, "Metal Plates");
        this.tag(GCItemTags.ALUMINUM_PLATES, "Compressed Aluminum");
        this.tag(GCItemTags.BRONZE_PLATES, "Compressed Bronze");
        this.tag(GCItemTags.COPPER_PLATES, "Compressed Copper");
        this.tag(GCItemTags.DESH_PLATES, "Compressed Desh");
        this.tag(GCItemTags.IRON_PLATES, "Compressed Iron");
        this.tag(GCItemTags.METEORIC_IRON_PLATES, "Compressed Meteoric Iron");
        this.tag(GCItemTags.STEEL_PLATES, "Compressed Steel");
        this.tag(GCItemTags.TIN_PLATES, "Compressed Tin");
        this.tag(GCItemTags.TITANIUM_PLATES, "Compressed Titanium");
        this.tag(GCItemTags.HEAVY_DUTY_PLATES, "Heavy Duty Plates");
        this.tag(GCItemTags.TIER_1_HEAVY_DUTY_PLATES, "Tier 1 Heavy Duty Plates");
        this.tag(GCItemTags.TIER_2_HEAVY_DUTY_PLATES, "Tier 2 Heavy Duty Plates");
        this.tag(GCItemTags.TIER_3_HEAVY_DUTY_PLATES, "Tier 3 Heavy Duty Plates");

        this.tag(GCItemTags.DESH_RODS, "Desh Rods");
        this.tag(GCItemTags.STEEL_RODS, "Steel Rods");

        this.tag(GCItemTags.CANISTERS, "Canisters");
        this.tag(GCItemTags.COPPER_CANISTERS, "Copper Canisters");
        this.tag(GCItemTags.TIN_CANISTERS, "Tin Canisters");

        this.tag(GCItemTags.SOLAR_DUSTS, "Solar Dusts");

        this.tag(GCItemTags.CHEESE_FOODS, "Cheese Foods");
        this.tag(GCItemTags.CANNED_FOODS, "Canned Foods");
        this.tag(GCItemTags.UNCANNABLE_FOODS, "Uncannable Foods");

        this.tag(GCItemTags.BURGER_BUN_SEEDS, "Burger Bun Seeds");

        this.tag(GCItemTags.ROCKET_STORAGE_UPGRADE_ITEMS, "Rocket Storage Upgrade Items");

        this.tag(GCItemTags.EVOLVED_CREEPER_DROP_MUSIC_DISCS, "Evolved Creeper Music Disc Drops");

        this.tag(GCItemTags.SLABS, "Galacticraft Slabs");
        this.tag(GCItemTags.STAIRS, "Galacticraft Stairs");
        this.tag(GCItemTags.WALLS, "Galacticraft Walls");

        this.tag(GCItemTags.MOON_COBBLESTONES, "Moon Cobblestones");
        this.tag(GCItemTags.LUNASLATE_COBBLESTONES, "Lunaslate Cobblestones");
        this.tag(GCItemTags.MARS_COBBLESTONES, "Mars Cobblestones");

        this.tag(GCItemTags.ASTEROID_ROCKS, "Asteroid Rocks");

        this.tag(GCItemTags.DECORATION_BLOCKS, "Decoration Blocks");
        this.tag(GCItemTags.ALUMINUM_DECORATION_BLOCKS, "Aluminum Decoration Blocks");
        this.tag(GCItemTags.BRONZE_DECORATION_BLOCKS, "Bronze Decoration Blocks");
        this.tag(GCItemTags.COPPER_DECORATION_BLOCKS, "Copper Decoration Blocks");
        this.tag(GCItemTags.DARK_DECORATION_BLOCKS, "Dark Decoration Blocks");
        this.tag(GCItemTags.IRON_DECORATION_BLOCKS, "Iron Decoration Blocks");
        this.tag(GCItemTags.METEORIC_IRON_DECORATION_BLOCKS, "Meteoric Iron Decoration Blocks");
        this.tag(GCItemTags.STEEL_DECORATION_BLOCKS, "Steel Decoration Blocks");
        this.tag(GCItemTags.TIN_DECORATION_BLOCKS, "Tin Decoration Blocks");
        this.tag(GCItemTags.TITANIUM_DECORATION_BLOCKS, "Titanium Decoration Blocks");

        this.tag(GCItemTags.OIL_BUCKETS, "Oil Buckets");
        this.tag(GCItemTags.FUEL_BUCKETS, "Fuel Buckets");
        this.tag(GCItemTags.SULFURIC_ACID_BUCKETS, "Sulfuric Acid Buckets");
    }

    protected void generateFluidTagTranslations() {
        this.tag(GCFluidTags.OIL, "Galacticraft Oil");
        this.tag(GCFluidTags.OIL_COMMON, "Oil");
        this.tag(GCFluidTags.FUEL, "Galacticraft Fuel");
        this.tag(GCFluidTags.FUEL_COMMON, "Fuel");
        this.tag(GCFluidTags.SULFURIC_ACID, "Galacticraft Sulfuric Acid");
        this.tag(GCFluidTags.SULFURIC_ACID_COMMON, "Sulfuric Acid");
        this.tag(GCFluidTags.BACTERIAL_SLUDGE, "Galacticraft Bacterial Sludge");
        this.tag(GCFluidTags.LIQUID_OXYGEN, "Liquid Oxygen");
        this.tag(GCFluidTags.OXYGEN, "Oxygen");
        this.tag(GCFluidTags.NON_BREATHABLE, "Non-Breathable Fluids");
    }

    protected void generateGasTranslations() {
        this.add(Gas.GAS, "Gas");
        this.add(Gas.ARGON, "Argon");
        this.add(Gas.CARBON_DIOXIDE, "Carbon Dioxide");
        this.add(Gas.CARBON_MONOXIDE, "Carbon Monoxide");
        this.add(Gas.HELIUM, "Helium");
        this.add(Gas.HYDROGEN, "Hydrogen");
        this.add(Gas.HYDROGEN_DEUTERIUM_OXIDE, "Hydrogen Deuterium Oxide");
        this.add(Gas.IODINE, "Iodine");
        this.add(Gas.KRYPTON, "Krypton");
        this.add(Gas.METHANE, "Methane");
        this.add(Gas.METHANE_FLUID, "Methane");
        this.add(Gas.NEON, "Neon");
        this.add(Gas.NITRIC_OXIDE, "Nitric Oxide");
        this.add(Gas.NITROGEN, "Nitrogen");
        this.add(Gas.NITROGEN_DIOXIDE, "Nitrogen Dioxide");
        this.add(Gas.NITROUS_OXIDE, "Nitrous Oxide");
        this.add(Gas.OXYGEN, "Oxygen");
        this.add(Gas.OZONE, "Ozone");
        this.add(Gas.WATER_VAPOR, "Water Vapor");
        this.add(Gas.XENON, "Xenon");
    }

    protected void generateEntityTranslations() {
        this.entity(GCEntityTypes.ARCH_GREY, "Arch Grey");
        this.entity(GCEntityTypes.BUBBLE, "Bubble");
        this.entity(GCEntityTypes.BUGGY, "Buggy");
        this.entity(GCEntityTypes.ASTRO_MINER, "Astro Miner");
        this.entity(GCEntityTypes.CARGO_ROCKET, "Cargo Rocket");
        this.entity(GCEntityTypes.COMET_CUBE, "Comet Cube");
        this.entity(GCEntityTypes.EVOLVED_CREEPER, "Evolved Creeper");
        this.entity(GCEntityTypes.EVOLVED_ENDERMAN, "Evolved Enderman");
        this.entity(GCEntityTypes.EVOLVED_EVOKER, "Evolved Evoker");
        this.entity(GCEntityTypes.EVOLVED_PILLAGER, "Evolved Pillager");
        this.entity(GCEntityTypes.EVOLVED_SKELETON, "Evolved Skeleton");
        this.entity(GCEntityTypes.SKELETON_BOSS, "Evolved Skeleton Boss");
        this.entity(GCEntityTypes.CREEPER_BOSS, "Evolved Creeper Boss");
        this.entity(GCEntityTypes.SPIDER_BOSS, "Evolved Spider Queen");
        this.entity(GCEntityTypes.SPIDER_EGG, "Spider Brood Egg");
        this.entity(GCEntityTypes.SPIDERLING, "Spiderling");
        this.entity(GCEntityTypes.EVOLVED_SPIDER, "Evolved Spider");
        this.entity(GCEntityTypes.EVOLVED_VINDICATOR, "Evolved Vindicator");
        this.entity(GCEntityTypes.EVOLVED_WITCH, "Evolved Witch");
        this.entity(GCEntityTypes.EVOLVED_ZOMBIE, "Evolved Zombie");
        this.entity(GCEntityTypes.LUNAR_BURROWER, "Lunar Burrower");
        this.entity(GCEntityTypes.BURROWER_BODY, "Lunar Burrower");
        this.item(GCItems.LUNAR_BURROWER_SPAWN_EGG, "Lunar Burrower Spawn Egg");
        this.add("entity.galacticraft.lunar_burrower.escape", "Sneak to escape! An ally can interrupt the swallow.");
        this.entity(GCEntityTypes.CLOUD_RAY, "Cloud Ray");
        this.entity(GCEntityTypes.DUSK_SKITTER, "Dusk Skitter");
        this.entity(GCEntityTypes.MAGMA_EEL, "Magma Eel");
        this.entity(GCEntityTypes.CALORIS_SENTINEL, "Caloris Sentinel");
        this.entity(GCEntityTypes.STATIC_JELLY, "Static Jelly");
        this.entity(GCEntityTypes.SALVAGE_DRONE, "Salvage Drone");
        this.entity(GCEntityTypes.STORMHEART_LEVIATHAN, "Stormheart Leviathan");
        this.entity(GCEntityTypes.CURIOSITY_ROVER, "Curiosity Rover");
        this.entity(GCEntityTypes.GAZER, "Gazer");
        this.entity(GCEntityTypes.GREY, "Grey");
        this.entity(GCEntityTypes.LANDER, "Lander");
        this.entity(GCEntityTypes.LANDING_BALLOONS, "Landing Balloons");
        this.entity(GCEntityTypes.ENTRY_POD, "Asteroid Entry Pod");
        this.entity(GCEntityTypes.VENUS_ENTRY_POD, "Venus Entry Pod");
        this.entity(GCEntityTypes.MOON_VILLAGER, "Moon Villager");
        this.add(GCEntityTypes.MOON_VILLAGER.getDescriptionId() + ".none", "Moon Villager");
        this.entity(GCEntityTypes.OLI_GRUB, "Oli Grub");
        this.entity(GCEntityTypes.LAVA_BOMB, "Lava Bomb");
        this.entity(GCEntityTypes.PARACHEST, "Parachest");
        this.entity(GCEntityTypes.ROCKET, "Rocket");
        this.entity(GCEntityTypes.RUMBLER, "Rumbler");
        this.entity(GCEntityTypes.THROWABLE_METEOR_CHUNK, "Meteor Chunk");
    }

    protected void generateBannerPatternTranslations() {
        for (DyeColor color : DyeColor.values()) {
            String normalized = TranslationProvider.normalizeName(color.getName());
            this.add(BannerPattern.ROCKET + "." + color.getName(), normalized + " Rocket");
            this.add(BannerPattern.ROCKET_INVERTED + "." + color.getName(), normalized + " Rocket Inverted");
            this.add(BannerPattern.ROCKET_SINISTER + "." + color.getName(), normalized + " Rocket Sinister");
            this.add(BannerPattern.ROCKET_SINISTER_INVERTED + "." + color.getName(), normalized + " Rocket Sinister Inverted");

            this.add(BannerPattern.CREEPER_SIDEWAYS + "." + color.getName(), normalized + " Sideways Creeper Charge");
            this.add(BannerPattern.FLOW_SIDEWAYS + "." + color.getName(), normalized + " Sideways Flow");
            this.add(BannerPattern.FLOWER_SIDEWAYS + "." + color.getName(), normalized + " Sideways Flower");
            this.add(BannerPattern.GLOBE_SIDEWAYS + "." + color.getName(), normalized + " Sideways Globe");
            this.add(BannerPattern.GUSTER_SIDEWAYS + "." + color.getName(), normalized + " Sideways Guster");
            this.add(BannerPattern.MOJANG_SIDEWAYS + "." + color.getName(), normalized + " Sideways Thing");
            this.add(BannerPattern.PIGLIN_SIDEWAYS + "." + color.getName(), normalized + " Sideways Snout");
            this.add(BannerPattern.SKULL_SIDEWAYS + "." + color.getName(), normalized + " Sideways Skull Charge");
        }
    }

    protected void generateCelestialBodyTranslations() {
        this.add(Galaxy.MILKY_WAY, "Milky Way");
        this.add(Galaxy.MILKY_WAY_DESCRIPTION, "");
        this.add(CelestialBody.SOL, "Sol");
        this.add(CelestialBody.SOL_DESC, "");
        this.add(CelestialBody.ASTEROID, "Asteroids");
        this.add(CelestialBody.ASTEROID_DESC, "");
        this.add(CelestialBody.EARTH, "Earth");
        this.add(CelestialBody.EARTH_DESC, "The Overworld");
        this.add(CelestialBody.JUPITER, "Jupiter");
        this.add(CelestialBody.JUPITER_DESC, "");
        this.add(CelestialBody.MARS, "Mars");
        this.add(CelestialBody.MARS_DESC, "");
        this.add(CelestialBody.MERCURY, "Mercury");
        this.add(CelestialBody.MERCURY_DESC, "The scorched, cratered world closest to the Sun. Airless and battered by solar flares, its days sear and its nights freeze. Bring Isothermal Padding.");
        this.add(CelestialBody.MOON, "Moon");
        this.add(CelestialBody.MOON_DESC, "");
        this.add(CelestialBody.NEPTUNE, "Neptune");
        this.add(CelestialBody.NEPTUNE_DESC, "");
        this.add(CelestialBody.SATURN, "Saturn");
        this.add(CelestialBody.SATURN_DESC, "");
        this.add(CelestialBody.URANUS, "Uranus");
        this.add(CelestialBody.URANUS_DESC, "");
        this.add(CelestialBody.VENUS, "Venus");
        this.add(CelestialBody.VENUS_DESC, "");
        this.add(CelestialBody.SATELLITE, "Satellite");
        this.add(CelestialBody.SATELLITES, "Satellites");
        this.add(CelestialBody.SATELLITE_DESC, "");
    }

    protected void generateBiomeTranslations() {
        this.add(GCBiomes.Moon.BASALTIC_MARE, "Basaltic Mare");
        this.add(GCBiomes.Moon.COMET_TUNDRA, "Comet Tundra");
        this.add(GCBiomes.Moon.LUNAR_HIGHLANDS, "Lunar Highlands");
        this.add(GCBiomes.Moon.LUNAR_LOWLANDS, "Lunar Lowlands");
        this.add(GCBiomes.Moon.OLIVINE_SPIKES, "Olivine Spikes");
        this.add(GCBiomes.Moon.RAY_CRATER_FIELD, "Ray Crater Field");
        this.add(GCBiomes.Moon.CHEESE_GROVE, "Cheese Grove");
        this.add(GCBiomes.SPACE, "Space");
        this.add(GCBiomes.Venus.VENUS_VOLCANIC_PLAINS, "Venus Volcanic Plains");
        this.add(GCBiomes.Venus.VENUS_HIGHLANDS, "Venus Highlands");
        this.add(GCBiomes.Venus.VENUS_LAVA_CHANNELS, "Venus Lava Channels");
        this.add(GCBiomes.Venus.VENUS_SHIELD_VOLCANO, "Venus Shield Volcano");
        this.add(GCBiomes.Venus.VENUS_CALDERA, "Venus Caldera");
        this.add(GCBiomes.Mercury.MERCURY_COLD_TRAP, "Mercury Cold Trap");
        this.add(GCBiomes.Mercury.MERCURY_CALORIS_BASIN, "Caloris Basin");
        this.add(GCBiomes.Mercury.MERCURY_CHAOTIC_TERRAIN, "Mercury Chaotic Terrain");
        this.add(GCBiomes.Venus.VENUS_SULFUR_FLATS, "Venus Sulfur Flats");
        this.add(GCBiomes.Venus.VENUS_LAVA_SEA, "Venus Lava Sea");
    }

    protected void generateChatTranslations() {
        this.add(Chat.BED_FAIL, "Uh oh, what if the oxygen runs out when I am asleep? I'll need a Cryogenic Chamber to sleep in space!");
        this.add(Chat.CHAMBER_HOT, "The chamber is way too hot right now! It needs %s seconds to cool down before I sleep again.");
        this.add(Chat.CHAMBER_OBSTRUCTED, "This cryogenic chamber is obstructed");
        this.add(Chat.CHAMBER_OCCUPIED, "This cryogenic chamber is occupied");
        this.add(Chat.CHAMBER_TOO_FAR_AWAY, "You may not rest now; the cryogenic chamber is too far away");
        this.add(Chat.ROCKET_WARNING, "Press again to launch.");

        this.add(Chat.CANNOT_EAT_IN_NO_ATMOSPHERE, "You can't eat that while holding your breath.");
        this.add(Chat.CANNOT_EAT_WITH_MASK, "You can't eat that while wearing a mask.");
        this.add(Chat.CANNOT_FEED_IN_NO_ATMOSPHERE, "You can't feed a pet that is holding its breath.");
        this.add(Chat.CANNOT_FEED_WITH_MASK, "You can't feed that to your pet while it is wearing a mask.");

        this.add(RegistryDebug.DUMP, "Dumped: %s");
        this.add(RegistryDebug.ID, "%s - %s: %s");

        this.add(SetOxygen.SUCCESS_MULTIPLE, "Set oxygen at blocks");
        this.add(SetOxygen.SUCCESS_SINGLE, "Set oxygen at block");
        this.add(SetOxygen.OXYGEN_EXISTS, "Oxygen exists at block");
        this.add(SetOxygen.NO_OXYGEN_EXISTS, "No oxygen at block");
        this.add(SetOxygen.FULL_OXYGEN, "Area is filled with oxygen");
        this.add(SetOxygen.PARTIAL_OXYGEN, "Area partially contains oxygen");
        this.add(SetOxygen.EMPTY_OXYGEN, "Area contains no oxygen");

        this.add(DimensionTp.SUCCESS_MULTIPLE, "Teleported %s entities to %s");
        this.add(DimensionTp.SUCCESS_SINGLE, "Teleported to %s");
        this.add(DimensionTp.INVALID_PACKET, "Invalid planet teleport packet received.");

        this.add(GcHouston.IN_OTHER_DIMENSION, "We cannot locate your signal! Are you sure you're in space?");
        this.add(GcHouston.CONFIRMATION, "Er, Houston, we have a problem... (Run this command again to confirm teleport)");
        this.add(GcHouston.IN_OVERWORLD, "I don't need to be rescued!");
        this.add(GcHouston.SUCCESS, "You have been rescued. Better luck next time...");

        this.deathBy(GCDamageTypes.CRASH_LANDING, "%s came in too hot");
        this.deathBy(GCDamageTypes.METEOR_STRIKE, "%s was struck by a meteor",
                "%s was struck by a meteor hurled by %s");
        this.deathBy(GCDamageTypes.OIL_BOOM, "%s tried to put out fire with a very flammable material",
                "%s tried to put out fire with a very flammable material while trying to escape %s");
        this.deathBy(GCDamageTypes.SUFFOCATION, "%s died from lack of oxygen",
                "%s ran out of oxygen while trying to escape %s");
        this.deathBy(GCDamageTypes.SULFURIC_ACID, "%s was dissolved by sulfuric acid",
                "%s was dissolved by sulfuric acid while trying to escape %s");
        this.deathBy(GCDamageTypes.VINE_POISON, "%s succumbed to the poison of some vines",
                "%s succumbed to the poison of some vines while trying to escape %s");
        this.deathBy(GCDamageTypes.COLD, "%s froze to death",
                "%s froze to death while trying to escape %s");
        this.deathBy(GCDamageTypes.HEAT, "%s burned up",
                "%s burned up while trying to escape %s");
        this.deathBy(GCDamageTypes.DUST_STORM, "%s was lost in a Martian dust storm",
                "%s was lost in a Martian dust storm while trying to escape %s");
        this.deathBy(GCDamageTypes.SOLAR_FLARE, "%s was seared by a solar flare",
                "%s was seared by a solar flare while trying to escape %s");

        this.add(Boss.SKELETON_BOSS_DESPAWN, "Boss despawned, don't leave the boss room while fighting! Re-enter room to respawn boss.");
        this.add(TreasureChest.LOCKED, "This chest is locked. You need a Tier %s Dungeon Key.");

        this.add(RocketWorkbench.MISSING_RESEARCH, "You have not researched:");
        this.add(RocketWorkbench.MISSING_RESEARCH_HINT, "To unlock:");
        this.add(RocketWorkbench.MISSING_RESEARCH_UNKNOWN, "Earn the advancement or spend the schematic that grants it");
        this.add(RocketWorkbench.UNLOCK_BY_ADVANCEMENT, "Earn the advancement \"%s\" (%s)");
        this.add(RocketWorkbench.UNLOCK_BY_SCHEMATIC, "Spend a %s on the Add New Schematic page");
        this.add(RocketWorkbench.PAGE_ADD_SCHEMATIC, "Add New Schematic");
        this.add(RocketWorkbench.PAGE_BUGGY, "Moon Buggy");
        this.add(RocketWorkbench.PAGE_CARGO_ROCKET, "Cargo Rocket");
        this.add(RocketWorkbench.PAGE_ASTRO_MINER, "Astro Miner");
        this.add(RocketWorkbench.BUTTON_BACK, "Back");
        this.add(RocketWorkbench.BUTTON_NEXT, "Next");
        this.add(RocketWorkbench.BUTTON_UNLOCK, "Unlock Schematic");
        this.add(RocketWorkbench.SCHEMATIC_SLOT_HINT, "Place a schematic here and press Unlock Schematic to add its page to this workbench.");
        this.add(RocketWorkbench.SCHEMATIC_ALREADY_UNLOCKED, "You have already unlocked this schematic.");
    }

    protected void generateRocketPartTranslations() {
        this.rocketPart(GCRocketParts.TIER_1_BODY, "Tier 1 Body");
        this.rocketPart(GCRocketParts.ADVANCED_CONE, "Advanced Cone");
        this.rocketPart(GCRocketParts.SLOPED_CONE, "Sloped Cone");
        this.rocketPart(GCRocketParts.TIER_1_CONE, "Tier 1 Cone");
        this.rocketPart(GCRocketParts.TIER_1_ENGINE, "Tier 1 Engine");
        this.rocketPart(GCRocketParts.TIER_1_FIN, "Tier 1 Fins");
        this.rocketPart(GCRocketParts.STORAGE_UPGRADE, "Storage Upgrade");
        this.rocketPart(GCRocketParts.EXPLOSIVE_UPGRADE, "Explosive Upgrade");
        this.rocketPart(GCRocketParts.TIER_2_CONE, "Tier 2 Cone");
        this.rocketPart(GCRocketParts.TIER_2_BODY, "Tier 2 Body");
        this.rocketPart(GCRocketParts.TIER_2_FIN, "Tier 2 Fins");
        this.rocketPart(GCRocketParts.TIER_2_ENGINE, "Tier 2 Engine");
        this.rocketPart(GCRocketParts.TIER_3_CONE, "Tier 3 Cone");
        this.rocketPart(GCRocketParts.TIER_3_BODY, "Tier 3 Body");
        this.rocketPart(GCRocketParts.TIER_3_FIN, "Tier 3 Fins");
        this.rocketPart(GCRocketParts.TIER_3_ENGINE, "Tier 3 Engine");
        this.rocketPart(GCRocketParts.TIER_1_BOOSTER, "Tier 1 Booster");
        this.rocketPart(GCRocketParts.TIER_2_BOOSTER, "Tier 2 Booster");
        this.rocketPart(GCRocketParts.TIER_3_BOOSTER, "Tier 3 Booster");
    }

    protected void generateSmithingTranslations() {
        this.add(Misc.UPGRADE_TITANIUM_ADDITIONS_SLOT_DESCRIPTON, "Add Compressed Titanium");
        this.add(Misc.UPGRADE_TITANIUM_APPLIES_TO, "Desh Equipment");
        this.add(Misc.UPGRADE_TITANIUM_BASE_SLOT_DESCRIPTION, "Add desh armor, weapon, or tool");
        this.add(Misc.UPGRADE_TITANIUM_DESCRIPTION, "Titanium Upgrade");
        this.add(Misc.UPGRADE_TITANIUM_INGREDIENTS, "Compressed Titanium");
    }

    protected void generateSubtitleTranslations() {
        this.add(Subtitles.AIRLOCK_CLOSE, "Airlock closes");
        this.add(Subtitles.AIRLOCK_OPEN, "Airlock opens");
        this.add(Subtitles.AMBIENT_SCARYSCAPE, "Eerie noise");
        this.add(Subtitles.AMBIENT_SINGLE_DRIP, "Liquid drips");
        this.add(Subtitles.ASTROMINER, "Astrominer flies");
        this.add(Subtitles.CHEST_UNLOCK, "Chest unlocks");
        this.add(Subtitles.CIRCUIT_SCRITCH, "Circuit Fabricator scritches");
        this.add(Subtitles.MACHINE_BUZZ, "Machine buzzes");
        this.add(Subtitles.MACHINE_WHIR, "Machine whirs");
        this.add(Subtitles.METEOR_THROW, "Meteor Chunk flies");
        this.add(Subtitles.OXYGEN_FAN, "Oxygen Fan hums");
        this.add(Subtitles.GAS_RELEASE, "Gas hisses out");
        this.add(Subtitles.PARACHUTE, "Parachute opens");
        this.add(Subtitles.ROCKET_IGNITE, "Rocket ignites");
        this.add(Subtitles.SKELETON_BOSS_DEATH, "Evolved Skeleton Boss dies");
        this.add(Subtitles.SKELETON_BOSS_LAUGH, "Evolved Skeleton Boss laughs");
        this.add(Subtitles.SKELETON_BOSS_OOH, "Ooh");
        this.add(Subtitles.SKELETON_BOSS_OUCH, "Ouch");
        this.add(Subtitles.SLIMELING_DEATH, "Slimeling dies");
    }

    protected void generateTooltipTranslations() {
        // Block Descriptions
        this.blockDesc(GCBlocks.ADVANCED_SOLAR_PANEL, "A more efficient solar panel that rotates to face the sun.");
        this.blockDesc(GCBlocks.BASIC_SOLAR_PANEL, "Converts energy from the sun into electricity. Most effective at noon.");
        this.blockDesc(GCBlocks.CANNON, "Uses tracking data from radars within 64 blocks to automatically intercept meteors within 256 blocks.");
        this.blockDesc(GCBlocks.CIRCUIT_FABRICATOR, "Fabricates the silicon wafers needed for more advanced machines.");
        this.blockDesc(GCBlocks.COAL_GENERATOR, "Burns coal and charcoal to generate electricity.");
        this.blockDesc(GCBlocks.COMPRESSOR, "Compresses ingots to create stronger materials. Requires furnace fuel to run.");
        this.blockDesc(GCBlocks.ELECTRIC_COMPRESSOR, "Compresses ingots to create stronger materials.");
        this.blockDesc(GCBlocks.ELECTRIC_FURNACE, "Uses electricity instead of fuel to smelt items.");
        this.blockDesc(GCBlocks.ELECTRIC_ARC_FURNACE, "A faster, electric blast furnace for smelting ores.");
        this.blockDesc(GCBlocks.ENERGY_STORAGE_MODULE, "Stores a large amount of energy.");
        this.blockDesc(GCBlocks.ENERGY_STORAGE_CLUSTER, "Stores an enormous amount of energy.");
        this.blockDesc(GCBlocks.OXYGEN_DETECTOR, "Emits a redstone signal when in a sealed, oxygenated area.");
        this.blockDesc(GCBlocks.FOOD_CANNER, "Compresses several food items into a single can. Canned foods can be eaten while wearing an oxygen mask.");
        this.blockDesc(GCBlocks.FUEL_LOADER, "Loads fuel into a rocket placed on an adjacent launch pad.");
        this.blockDesc(GCBlocks.CARGO_LOADER, "Pushes items from its buffer into an adjacent container or docked cargo rocket.");
        this.blockDesc(GCBlocks.LAUNCH_CONTROLLER, "Place beside a rocket launch pad. Links unique frequencies, schedules launches and can keep the pad after takeoff. Requires power; configured controllers keep nearby chunks loaded.");
        this.blockDesc(GCBlocks.CARGO_UNLOADER, "Pulls items from an adjacent container or docked cargo rocket into its buffer.");
        this.blockDesc(GCBlocks.FLUID_TANK, "Stores a large amount of any single fluid and connects to fluid pipes.");
        this.blockDesc(GCBlocks.PAINTER, "Recolors dyeable blocks such as glass, terracotta, and concrete using a dye.");
        this.blockDesc(GCBlocks.DECONSTRUCTOR, "Reverse-engineers compressed metals back into their base ingots.");
        this.blockDesc(GCBlocks.GLOWSTONE_LANTERN, "Provides light, even in areas without oxygen.");
        this.blockDesc(GCBlocks.GLOWSTONE_TORCH, "Provides light, even in areas without oxygen.");
        this.blockDesc(GCBlocks.MOON_CHEESE_WHEEL, "Can be placed and eaten like a cake. Made with all-natural Moon cheese.");
        this.blockDesc(GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR, "Creates a breathable bubble of oxygen in a small area.");
        this.blockDesc(GCBlocks.TERRAFORMER, "Used to add greenery to distant planets, adding grass, trees, and water when supplied with the correct materials.");
        this.blockDesc(GCBlocks.OXYGEN_COLLECTOR, "Collects oxygen from nearby crops and trees.");
        this.blockDesc(GCBlocks.OXYGEN_COMPRESSOR, "Fills or drains oxygen tanks by switching between compressor and decompressor modes.");
        this.blockDesc(GCBlocks.OXYGEN_SEALER, "Fills an airtight room with oxygen to make it breathable.");
        this.blockDesc(GCBlocks.OXYGEN_STORAGE_MODULE, "Stores a large amount of oxygen.");
        this.blockDesc(GCBlocks.PARACHEST, "Falls from the sky when you travel to certain planets, carrying your rocket, fuel, and cargo.");
        this.blockDesc(GCBlocks.RADAR, "Detects inbound meteors up to 1,024 blocks away. Nearby radars improve tracking accuracy and share targets with cannons.");
        this.blockDesc(GCBlocks.REFINERY, "Refines crude oil into fuel used by rockets and vehicles.");

        this.add(Tooltip.CREATIVE_ONLY, "Creative Only");
        this.add(Tooltip.TEAM_FLAG_UNCLAIMED, "Flies your space race flag once you craft or plant it");
        this.add(Tooltip.ENERGY_REMAINING, "Energy Remaining: %s");
        this.add(Tooltip.INFINITE, "Infinite");
        this.add(Tooltip.OXYGEN_REMAINING, "Oxygen Remaining: %s");
        this.add(Tooltip.PRESS_SHIFT, "Press LSHIFT for more information");
        this.add(Tooltip.STANDARD_WRENCH, "Rotates and configures various Galacticraft blocks.");
        this.add(Tooltip.TIME_UNTIL_COOL, "Time Until Cool: %s");
        this.add(Tooltip.SECONDS_UNIT, "%ss");
        this.add(Tooltip.INCORRECT_NUMBER_OF_SLOTS, "Incorrect number of slots in the workstation for this recipe.");
        this.add("tooltip.galacticraft.buggy_storage", "Storage: %s slots");

        this.add(Tooltip.FLUID_CANISTER_EMPTY, "Empty");
        this.add(Tooltip.FLUID_CANISTER_FLUID_INFO, "%s: %s");
        this.add(Tooltip.FLUID_CANISTER_LOX, "LOX");
    }

    protected void generateConfigTranslations() {
        this.add(Config.TITLE, "Galacticraft Nova Config");
        this.add(Config.RESET, "Reset");

        this.add(Config.CLIENT, "Client");
        this.add(Config.SQUARE_CANNED_FOOD, "Square Canned Food");
        this.add(Config.FLUID_CANISTER_CAPACITY, "Fluid Canister Capacity");
        this.add(Config.OXYGEN_HUD_CORNER, "Oxygen Display Corner");
        this.add(Config.OXYGEN_HUD_CORNER_DESC, "The corner of the screen the oxygen tanks are placed from. To drag them into place in a world, bind the Move Oxygen Display key in Controls.");
        this.add(Config.OXYGEN_HUD_CORNER + ".top_left", "Top Left");
        this.add(Config.OXYGEN_HUD_CORNER + ".top_right", "Top Right");
        this.add(Config.OXYGEN_HUD_CORNER + ".bottom_left", "Bottom Left");
        this.add(Config.OXYGEN_HUD_CORNER + ".bottom_right", "Bottom Right");
        this.add(Config.OXYGEN_HUD_X, "Oxygen Display Horizontal Distance");
        this.add(Config.OXYGEN_HUD_Y, "Oxygen Display Vertical Distance");
        this.add(Config.SKYBOX, "Skybox");
        this.add(Config.PLAYER, "Player");

        this.add(Config.COMMANDS, "Commands");
        this.add(Config.ENABLE_GC_HOUSTON, "Enable /gchouston");
        this.add(Config.MISC, "Misc");
        this.add(Config.CREATIVE, "Creative");
        this.add(Config.ENABLE_CREATIVE_GEARINV, "Enable Creative Gear Inventory");
        this.add(Config.DISABLE_SPACE_STATION_CREATION, "Disable Space Station Creation");
        this.add(Config.SPACE_STATION_ALLOWED_BODIES, "Space Station Allowed Bodies");
        this.add(Config.SPACE_STATION_ALLOWED_BODIES_DESC, "Celestial body IDs where space stations may be created (e.g. \"galacticraft:earth\"). Leave empty to allow every body that has a station recipe.");
        this.add(Config.SPACE_STATION_SHARED_BODIES, "Space Station Shared Bodies");
        this.add(Config.SPACE_STATION_SHARED_BODIES_DESC, "Celestial body IDs whose stations share one communal dimension, each player scattered far apart. Leave empty for private per-player stations.");
        this.add(Config.DEBUG, "Debug");
        this.add(Config.DEBUG_LOGGING, "Debug Logging");

        this.add(Config.ENERGY, "Energy");

        this.add(Config.WIRES, "Wires");
        this.add(Config.WIRE_ENERGY_TRANSFER_LIMIT, "Wire Transfer Limit/t");
        this.add(Config.HEAVY_WIRE_ENERGY_TRANSFER_LIMIT, "Heavy Wire Transfer Limit/t");

        this.add(Config.MACHINES, "Machines");
        this.add(Config.ENERGY_STORAGE_SIZE, "Default Machine Energy Storage Size");
        this.add(Config.ENERGY_STORAGE_MODULE_STORAGE_SIZE, "Energy Storage Module Energy Storage Size");
        this.add(Config.COAL_GENERATOR_ENERGY_PRODUCTION_RATE, "Coal Generator Energy Production Rate/t");
        this.add(Config.SOLAR_PANEL_ENERGY_PRODUCTION_RATE, "Solar Panel Energy Production Rate/t");
        this.add(Config.CIRCUIT_FABRICATOR_ENERGY_CONSUMPTION_RATE, "Circuit Fabricator Energy Consumption Rate/t");
        this.add(Config.ELECTRIC_COMPRESSOR_ENERGY_CONSUMPTION_RATE, "Electric Compressor Energy Consumption Rate/t");
        this.add(Config.ELECTRIC_FURNACE_ENERGY_CONSUMPTION_RATE, "Electric Furnace Energy Consumption Rate/t");
        this.add(Config.ELECTRIC_ARC_FURNACE_ENERGY_CONSUMPTION_RATE, "Electric Arc Furnace Energy Consumption Rate/t");
        this.add(Config.ELECTRIC_ARC_FURNACE_BONUS_CHANCE, "Electric Arc Furnace Bonus Chance");
        this.add(Config.OXYGEN_COLLECTOR_ENERGY_CONSUMPTION_RATE, "Oxygen Collector Energy Consumption Rate/t");
        this.add(Config.OXYGEN_COMPRESSOR_ENERGY_CONSUMPTION_RATE, "Oxygen Compressor Energy Consumption Rate/t");
        this.add(Config.OXYGEN_SEALER_ENERGY_CONSUMPTION_RATE, "Oxygen Sealer Energy Consumption Rate/t");
        this.add(Config.OXYGEN_SEALER_OXYGEN_CONSUMPTION_RATE, "Oxygen Sealer Oxygen Consumption Rate/t");
        this.add(Config.OXYGEN_SEALER_UNSEALED_OXYGEN_CONSUMPTION_RATE, "Oxygen Sealer Unsealed Oxygen Consumption Rate/t");
        this.add(Config.MAX_SEALING_POWER, "Maximum Sealing Power");
        this.add(Config.REFINERY_ENERGY_CONSUMPTION_RATE, "Refinery Energy Consumption Rate/t");
        this.add(Config.FUEL_LOADER_ENERGY_CONSUMPTION_RATE, "Fuel Loader Energy Consumption Rate/t");
        this.add(Config.FOOD_CANNER_ENERGY_CONSUMPTION_RATE, "Food Canner Energy Consumption Rate/t");

        this.add(Config.LIFE_SUPPORT, "Life Support");
        this.add(Config.SMALL_OXYGEN_TANK_CAPACITY, "Small Oxygen Tank Capacity");
        this.add(Config.MEDIUM_OXYGEN_TANK_CAPACITY, "Medium Oxygen Tank Capacity");
        this.add(Config.LARGE_OXYGEN_TANK_CAPACITY, "Large Oxygen Tank Capacity");
        this.add(Config.PLAYER_OXYGEN_CONSUMPTION_RATE, "Player Oxygen Consumption Rate/t");
        this.add(Config.WOLF_OXYGEN_CONSUMPTION_RATE, "Wolf Oxygen Consumption Rate/t");
        this.add(Config.CAT_OXYGEN_CONSUMPTION_RATE, "Cat Oxygen Consumption Rate/t");
        this.add(Config.PARROT_OXYGEN_CONSUMPTION_RATE, "Parrot Oxygen Consumption Rate/t");
        this.add(Config.CANNOT_EAT_IN_NO_ATMOSPHERE, "Cannot Eat In No Atmosphere");
        this.add(Config.CANNOT_EAT_WITH_MASK, "Cannot Eat With Mask Except From Cans");

        this.add(Config.ROCKETS, "Rockets");
        this.add(Config.GC4_ROCKET_FUEL_MODE, "GC4 Rocket Fuel Mode");
        this.add(Config.GC4_ROCKET_FUEL_MODE_DESC, "New rockets use GC4-sized tanks: Tier 1 holds 1 bucket; Tiers 2 and 3 hold 1.5 buckets. Fuel costs approximate GC4 while keeping the current flight physics. The engine selects the tier. Existing rockets keep their saved fuel mode and capacity. Overrides the tank size and flight ticks per bucket settings for built-in engines.");
        this.add(Config.ROCKET_FUEL_TANK_CAPACITY, "Rocket Fuel Tank Capacity");
        this.add(Config.ROCKET_FUEL_TANK_CAPACITY_DESC, "How many buckets of fuel a rocket holds. Applies to newly built rockets; rockets already in your world keep the capacity they were built with.");
        this.add(Config.ROCKET_BURN_TICKS_PER_BUCKET, "Flight Ticks Per Bucket");
        this.add(Config.ROCKET_BURN_TICKS_PER_BUCKET_DESC, "How many ticks of powered flight one bucket of fuel provides. Raise this to make every launch cost less fuel. At the default of 50, leaving Earth burns about 32 buckets.");
        this.add(Config.REFINERY_OIL_TO_FUEL_RATIO, "Refinery Oil To Fuel Ratio");
        this.add(Config.REFINERY_OIL_TO_FUEL_RATIO_DESC, "Buckets of fuel a refinery produces per bucket of crude oil. Raise this to spend less oil without changing how far a bucket of fuel goes.");

        this.add(Config.DIFFICULTY, "Difficulty");
        this.add(Config.METEOR_SPAWN_MULTIPLIER, "Meteor Spawn Multiplier");
        this.add(Config.EVOLVE_MOBS_IN_SPACE, "Evolve Mobs In Space");
        this.add(Config.EVOLVE_MOBS_IN_SPACE_DESC, "Hostile Mobs That Arrive In An Airless Dimension, From Any Mod, Breathe And Wear A Helmet And Tanks Instead Of Suffocating");
        this.add(Config.EVOLVED_HEALTH_MULTIPLIER, "Evolved Mob Health Multiplier");
        this.add(Config.EVOLVED_HEALTH_MULTIPLIER_DESC, "Max Health Multiplier For Mobs Evolved In Space. Bosses Keep Their Own Health");
        this.add(Config.METEORS_ENABLED, "Meteors And Meteor Showers");
        this.add(Config.METEORS_ENABLED_DESC, "Whether Meteoroids Fall At All, On Any Celestial Body");
        this.add(Config.METEOR_IMPACT_BLOCK_DAMAGE, "Meteor Impact Damage");
        this.add(Config.METEOR_IMPACT_BLOCK_DAMAGE_DESC, "When Off, Impacts Cannot Hurt Entities Or Dig Craters But Still Leave Meteorites");
        this.add(Config.METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS, "Impact Damage Exceptions");
        this.add(Config.METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS_DESC, "Dimension IDs That Do The Opposite Of The Setting Above, Such As minecraft:overworld");
        this.add(Config.METEOR_MAX_CRATER_RADIUS, "Maximum Crater Radius");
        this.add(Config.METEOR_MAX_CRATER_RADIUS_DESC, "Upper Limit In Blocks On A Crater, However Energetic The Impact");
        this.add(Config.BOSS_HEALTH_MODIFIER, "Boss Health Modifier");
        this.add(Config.BOSS_HEALTH_MODIFIER_DESC, "Multiplies All GC5 Bosses Health By This Value");
        this.add(Config.MOON_SURFACE_SHADER_STRENGTH, "Moon Surface Lighting Strength");
        this.add(Config.MOON_SURFACE_SHADER_STRENGTH + ".desc", "Strength of the lighting effect on the Moon, from 0 (off) to 1.");
        this.add(Config.JUPITER_VOLUMETRIC_CLOUDS, "Jupiter Volumetric Clouds");
        this.add(Config.JUPITER_VOLUMETRIC_CLOUDS + ".desc", "Draws 3D clouds on Jupiter. Turn this off for better performance there.");
        this.add(Config.JUPITER_CLOUD_RESOLUTION_DIVISOR, "Jupiter Cloud Resolution Divisor");
        this.add(Config.JUPITER_CLOUD_RESOLUTION_DIVISOR + ".desc", "Divides the resolution the clouds are drawn at. 2 is the sharpest, 4 is the fastest.");
        this.add(Config.VOLCANO_CAMERA_SHAKE, "Volcano Camera Shake");
        this.add(Config.VOLCANO_CAMERA_SHAKE + ".desc", "Shakes the camera near erupting volcanoes.");
        this.add(Config.ASTRO_MINER_MAX, "Astro Miners Per Player");
        this.add(Config.ASTRO_MINER_MAX + ".desc", "How many Astro Miners each player can have deployed. Only miners in loaded chunks count, and creative players have no limit.");
        this.add(Config.TELESCOPE_REQUIRED_FOR_TRAVEL, "Require Telescope Observations");
        this.add(Config.TELESCOPE_REQUIRED_FOR_TRAVEL + ".desc", "Players must observe a planet through a telescope before they can travel to it. Earth and planets from addons are not affected.");
        this.add(Config.METEOR_SHOWERS, "Meteor Showers");
        this.add(Config.METEOR_SPORADIC_INTERVAL, "Meteor Interval");
        this.add(Config.METEOR_SPORADIC_INTERVAL + ".desc", "Average ticks between meteors near a player outside of showers. They are rarer in the Overworld.");
        this.add(Config.METEOR_SHOWER_MEAN_INTERVAL, "Shower Interval");
        this.add(Config.METEOR_SHOWER_MEAN_INTERVAL + ".desc", "Average ticks between meteor showers. A Minecraft day is 24000 ticks.");
        this.add(Config.METEOR_SHOWER_MIN_DURATION, "Minimum Shower Duration");
        this.add(Config.METEOR_SHOWER_MIN_DURATION + ".desc", "Shortest meteor shower, in ticks.");
        this.add(Config.METEOR_SHOWER_MAX_DURATION, "Maximum Shower Duration");
        this.add(Config.METEOR_SHOWER_MAX_DURATION + ".desc", "Longest meteor shower, in ticks.");
        this.add(Config.METEOR_SHOWER_INTENSITY, "Shower Intensity");
        this.add(Config.METEOR_SHOWER_INTENSITY + ".desc", "Multiplies the strength of each meteor shower.");
        this.add(Config.METEOR_SHOWER_PEAK_MULTIPLIER, "Shower Peak Multiplier");
        this.add(Config.METEOR_SHOWER_PEAK_MULTIPLIER + ".desc", "How many times more meteors fall at the height of the strongest showers.");
        this.add(Config.METEOR_MAX_CONCURRENT, "Maximum Meteors At Once");
        this.add(Config.METEOR_MAX_CONCURRENT + ".desc", "No new meteors appear in a dimension that already has this many falling.");
        this.add(Config.METEOR_FRAGMENTATION, "Meteor Fragmentation");
        this.add(Config.METEOR_FRAGMENTATION + ".desc", "Lets large meteors break into pieces as they fall.");
        this.add(Config.DUST_STORMS, "Dust Storms");
        this.add(Config.DUST_STORMS_ENABLED, "Enable Dust Storms");
        this.add(Config.DUST_STORMS_ENABLED + ".desc", "Whether dust storms happen on Mars.");
        this.add(Config.DUST_STORM_MEAN_INTERVAL, "Storm Interval");
        this.add(Config.DUST_STORM_MEAN_INTERVAL + ".desc", "Average ticks between dust storms. A Minecraft day is 24000 ticks.");
        this.add(Config.DUST_STORM_MIN_DURATION, "Minimum Storm Duration");
        this.add(Config.DUST_STORM_MIN_DURATION + ".desc", "Shortest dust storm, in ticks.");
        this.add(Config.DUST_STORM_MAX_DURATION, "Maximum Storm Duration");
        this.add(Config.DUST_STORM_MAX_DURATION + ".desc", "Longest dust storm, in ticks.");
        this.add(Config.DUST_STORM_INTENSITY, "Storm Intensity");
        this.add(Config.DUST_STORM_INTENSITY + ".desc", "Multiplies the strength of each dust storm.");
        this.add(Config.DUST_STORM_DAMAGE, "Storm Damage");
        this.add(Config.DUST_STORM_DAMAGE + ".desc", "Strong storms hurt players in the open who have no oxygen mask and gear.");
        this.add(Config.DUST_STORM_SOLAR_PENALTY, "Storm Solar Panel Penalty");
        this.add(Config.DUST_STORM_SOLAR_PENALTY + ".desc", "Share of solar panel output lost in the strongest storms, from 0 to 1.");
        this.add(Config.MACHINE_DUST_ENABLED, "Dust On Solar Panels");
        this.add(Config.MACHINE_DUST_ENABLED + ".desc", "Whether dust builds up on solar panels.");
        this.add(Config.TERRAIN_DUST_ENABLED, "Dust On The Ground");
        this.add(Config.TERRAIN_DUST_ENABLED + ".desc", "Whether dust storms leave layers of dust on the ground.");
        this.add(Config.SOLAR_FLARES, "Solar Flares");
        this.add(Config.SOLAR_FLARES_ENABLED, "Enable Solar Flares");
        this.add(Config.SOLAR_FLARES_ENABLED + ".desc", "Whether solar flares happen on Mercury.");
        this.add(Config.SOLAR_FLARE_MEAN_INTERVAL, "Flare Interval");
        this.add(Config.SOLAR_FLARE_MEAN_INTERVAL + ".desc", "Average ticks between solar flares. A Minecraft day is 24000 ticks.");
        this.add(Config.SOLAR_FLARE_MIN_DURATION, "Minimum Flare Duration");
        this.add(Config.SOLAR_FLARE_MIN_DURATION + ".desc", "Shortest solar flare, in ticks.");
        this.add(Config.SOLAR_FLARE_MAX_DURATION, "Maximum Flare Duration");
        this.add(Config.SOLAR_FLARE_MAX_DURATION + ".desc", "Longest solar flare, in ticks.");
        this.add(Config.SOLAR_FLARE_INTENSITY, "Flare Intensity");
        this.add(Config.SOLAR_FLARE_INTENSITY + ".desc", "Multiplies the strength of each solar flare.");
        this.add(Config.SOLAR_FLARE_DAMAGE, "Flare Damage");
        this.add(Config.SOLAR_FLARE_DAMAGE + ".desc", "Strong flares hurt players under open sky without a full set of Isothermal Padding.");
        this.add(Config.VOLCANOES, "Volcanoes");
        this.add(Config.VOLCANO_ERUPTIONS_ENABLED, "Enable Volcanic Eruptions");
        this.add(Config.VOLCANO_ERUPTIONS_ENABLED + ".desc", "Whether volcanoes erupt on Venus.");
        this.add(Config.VOLCANO_INTERVAL_SCALE, "Eruption Interval Multiplier");
        this.add(Config.VOLCANO_INTERVAL_SCALE + ".desc", "Multiplies the time between eruptions. 0.5 makes them twice as frequent.");
        this.add(Config.VOLCANO_BLOCK_DAMAGE, "Lava Bomb Block Damage");
        this.add(Config.VOLCANO_BLOCK_DAMAGE + ".desc", "Lets lava bombs destroy blocks. The mobGriefing game rule must also be on.");

        this.add(Keybindings.ROCKET_INVENTORY, "Open Rocket Inventory");
        this.add(Keybindings.OPEN_CELESTIAL_SCREEN, "Open Celestial Map");
        this.add(Keybindings.SENSOR_GLASSES_MODE, "Toggle Sensor Goggles Mode");
        this.add(Keybindings.BURROWER_TUNNEL, "Toggle Burrower Tunneling");
        this.add(Keybindings.ROCKET_LANDING, "Toggle Rocket Landing");
        this.add(Keybindings.MOVE_OXYGEN_HUD, "Move Oxygen Display");
        this.add(Ui.SENSOR_ADVANCED, "Advanced Mode");
        this.add(Ui.SENSOR_ADVANCED_ON, "ON");
        this.add(Ui.SENSOR_ADVANCED_OFF, "OFF");
    }

    protected void generateSpaceRaceTranslations() {
        this.add(SpaceRace.SPACE_RACE_MANAGER, "Space Race Manager");
        this.add(SpaceRace.ADD_PLAYERS, "Add Player(s)");
        this.add(SpaceRace.BACK, "Back");
        this.add(SpaceRace.BUTTON, "Space Race");
        this.add(SpaceRace.BUTTON_2, "Manager");
        this.add(SpaceRace.COMING_SOON, "Coming Soon™");
        this.add(SpaceRace.EXIT, "Exit");
        this.add(SpaceRace.GLOBAL_STATS, "Global Statistics");
        this.add(SpaceRace.GLOBAL_STATS_ERROR, "Unable to load global statistics");
        this.add(SpaceRace.GLOBAL_STATS_NOT_CONFIGURED, "Global statistics are not configured on this server");
        this.add(SpaceRace.GLOBAL_STATS_SOURCE, "Aggregated across participating servers");
        this.add(SpaceRace.LOADING, "Loading statistics...");
        this.add(SpaceRace.REFRESH, "Refresh");
        this.add(SpaceRace.REMOVE_PLAYERS, "Remove Player(s)");
        this.add(SpaceRace.SERVER_STATS, "Server Statistics");
        this.add(SpaceRace.SERVER_STATS_SUMMARY, "%s tracked players • %s online");
        this.add(SpaceRace.FLAG_CONFIRM, "Use this team flag?");
        this.add(SpaceRace.FLAG_CONFIRM_MESSAGE, "Your design is saved on this computer and flies on your team flags.");
        this.add(SpaceRace.CUSTOMIZE_FLAG, "Customize Flag");
        this.add(SpaceRace.DRAG_AND_DROP_FLAG, "Drag and drop an image to use as a flag");
        this.add(SpaceRace.SELECT_FLAG, "Select Image...");
        this.add(SpaceRace.FLAG_REQUIREMENTS, "PNG images must be exactly 48 x 32 pixels.");
        this.add(SpaceRace.FLAG_INVALID_SIZE, "That image is %s x %s; flags must be 48 x 32.");
        this.add(SpaceRace.FLAG_READ_ERROR, "Could not open that image.");
        this.add(SpaceRace.FLAG_PICKER_ERROR, "Could not open the file picker.");
        this.add(SpaceRace.DRAW_FLAG, "Draw Flag...");
        this.add(SpaceRace.FLAG_DRAW_HINT, "Drag to draw; arrows + Space to paint.");
        this.add(SpaceRace.FLAG_TOOL_PENCIL, "Pencil (P)");
        this.add(SpaceRace.FLAG_TOOL_LINE, "Line (L)");
        this.add(SpaceRace.FLAG_TOOL_RECTANGLE, "Rectangle (R)");
        this.add(SpaceRace.FLAG_TOOL_ELLIPSE, "Ellipse (O)");
        this.add(SpaceRace.FLAG_TOOL_FILL, "Fill (F)");
        this.add(SpaceRace.FLAG_TOOL_PICKER, "Eyedropper (I)");
        this.add(SpaceRace.FLAG_HINT_PENCIL, "Left click paints primary, right click secondary.");
        this.add(SpaceRace.FLAG_HINT_LINE, "Drag to draw a line. Shift keeps it straight.");
        this.add(SpaceRace.FLAG_HINT_RECTANGLE, "Drag to draw a rectangle. Shift makes a square.");
        this.add(SpaceRace.FLAG_HINT_ELLIPSE, "Drag to draw an ellipse. Shift makes a circle.");
        this.add(SpaceRace.FLAG_HINT_FILL, "Click an area to fill it with one color.");
        this.add(SpaceRace.FLAG_HINT_PICKER, "Click to pick a color, right click for secondary.");
        this.add(SpaceRace.FLAG_BRUSH_SIZE, "Brush size %s");
        this.add(SpaceRace.FLAG_FILLED_SHAPES, "Filled shapes");
        this.add(SpaceRace.FLAG_MIRROR_X, "Mirror left and right");
        this.add(SpaceRace.FLAG_MIRROR_Y, "Mirror top and bottom");
        this.add(SpaceRace.FLAG_GRID, "Grid (G)");
        this.add(SpaceRace.FLAG_SWAP, "Swap colors (X)");
        this.add(SpaceRace.FLAG_PRIMARY, "Primary color (left click)");
        this.add(SpaceRace.FLAG_SECONDARY, "Secondary color (right click)");
        this.add(SpaceRace.FLAG_HEX, "Hex color");
        this.add(SpaceRace.FLAG_UNDO_SHORTCUT, "Undo (Ctrl+Z)");
        this.add(SpaceRace.FLAG_REDO, "Redo");
        this.add(SpaceRace.FLAG_REDO_SHORTCUT, "Redo (Ctrl+Y)");
        this.add(SpaceRace.FLAG_PATTERNS, "Patterns...");
        this.add(SpaceRace.FLAG_PATTERNS_TITLE, "Flag Patterns");
        this.add(SpaceRace.FLAG_PATTERNS_HINT, "Patterns fill the selected layer with your primary and secondary colors. Undo brings it back.");
        this.add(SpaceRace.FLAG_TOOL_ERASER, "Eraser (E)");
        this.add(SpaceRace.FLAG_HINT_ERASER, "Erase to show layers below. Empty cloth is white.");
        this.add(SpaceRace.FLAG_TAB_COLORS, "Colors");
        this.add(SpaceRace.FLAG_TAB_LAYERS, "Layers");
        this.add(SpaceRace.FLAG_LAYER_ADD, "New layer");
        this.add(SpaceRace.FLAG_LAYER_DUPLICATE, "Duplicate layer");
        this.add(SpaceRace.FLAG_LAYER_DELETE, "Delete layer");
        this.add(SpaceRace.FLAG_LAYER_UP, "Move layer up");
        this.add(SpaceRace.FLAG_LAYER_DOWN, "Move layer down");
        this.add(SpaceRace.FLAG_LAYER_MERGE, "Merge into the layer below");
        this.add(SpaceRace.FLAG_LAYER_VISIBILITY, "Show or hide this layer");
        this.add(SpaceRace.FLAG_LAYER_BACKGROUND, "Background");
        this.add(SpaceRace.FLAG_LAYER_NAME, "Layer %s");
        this.add(SpaceRace.FLAG_LAYER_COPY, "%s copy");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "solid", "Solid");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "horizontal_halves", "Horizontal Halves");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "vertical_halves", "Vertical Halves");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "horizontal_bands", "Horizontal Bands");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "vertical_bands", "Vertical Bands");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "centered_cross", "Centered Cross");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "nordic_cross", "Nordic Cross");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "saltire", "Saltire");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "canton", "Canton");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "diagonal", "Diagonal");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "hoist_triangle", "Hoist Triangle");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "border", "Border");
        this.add(SpaceRace.FLAG_PATTERN_PREFIX + "disc", "Disc");
        this.add(SpaceRace.FLAG_CRAFT_HINT, "Craft a Team Flag from 3 steel poles and 4 canvas to plant it.");
        this.add(SpaceRace.FLAG_UNDO, "Undo");
        this.add(SpaceRace.FLAG_USE, "Use Flag");
        this.add(SpaceRace.FLAG_SAVE_ERROR, "Could not save the flag. Please try again.");
        this.add(SpaceRace.TEAM_COLOR_1, "Change");
        this.add(SpaceRace.TEAM_COLOR_2, "Team");
        this.add(SpaceRace.TEAM_COLOR_3, "Color");
        this.add(SpaceRace.RED, "Red");
        this.add(SpaceRace.GREEN, "Green");
        this.add(SpaceRace.BLUE, "Blue");
    }

    protected void generateSolarPanelTranslations() {
        this.add(SolarPanel.ATMOSPHERIC_INTERFERENCE, "Atmospheric Interference: %s");
        this.add(SolarPanel.BLOCKED, "Blocked");
        this.add(SolarPanel.DAY, "Day");
        this.add(SolarPanel.MISSING_SOURCE, "Missing Light Source");
        this.add(SolarPanel.NIGHT, "Night");
        this.add(SolarPanel.OVERCAST, "Overcast");
        this.add(SolarPanel.LIGHT_SOURCE, "Light Source: ");
        this.add(SolarPanel.LIGHT_SOURCE_MOON, "Moon");
        this.add(SolarPanel.LIGHT_SOURCE_EARTH, "Earth");
        this.add(SolarPanel.LIGHT_SOURCE_NONE, "Unknown");
        this.add(SolarPanel.LIGHT_SOURCE_RAIN, "Sun (Overcast)");
        this.add(SolarPanel.LIGHT_SOURCE_SUN, "Sun");
        this.add(SolarPanel.LIGHT_SOURCE_THUNDER, "Sun (Stormy)");
        this.add(SolarPanel.STATUS, "Status: ");
        this.add(SolarPanel.STORMY, "Stormy");
        this.add(SolarPanel.STRENGTH, "Strength: %s");
    }

    protected void generateMachineStatusTranslations() {
        this.add(MachineStatus.GENERATING, "Generating");
        this.add(MachineStatus.NO_FUEL, "No Fuel");
        this.add(MachineStatus.WARMING_UP, "Warming Up");
        this.add(MachineStatus.COOLING_DOWN, "Cooling Down");
        this.add(MachineStatus.PARTIALLY_GENERATING, "Partially Generating");
        this.add(MachineStatus.NOT_GENERATING, "Not Generating");
        this.add(MachineStatus.BLOCKED, "Blocked");
        this.add(MachineStatus.FABRICATING, "Fabricating");
        this.add(MachineStatus.COMPRESSING, "Compressing");
        this.add(MachineStatus.SMELTING, "Smelting");
        this.add(MachineStatus.NOT_ENOUGH_OXYGEN, "Not Enough Oxygen");
        this.add(MachineStatus.COLLECTING, "Collecting");
        this.add(MachineStatus.COMPRESSING_OXYGEN, "Compressing");
        this.add(MachineStatus.DECOMPRESSING, "Decompressing");
        this.add(MachineStatus.MISSING_OXYGEN_TANK, "Missing Oxygen Tank");
        this.add(MachineStatus.OXYGEN_TANK_FULL, "Oxygen Tank Full");
        this.add(MachineStatus.EMPTY_OXYGEN_TANK, "Empty Oxygen Tank");
        this.add(MachineStatus.ALREADY_SEALED, "Already Sealed");
        this.add(MachineStatus.AREA_TOO_LARGE, "Area Too Large");
        this.add(MachineStatus.SEALED, "Sealed");
        this.add(MachineStatus.DISTRIBUTING, "Distributing");
        this.add(MachineStatus.TERRAFORMING, "Terraforming");
        this.add(MachineStatus.BUBBLE_EXPANDING, "Bubble Expanding");
        this.add(MachineStatus.TERRAFORMER_DISABLED, "Disabled");
        this.add(MachineStatus.NOT_ENOUGH_WATER, "Not Enough Water");
        this.add(MachineStatus.NOT_ENOUGH_BONE_MEAL, "Not Enough Bone Meal");
        this.add(MachineStatus.NOT_ENOUGH_SEEDS, "Not Enough Seeds");
        this.add(MachineStatus.NOT_ENOUGH_SAPLINGS, "Not Enough Saplings");
        this.add(MachineStatus.NO_VALID_TREE_BLOCKS, "Trees: No Valid Blocks");
        this.add(MachineStatus.NO_VALID_GRASS_BLOCKS, "Grass: No Valid Blocks");
        this.add(MachineStatus.REFINING, "Refining");
        this.add(MachineStatus.MISSING_OIL, "Missing Oil");
        this.add(MachineStatus.FUEL_TANK_FULL, "Fuel Tank Full");
        this.add(MachineStatus.PREPARING, "Preparing");
        this.add(MachineStatus.LOADING, "Loading");
        this.add(MachineStatus.NOT_ENOUGH_FUEL, "Not Enough Fuel");
        this.add(MachineStatus.NO_ROCKET, "No Rocket");
        this.add(MachineStatus.ROCKET_IS_FULL, "Rocket Is Full");
        this.add(MachineStatus.CANNING, "Canning");
        this.add(MachineStatus.TRANSFERRING_CAN, "Transferring Can");
        this.add(MachineStatus.NO_FOOD, "No Food");
        this.add(MachineStatus.MISSING_EMPTY_CAN, "Missing Empty Can");
    }

    protected void generateCelestialSelectionTranslations() {
        this.add(CelestialSelection.BACK, "Back");
        this.add(CelestialSelection.CANCEL, "Cancel");
        this.add(CelestialSelection.CATALOG, "Catalog");
        this.add(CelestialSelection.SYSTEMS, "Systems");
        this.add(CelestialSelection.LAUNCH, "Launch");
        this.add(CelestialSelection.RENAME, "Rename");
        this.add(CelestialSelection.TIER, "Tier %s");
        this.add(CelestialSelection.ASSIGN_NAME, "Assign Name");
        this.add(CelestialSelection.APPLY, "Apply");
        this.add(CelestialSelection.EXIT, "Exit");
        this.add(CelestialSelection.SELECT_SS, "Select Space Station");
        this.add(CelestialSelection.SS_OWNER, "Space Station Owner");
        this.add(CelestialSelection.CAN_CREATE_SPACE_STATION, "A Space Station can be created here!");
        this.add(CelestialSelection.CANNOT_CREATE_SPACE_STATION, "Cannot Create Space Station");
        this.add(CelestialSelection.CREATE_SPACE_STATION, "Create");
        this.add(CelestialSelection.DAY_NIGHT_CYCLE, "Day/Night Cycle");
        this.add(CelestialSelection.SURFACE_GRAVITY, "Surface Gravity");
        this.add(CelestialSelection.SURFACE_COMPOSITION, "Surface Composition");
        this.add(CelestialSelection.ATMOSPHERE, "Atmosphere");
        this.add(CelestialSelection.MEAN_SURFACE_TEMP, "Mean Surface Temp.");
        this.add(CelestialSelection.CLICK_AGAIN, "Click again to zoom");
        this.add(CelestialSelection.CLICK_AGAIN_MOONS, "Click again to zoom (view moons)");
        this.add(CelestialSelection.CLICK_AGAIN_SATELLITES, "Click again to zoom (view satellites)");
        this.add(CelestialSelection.CLICK_AGAIN_MOONS_AND_SATELLITES, "Click again to zoom (view moons & satellites)");
    }

    protected void generateUiTranslations() {
        this.add(Ui.CONE, "Cone");
        this.add(Ui.BODY, "Body");
        this.add(Ui.FINS, "Fins");
        this.add(Ui.BOOSTER, "Booster");
        this.add(Ui.ENGINE, "Engine");
        this.add(Ui.UPGRADE, "Upgrade");
        this.add(Ui.COLOR, "Color");
        this.add("ui.galacticraft.launch_controller.frequency", "Frequency:");
        this.add("ui.galacticraft.launch_controller.destination", "Destination:");
        this.add("ui.galacticraft.launch_controller.save", "Save");
        this.add("ui.galacticraft.launch_controller.advanced", "Advanced");
        this.add("ui.galacticraft.launch_controller.back", "Back");
        this.add("ui.galacticraft.launch_controller.enable", "Enable");
        this.add("ui.galacticraft.launch_controller.disable", "Disable");
        this.add("ui.galacticraft.launch_controller.hide", "Hide target");
        this.add("ui.galacticraft.launch_controller.show", "Show target");
        this.add("ui.galacticraft.launch_controller.hidden", "Hidden");
        this.add("ui.galacticraft.launch_controller.keep_pad", "Keep launch pad: %s");
        this.add("ui.galacticraft.launch_controller.schedule", "Auto launch: %s");
        this.add("ui.galacticraft.launch_controller.conflict", "Frequency already in use");
        this.add("ui.galacticraft.launch_controller.no_pad", "No connected launch pad");
        this.add("ui.galacticraft.launch_controller.invalid_frequency", "Set a unique frequency");
        this.add("ui.galacticraft.launch_controller.invalid_destination", "Destination unavailable");
        this.add("ui.galacticraft.launch_controller.ready", "Destination ready");
        this.add("ui.galacticraft.launch_controller.disabled", "Controller disabled");
        this.add("ui.galacticraft.launch_controller.no_power", "Not enough power");
        this.add("ui.galacticraft.launch_controller.condition.0", "Cargo is unloaded");
        this.add("ui.galacticraft.launch_controller.condition.1", "Cargo is full");
        this.add("ui.galacticraft.launch_controller.condition.2", "Rocket is fully fueled");
        this.add("ui.galacticraft.launch_controller.condition.3", "Launch instantly");
        this.add("ui.galacticraft.launch_controller.condition.4", "Wait 10 seconds");
        this.add("ui.galacticraft.launch_controller.condition.5", "Wait 30 seconds");
        this.add("ui.galacticraft.launch_controller.condition.6", "Wait 1 minute");
        this.add("ui.galacticraft.launch_controller.condition.7", "Redstone signal");
        this.add(Ui.LAUNCH_PAD_ADDRESS, "Pad Address:");
        this.add(Ui.LAUNCH_PAD_DESTINATION, "Destination:");
        this.add(Ui.LAUNCH_PAD_ROUTING, "Cargo Rocket Routing");
        this.add(Ui.LAUNCH_PAD_SAVE, "Save Route");
        this.add(Ui.LAUNCH_PAD_ROUTE_READY, "Destination online");
        this.add(Ui.LAUNCH_PAD_ROUTE_UNAVAILABLE, "Destination unavailable");
        this.add(Ui.CARGO_ROCKET_ALREADY_FLYING, "Cargo rocket is already in flight");
        this.add(Ui.CARGO_ROCKET_DESTINATION_BLOCKED, "Destination pad is occupied; returning to origin");
        this.add(Ui.CARGO_ROCKET_DESTINATION_UNAVAILABLE, "Destination pad is unavailable");
        this.add(Ui.CARGO_ROCKET_NO_FUEL, "Cargo rocket needs fuel");
        this.add(Ui.CARGO_ROCKET_NO_PAD, "Cargo rocket is not docked on a launch pad");
        this.add(Ui.CARGO_ROCKET_NO_ROUTE, "Launch pad has no destination route");
        this.add(Ui.CARGO_ROCKET_TELEPORT_FAILED, "Cargo rocket could not reach its destination");
        this.add(Ui.BUGGY_FUEL, "Fuel");
        this.add(Ui.BUGGY_FUEL_PERCENT, "%s%% full");

        this.add(Ui.AIRLOCK_REDSTONE_SIGNAL, "Opens on Redstone Signal");
        this.add(Ui.AIRLOCK_OWNER, "%s's Airlock Controller");
        this.add(Ui.AIRLOCK_PLAYER_DISTANCE, "Player Within:");
        this.add(Ui.AIRLOCK_DISTANCE_1, "1 block");
        this.add(Ui.AIRLOCK_DISTANCE_2, "2 blocks");
        this.add(Ui.AIRLOCK_DISTANCE_5, "5 blocks");
        this.add(Ui.AIRLOCK_DISTANCE_10, "10 blocks");
        this.add(Ui.AIRLOCK_PLAYER_NAME, "Open for Player:");
        this.add(Ui.AIRLOCK_INVERT_SELECTION, "Invert Selection");
        this.add(Ui.AIRLOCK_HORIZONTAL_MODE, "Horizontal Mode");
        this.add(Ui.AIRLOCK_STATUS, "Status:");
        this.add(Ui.AIRLOCK_OPEN, "Open");
        this.add(Ui.AIRLOCK_CLOSED, "Closed");
        this.add(Ui.OXYGEN_COMPRESSOR_DECOMPRESSOR_TITLE, "Oxygen Decompressor");
        this.add(Ui.BUBBLE_CURRENT_SIZE, "Current Size: %s");
        this.add(Ui.BUBBLE_NOT_VISIBLE, "Bubble Not Visible");
        this.add(Ui.BUBBLE_TARGET_SIZE, "Target Size: ");
        this.add(Ui.BUBBLE_VISIBLE, "Bubble Visible");
        this.add(Ui.TERRAFORMER_ENABLE_TREES, "Enable Trees");
        this.add(Ui.TERRAFORMER_DISABLE_TREES, "Disable Trees");
        this.add(Ui.TERRAFORMER_ENABLE_GRASS, "Enable Grass");
        this.add(Ui.TERRAFORMER_DISABLE_GRASS, "Disable Grass");
        this.add(Ui.TERRAFORMER_BUBBLE_VISIBLE, "Bubble Visible");

        this.add(Ui.COLLECTING, "Collecting: %s/s");
        this.add(Ui.CURRENT_OXYGEN, "Oxygen: %s");
        this.add(Ui.GJT, "%s gJ/t");
        this.add(Ui.MILLIBUCKETS, "mB");
        this.add(Ui.MAX_OXYGEN, "Maximum Oxygen: %s");
        this.add(Ui.MACHINE_STATUS, "Status: %s");
        this.add(Ui.SEALER_RECHECK, "Sealer Recheck: %s");
        this.add(Ui.MACHINE_ONLINE, "ONLINE");
        this.add(Ui.MACHINE_OFFLINE, "OFFLINE");
        this.add(Ui.MACHINE_NO_POWER, "NO POWER");
        this.add(Ui.MACHINE_POWER, "POWER %s%%");
        this.add(Ui.RADAR_ARRAY, "ARRAY %s   RANGE %sm");
        this.add(Ui.RADAR_TRACK_COUNT, "TRACK %s");
        this.add(Ui.RADAR_NORTH, "N");
        this.add(Ui.RADAR_RANGE, "%sm");
        this.add(Ui.RADAR_SCAN_STATUS, "SCAN STATUS");
        this.add(Ui.RADAR_CONNECT_ENERGY, "CONNECT ENERGY");
        this.add(Ui.RADAR_SWEEP_STOPPED, "SWEEP STOPPED");
        this.add(Ui.RADAR_ALL_CLEAR, "ALL CLEAR");
        this.add(Ui.RADAR_NO_INBOUND_TRACKS, "NO INBOUND TRACKS");
        this.add(Ui.RADAR_SWEEP_ACTIVE, "SWEEP ACTIVE");
        this.add(Ui.RADAR_CONTACT, "%s  %s");
        this.add(Ui.RADAR_ETA, "%ss");
        this.add(Ui.RADAR_FIRE_CONTROL, "FIRE CONTROL  %s");
        this.add(Ui.RADAR_CLASS_STONY, "STO");
        this.add(Ui.RADAR_CLASS_IRON, "IRO");
        this.add(Ui.RADAR_CLASS_PALLASITE, "PAL");
        this.add(Ui.CANNON_HEADER, "FIRE CONTROL   RANGE %sm");
        this.add(Ui.CANNON_TARGETING, "TARGETING");
        this.add(Ui.CANNON_LOCK, "LOCK");
        this.add(Ui.CANNON_SCAN, "SCAN");
        this.add(Ui.CANNON_WEAPON_STATUS, "WEAPON STATUS");
        this.add(Ui.CANNON_TRACKING, "TRACKING");
        this.add(Ui.CANNON_STANDBY, "STANDBY");
        this.add(Ui.CANNON_TARGET, "TARGET");
        this.add(Ui.CANNON_CONTACT_LOCK, "CONTACT LOCK");
        this.add(Ui.CANNON_NO_CONTACT, "NO CONTACT");
        this.add(Ui.CANNON_CAPACITOR, "CAPACITOR");
        this.add(Ui.CANNON_READY, "READY");
        this.add(Ui.CANNON_CHARGING, "CHARGING");
        this.add(Ui.CANNON_AUTO_DEFENSE, "AUTO DEFENSE");
        this.add(Ui.OXYGEN_TANK_1_LEVEL, "Oxygen Tank 1: %s");
        this.add(Ui.OXYGEN_TANK_2_LEVEL, "Oxygen Tank 2: %s");
        this.add(Ui.OLD_JAR_TITLE, "Old Galacticraft version found");
        this.add(Ui.OLD_JAR_MESSAGE, "Galacticraft - Boobcat Edition is now Galacticraft Nova. The old version is still in your mods folder:\n\n%s\n\nClose the game and delete it. Your worlds will keep working.");
        this.add(Ui.OLD_JAR_OPEN_FOLDER, "Open Mods Folder");
        this.add(Ui.OXYGEN_HUD_HINT, "Drag the tanks, or use the arrow keys");
        this.add(Ui.OXYGEN_WARNING, "WARNING");
        this.add(Ui.OXYGEN_SETUP_INVALID, "Oxygen Setup is Invalid!");
        this.add(Ui.DUST_STORM_INCOMING, "Dust Storm Incoming - %ss");
        this.add(Ui.DUST_STORM_CLEARING, "Dust Storm Clearing - %ss");
        this.add(Ui.METEOR_SHOWER_INCOMING, "Meteor shower incoming");
        this.add(Ui.METEOR_SHOWER_BEGAN, "The meteor shower has begun");
        this.add(Ui.METEOR_SHOWER_ENDED, "The meteor shower has passed");
        this.add(Ui.METEOR_IMPACTOR_WARNING, "Large impactor inbound - take cover!");
        this.add("subtitles.galacticraft.ambient.dust_storm", "Wind howls");
        this.add(Ui.ROCKET_FUEL, "Fuel:");
        this.add(Ui.ROCKET_FULL, "% full");
        this.add(Ui.ROCKET_NO_FUEL, "No fuel");
        this.add(Ui.ROCKET_LANDING, "Landing: WASD to steer, %s to resume ascent");
        this.add(Ui.ROCKET_LANDING_HINT, "Press %s for controlled landing");
        this.add(Ui.ROCKET_LANDING_THRUST, "%s: hover | %s: cut thrust | Thrust: %s%%");
        this.add(Ui.LANDER_WARNING, "WARNING");
        this.add(Ui.LANDER_CONTROLS, "Hold \"%s\" to slow down!");
        this.add(Ui.LANDER_VELOCITY, "Entry Velocity: %s m/s");
        this.add(Ui.SMALL_STEP, "Taking one small step");
        this.add(Ui.GIANT_LEAP, "Taking one giant leap");
        this.add(Ui.PREPARE_FOR_ENTRY, "Prepare for entry!");
        this.add(Ui.TRAVELING_TO, "Traveling to: %s");

        this.add(Ui.TOTAL_NUTRITION, "Total Nutrition: %s");
        this.add(Ui.SPACE_STATION_NAME, "%s's Space Station");

        this.add(Ui.CAPE_BUTTON, "Cape");
        this.add(Ui.CAPES_TITLE, "Capes");
        this.add(Ui.CAPES_STATE + "vanilla", "Vanilla");
        this.add(Ui.CAPES_STATE + "gc", "Galacticraft Nova");
        this.add(Ui.CAPES_STATE + "off", "Off");

        this.cape(Cape.EARTH, "Earth");
        this.cape(Cape.JUPITER, "Jupiter");
        this.cape(Cape.MARS, "Mars");
        this.cape(Cape.MERCURY, "Mercury");
        this.cape(Cape.MOON, "Moon");
        this.cape(Cape.NEPTUNE, "Neptune");
        this.cape(Cape.PLAIN, "Plain");
        this.cape(Cape.SPACE_STATION, "Space Station");
        this.cape(Cape.SUN, "Sun");
        this.cape(Cape.URANUS, "Uranus");
        this.cape(Cape.VENUS, "Venus");
        this.cape(Cape.DEVELOPER, "Developer");
        this.cape(Cape.REWOVEN, "Rewoven");
        this.cape(Cape.DEVELOPER_RED, "Developer Red");
    }

    protected void generateWailaTranslations() {
        this.add(Waila.PLUGIN_GALACTICRAFT, "Galacticraft Nova");
        this.add(Waila.SHOW_OXYGEN_LEVEL, "Show Oxygen Tank Levels");
        this.add(Waila.OXYGEN_TANK_LABEL, "O₂ Tank %s");
    }

    protected void generateCompatTranslations() {
        this.add(Compat.JADE_STATUS, "Status: %s");
        this.add(Compat.JADE_SEALED, "Sealed");
        this.add(Compat.JADE_NOT_SEALED, "Not sealed");
        this.add(Compat.JADE_BUBBLE, "Bubble: %s / %s blocks");
        this.add(Compat.JADE_FUEL, "Fuel: %s / %s mB");
        this.add(Compat.JADE_OXYGEN_TANK, "O₂ Tank %s: %s / %s mB");
        this.add(Compat.JADE_PLUGIN, "Galacticraft Nova");
        this.add(Compat.JADE_MACHINE_STATUS, "Machine Status");
        this.add(Compat.JADE_SEALER_STATE, "Oxygen Sealer State");
        this.add(Compat.JADE_BUBBLE_SIZE, "Oxygen Bubble Size");
        this.add(Compat.JADE_ROCKET_FUEL, "Rocket Fuel");
        this.add(Compat.JADE_OXYGEN_TANKS, "Worn Oxygen Tanks");
        this.add(Compat.LANDING_SITE, "Landing Site (%s)");
        // The Kinetic Generator only exists on NeoForge with Create installed.
        this.add("block.galacticraft.kinetic_generator", "Kinetic Generator");
        this.add("tooltip.galacticraft.kinetic_generator.generating", "Generating %s FE/t (%s / %s stored)");
    }

    protected void generateStatsTranslations() {
        this.stat(GCStats.CLEAN_PARACHUTE, "Parachutes Cleaned");
        this.stat(GCStats.OPEN_PARACHEST, "Parachests Opened");
        this.stat(GCStats.INTERACT_WITH_ROCKET_WORKBENCH, "Interactions with Rocket Workbench");
        this.stat(GCStats.LAUNCH_ROCKET, "Rockets Launched");
        this.stat(GCStats.CRASH_LANDING, "Crash Landings");
        this.stat(GCStats.SAFE_LANDING, "Safe Landings");
        this.stat(GCStats.EAT_CHEESE_WHEEL_SLICE, "Cheese Wheel Slices Eaten");
        this.stat(GCStats.CHEESE_SLICED, "Cheese Wheels Sliced");
    }

    protected void generateAdvancementsTranslations() {
        this.advancement(Advancements.ROOT, "Galacticraft Nova", "Explore the Moon... and beyond!");
        this.advancement(Advancements.COAL_GENERATOR, "Coal Power", "Craft a Coal Generator");
        this.advancement(Advancements.CIRCUIT_FABRICATOR, "Fabricated", "Craft a Circuit Fabricator to make Wafers");
        this.advancement(Advancements.BASIC_WAFER, "Tasty Wafers", "Craft a Basic Wafer (it's Silicon so please don't eat it!)");
        this.advancement(Advancements.ADVANCED_WAFER, "Golden Wafers", "Craft an Advanced Wafer (you still can't eat it!)");
        this.advancement(Advancements.BASIC_SOLAR_PANEL, "Free Energy", "Craft a Basic Solar Panel");
        this.advancement(Advancements.ADVANCED_SOLAR_PANEL, "Fast + Efficient", "Craft an Advanced Solar Panel");
        this.advancement(Advancements.COMPRESSOR, "Compressed", "Craft a Compressor");
        this.advancement(Advancements.ELECTRIC_COMPRESSOR, "Electrical Upgrade", "Craft an Electric Compressor");
        this.advancement(Advancements.OIL, "Sticky Stuff", "Fall into some Oil");
        this.advancement(Advancements.REFINERY, "Time to Refine", "Craft a Refinery");
        this.advancement(Advancements.FUEL, "Rocket Fuel", "Refine Oil in the Refinery");
        this.advancement(Advancements.OXYGEN_COLLECTOR, "Oxygen Not Included", "Craft an Oxygen Collector");
        this.advancement(Advancements.OXYGEN_COMPRESSOR, "Compress the Air", "Craft an Oxygen Compressor");
        this.advancement(Advancements.FILL_TANK, "Air 2 Go", "Fill up an Oxygen Tank");
        this.advancement(Advancements.FILL_ALL_TANKS, "Oxygen Stockpile", "Fill up every kind of Oxygen Tank");
        this.advancement(Advancements.OXYGEN_GEAR, "All Set", "Create everything you need to breathe in space");
        this.advancement(Advancements.ROCKET_WORKBENCH, "Space Engineer", "Craft or pick up a Rocket Workbench");
        this.advancement(Advancements.TELESCOPE, "Stargazer", "Craft a Telescope");
        this.advancement(Advancements.OBSERVE + "moon", "Our Neighbor", "Observe the Moon through a telescope");
        this.advancement(Advancements.OBSERVE + "venus", "Morning Star", "Observe Venus through a telescope");
        this.advancement(Advancements.OBSERVE + "mars", "The Red Planet", "Observe Mars through a telescope");
        this.advancement(Advancements.OBSERVE + "mercury", "Swift Messenger", "Observe Mercury through a telescope");
        this.advancement(Advancements.OBSERVE + "jupiter", "King of Planets", "Observe Jupiter through a telescope");
        this.advancement(Advancements.OBSERVE + "asteroid", "Between the Worlds", "Observe the asteroid belt through a telescope");
        this.advancement(Advancements.OBSERVE + "earth", "Pale Blue Dot", "Observe Earth from another world");
        this.advancement(Advancements.SKY_SURVEY, "Sky Survey", "Observe the Moon, every planet out to Jupiter and the asteroid belt (unlocks the Sloped and Advanced Cones)");
        this.advancement(Advancements.ROCKET, "We Have a Rocket!", "Weld a Rocket together");
        this.advancement(Advancements.FUEL_LOADER, "Fill Her Up!", "Craft a Fuel Loader");
        this.advancement(Advancements.LEAVE_ROCKET_DURING_COUNTDOWN, "We've Forgotten the Crackers!", "Leave a Rocket during the countdown");
        this.advancement(Advancements.LAUNCH_ROCKET, "We Have Liftoff", "Launch your first Rocket");
        this.advancement(Advancements.MOON, "The Moon!", "Land on the Moon");
        this.advancement(Advancements.MARS, "The Red Planet", "Land on Mars in a Tier 2 Rocket");
        this.advancement(Advancements.MERCURY, "Too Close to the Sun", "Land on Mercury in a Tier 3 Rocket");
        this.advancement(Advancements.PARROT_LANDING, "The Parrot has Landed", "Land on the Moon with a Parrot on your shoulder");
        this.advancement(Advancements.EAT_MOON_CHEESE_CURD, "Wensleydale? Stilton?", "Eat Moon Cheese Curd");
        this.advancement(Advancements.CHEESE_AND_CRACKERS, "It's Like No Cheese I've Ever Tasted...", "Eat cheese and crackers");
        this.advancement(Advancements.CHEESE_TAX, "Cheese Tax", "Give Cheese to a pet Wolf");
        this.advancement(Advancements.THROW_METEOR_CHUNK, "Nice to Meteor You", "Hit a mob with a Throwable Meteor Chunk");
        this.advancement(Advancements.SPACE_STATION, "Space Station", "Create your own Space Station!");
        this.advancement(Advancements.MOON_DUNGEON, "Worse than a Wither", "Find an Evolved Skeleton Boss in a Moon Dungeon");
        this.advancement(Advancements.MOON_DUNGEON_KEY, "I Has the Key", "Kill the boss in the Moon Dungeon, and steal its key");
        this.advancement(Advancements.BUGGY_SCHEMATIC, "Glitchy Schematic", "Obtain a Moon Buggy Schematic");
        this.advancement(Advancements.BUGGY, "Buggy", "Weld a Moon Buggy together");
        this.advancement(Advancements.TIER_2_SCHEMATIC, "Onward to Mars", "Claim the Tier 2 Rocket Schematic from the Moon dungeon boss");
        this.advancement(Advancements.TIER_3_SCHEMATIC, "Deeper into Space", "Claim the Tier 3 Rocket Schematic from the Mars dungeon boss");
    }

    protected void decorationSet(DecorationSet decoSet, String translation) {
        this.block(decoSet.block(), translation);
        this.block(decoSet.stairs(), translation + " Stairs");
        this.block(decoSet.slab(), translation + " Slab");
        this.block(decoSet.wall(), translation + " Wall");
        this.block(decoSet.detailedBlock(), "Detailed " + translation);
        this.block(decoSet.detailedStairs(), "Detailed " + translation + " Stairs");
        this.block(decoSet.detailedSlab(), "Detailed " + translation + " Slab");
        this.block(decoSet.detailedWall(), "Detailed " + translation + " Wall");
    }

    protected void blockDesc(Block block, String translation) {
        this.add(block.getDescriptionId() + ".description", translation);
    }

    protected void musicDisc(Item item, String translation, String description) {
        this.item(item, translation);
        this.add(item.getDescriptionId() + ".desc", description);
    }

    protected void deathBy(ResourceKey<DamageType> key, String translation) {
        if (!translation.contains("%s")) throw new IllegalArgumentException("Death message must contain %s");
        this.add("death.attack." + key.location().getPath(), translation);
    }

    protected void deathBy(ResourceKey<DamageType> key, String translation, String playerTranslation) {
        this.deathBy(key, translation);
        Matcher matcher = Pattern.compile("%s").matcher(playerTranslation);
        if (matcher.results().count() < 2)
            throw new IllegalArgumentException(".player death message must contain two instances of %s");
        this.add("death.attack." + key.location().getPath() + ".player", playerTranslation);
    }

    protected void rocketPart(ResourceKey<? extends RocketPart<?, ?>> key, String translation) {
        this.add(RocketPart.getKey(key), translation);
    }

    protected void advancement(String translationKey, String title, String description) {
        this.add(translationKey + ".title", title);
        this.add(translationKey + ".description", description);
    }

    protected void cape(String key, String translation) {
        this.add(Ui.CAPE + key, translation);
    }

    @Override
    public @NotNull String getName() {
        return "Translations";
    }
}

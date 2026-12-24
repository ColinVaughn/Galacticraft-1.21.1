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

package dev.galacticraft.mod.util;

public interface Translations {

    interface Telescope {
        String HELP = "ui.galacticraft.telescope.help";
        String NO_SKY = "ui.galacticraft.telescope.no_sky";
        String SUN_WARNING = "ui.galacticraft.telescope.sun_warning";
        String LOST = "ui.galacticraft.telescope.lost";
        String RELEASED = "ui.galacticraft.telescope.released";
        String NOTHING = "ui.galacticraft.telescope.nothing";
        String TRACKING = "ui.galacticraft.telescope.tracking";
        String TRACKING_LABEL = "ui.galacticraft.telescope.tracking_label";
        String LOGGED = "ui.galacticraft.telescope.logged";
        String ALREADY_LOGGED = "ui.galacticraft.telescope.already_logged";
        String ZOOM_TO_OBSERVE = "ui.galacticraft.telescope.zoom_to_observe";
        String LOG = "ui.galacticraft.telescope.log";
        String DAYLIGHT = "ui.galacticraft.telescope.daylight";
        String TRAVEL_LOCKED = "ui.galacticraft.telescope.travel_locked";
        String SCREEN_LOCKED = "ui.galacticraft.telescope.screen_locked";
    }

    interface Advancements {
        String ROOT = "advancement.galacticraft.root";
        String COAL_GENERATOR = "advancement.galacticraft.coal_generator";
        String CIRCUIT_FABRICATOR = "advancement.galacticraft.circuit_fabricator";
        String BASIC_WAFER = "advancement.galacticraft.basic_wafer";
        String ADVANCED_WAFER = "advancement.galacticraft.advanced_wafer";
        String BASIC_SOLAR_PANEL = "advancement.galacticraft.basic_solar_panel";
        String ADVANCED_SOLAR_PANEL = "advancement.galacticraft.advanced_solar_panel";
        String COMPRESSOR = "advancement.galacticraft.compressor";
        String ELECTRIC_COMPRESSOR = "advancement.galacticraft.electric_compressor";
        String OIL = "advancement.galacticraft.oil";
        String REFINERY = "advancement.galacticraft.refinery";
        String FUEL = "advancement.galacticraft.fuel";
        String OXYGEN_COLLECTOR = "advancement.galacticraft.oxygen_collector";
        String OXYGEN_COMPRESSOR = "advancement.galacticraft.oxygen_compressor";
        String FILL_TANK = "advancement.galacticraft.fill_tank";
        String FILL_ALL_TANKS = "advancement.galacticraft.fill_all_tanks";
        String OXYGEN_GEAR = "advancement.galacticraft.oxygen_gear";
        String ROCKET_WORKBENCH = "advancement.galacticraft.rocket_workbench";
        String TELESCOPE = "advancement.galacticraft.telescope";
        String OBSERVE = "advancement.galacticraft.observe_";
        String SKY_SURVEY = "advancement.galacticraft.sky_survey";
        String ROCKET = "advancement.galacticraft.rocket";
        String FUEL_LOADER = "advancement.galacticraft.fuel_loader";
        String LEAVE_ROCKET_DURING_COUNTDOWN = "advancement.galacticraft.leave_rocket_during_countdown";
        String LAUNCH_ROCKET = "advancement.galacticraft.launch_rocket";
        String MOON = "advancement.galacticraft.moon";
        String MARS = "advancement.galacticraft.mars";
        String MERCURY = "advancement.galacticraft.mercury";
        String PARROT_LANDING = "advancement.galacticraft.parrot_landing";
        String EAT_MOON_CHEESE_CURD = "advancement.galacticraft.eat_moon_cheese_curd";
        String CHEESE_AND_CRACKERS = "advancement.galacticraft.cheese_and_crackers";
        String CHEESE_TAX = "advancement.galacticraft.cheese_tax";
        String THROW_METEOR_CHUNK = "advancement.galacticraft.throw_meteor_chunk";
        String SPACE_STATION = "advancement.galacticraft.space_station";
        String MOON_DUNGEON = "advancement.galacticraft.moon_dungeon";
        String MOON_DUNGEON_KEY = "advancement.galacticraft.moon_dungeon_key";
        String BUGGY_SCHEMATIC = "advancement.galacticraft.buggy_schematic";
        String BUGGY = "advancement.galacticraft.buggy";
        String TIER_2_SCHEMATIC = "advancement.galacticraft.tier_2_schematic";
        String TIER_3_SCHEMATIC = "advancement.galacticraft.tier_3_schematic";
    }

    interface ItemGroup {
        String MOON = "itemGroup.galacticraft.moon";
        String MARS = "itemGroup.galacticraft.mars";
        String VENUS = "itemGroup.galacticraft.venus";
        String MERCURY = "itemGroup.galacticraft.mercury";
        String JUPITER = "itemGroup.galacticraft.jupiter";
        String ASTEROIDS = "itemGroup.galacticraft.asteroids";
        String ITEMS = "itemGroup.galacticraft.items";
        String BLOCKS = "itemGroup.galacticraft.blocks";
        String MACHINES = "itemGroup.galacticraft.machines";
        String CANNED_FOOD = "itemGroup.galacticraft.canned_food";
    }

    interface RecipeCategory {
        String PREFIX = "category.recipe_viewer.";
        String CIRCUIT_FABRICATOR = PREFIX + "fabrication";
        String COMPRESSOR = PREFIX + "compressing";
        String ELECTRIC_COMPRESSOR = PREFIX + "compressing.electric";
        String ELECTRIC_FURNACE = PREFIX + "smelting.electric";
        String ELECTRIC_ARC_FURNACE = PREFIX + "blasting.electric";
        String CANNING = PREFIX + "canning";
        String ROCKET_WORKBENCH = PREFIX + "rocket";

        String REI_TIME = "category.rei.campfire.time";
        String REI_TIME_AND_XP = "category.rei.cooking.time&xp";
        String JEI_TIME = "gui.jei.category.smelting.time.seconds";
        String JEI_XP = "gui.jei.category.smelting.experience";
        String EMI_TIME = "emi.cooking.time";
        String EMI_XP = "emi.cooking.experience";
    }

    interface Waila {
        String OXYGEN_TANK_LABEL = "tooltip.galacticraft.waila_oxygen_tank";
        String PLUGIN_GALACTICRAFT = "config.waila.plugin_galacticraft";
        String SHOW_OXYGEN_LEVEL = "config.waila.plugin_galacticraft.oxygen_level.enabled";
    }

    interface Compat {
        String JADE_STATUS = "jade.galacticraft.status";
        String JADE_SEALED = "jade.galacticraft.sealed";
        String JADE_NOT_SEALED = "jade.galacticraft.not_sealed";
        String JADE_BUBBLE = "jade.galacticraft.bubble";
        String JADE_FUEL = "jade.galacticraft.fuel";
        String JADE_OXYGEN_TANK = "jade.galacticraft.oxygen_tank";
        String JADE_PLUGIN = "config.jade.plugin_galacticraft";
        String JADE_MACHINE_STATUS = "config.jade.plugin_galacticraft.machine_status";
        String JADE_SEALER_STATE = "config.jade.plugin_galacticraft.sealer_state";
        String JADE_BUBBLE_SIZE = "config.jade.plugin_galacticraft.bubble_size";
        String JADE_ROCKET_FUEL = "config.jade.plugin_galacticraft.rocket_fuel";
        String JADE_OXYGEN_TANKS = "config.jade.plugin_galacticraft.oxygen_tanks";
        String LANDING_SITE = "waypoint.galacticraft.landing_site";
    }

    interface BannerPattern {
        String ROCKET = "block.galacticraft.banner.rocket";
        String ROCKET_INVERTED = "block.galacticraft.banner.rocket_inverted";
        String ROCKET_SINISTER = "block.galacticraft.banner.rocket_sinister";
        String ROCKET_SINISTER_INVERTED = "block.galacticraft.banner.rocket_sinister_inverted";

        String CREEPER_SIDEWAYS = "block.galacticraft.banner.creeper_sideways";
        String FLOW_SIDEWAYS = "block.galacticraft.banner.flow_sideways";
        String FLOWER_SIDEWAYS = "block.galacticraft.banner.flower_sideways";
        String GLOBE_SIDEWAYS = "block.galacticraft.banner.globe_sideways";
        String GUSTER_SIDEWAYS = "block.galacticraft.banner.guster_sideways";
        String MOJANG_SIDEWAYS = "block.galacticraft.banner.mojang_sideways";
        String PIGLIN_SIDEWAYS = "block.galacticraft.banner.piglin_sideways";
        String SKULL_SIDEWAYS = "block.galacticraft.banner.skull_sideways";
    }

    interface JukeboxSong {
        String LEGACY_MARS = "jukebox_song.galacticraft.legacy_mars";
        String LEGACY_MIMAS = "jukebox_song.galacticraft.legacy_mimas";
        String LEGACY_ORBIT = "jukebox_song.galacticraft.legacy_orbit";
        String LEGACY_SPACERACE = "jukebox_song.galacticraft.legacy_spacerace";
    }

    interface Chat {
        String BED_FAIL = "chat.galacticraft.bed_fail";
        String CHAMBER_HOT = "chat.galacticraft.chamber_hot";
        String CHAMBER_OBSTRUCTED = "chat.galacticraft.chamber_obstructed";
        String CHAMBER_OCCUPIED = "chat.galacticraft.chamber_occupied";
        String CHAMBER_TOO_FAR_AWAY = "chat.galacticraft.chamber_too_far_away";
        String ROCKET_WARNING = "chat.galacticraft.rocket.warning";
        String CANNOT_EAT_IN_NO_ATMOSPHERE = "chat.galacticraft.cannot_eat_in_no_atmosphere";
        String CANNOT_EAT_WITH_MASK = "chat.galacticraft.cannot_eat_with_mask";
        String CANNOT_FEED_IN_NO_ATMOSPHERE = "chat.galacticraft.cannot_feed_in_no_atmosphere";
        String CANNOT_FEED_WITH_MASK = "chat.galacticraft.cannot_feed_with_mask";
    }

    interface Subtitles {
        String AIRLOCK_CLOSE = "subtitles.galacticraft.machine.airlock.close";
        String AIRLOCK_OPEN = "subtitles.galacticraft.machine.airlock.open";
        String AMBIENT_SCARYSCAPE = "subtitles.galacticraft.ambient.scaryscape";
        String AMBIENT_SINGLE_DRIP = "subtitles.galacticraft.ambient.single_drip";
        String ASTROMINER = "subtitles.galacticraft.entity.astrominer";
        String CHEST_UNLOCK = "subtitles.galacticraft.player.chest.unlock";
        String CIRCUIT_SCRITCH = "subtitles.galacticraft.machine.circuit.scritch";
        String MACHINE_BUZZ = "subtitles.galacticraft.machine.buzz";
        String MACHINE_WHIR = "subtitles.galacticraft.machine.whir";
        String METEOR_THROW = "subtitles.galacticraft.entity.meteor_chunk.throw";
        String OXYGEN_FAN = "subtitles.galacticraft.machine.oxygen.fan";
        String GAS_RELEASE = "subtitles.galacticraft.machine.oxygen.gas_release";
        String PARACHUTE = "subtitles.galacticraft.player.parachute";
        String ROCKET_IGNITE = "subtitles.galacticraft.entity.rocket.ignite";
        String SKELETON_BOSS_DEATH = "subtitles.galacticraft.entity.skeleton_boss.death";
        String SKELETON_BOSS_LAUGH = "subtitles.galacticraft.entity.skeleton_boss.laugh";
        String SKELETON_BOSS_OOH = "subtitles.galacticraft.entity.skeleton_boss.ooh";
        String SKELETON_BOSS_OUCH = "subtitles.galacticraft.entity.skeleton_boss.ouch";
        String SLIMELING_DEATH = "subtitles.galacticraft.entity.slimeling.death";
    }

    interface RegistryDebug {
        String DUMP = "commands.galacticraft.debug.registry.dump";
        String ID = "commands.galacticraft.debug.registry.id";
    }

    interface SetOxygen {
        String SUCCESS_SINGLE = "commands.galacticraft.oxygen.set.single";
        String SUCCESS_MULTIPLE = "commands.galacticraft.oxygen.set.multiple";
        String OXYGEN_EXISTS = "commands.galacticraft.oxygen.get.single.oxygen";
        String NO_OXYGEN_EXISTS = "commands.galacticraft.oxygen.get.single.no_oxygen";
        String FULL_OXYGEN = "commands.galacticraft.oxygen.get.area.full";
        String PARTIAL_OXYGEN = "commands.galacticraft.oxygen.get.area.partial";
        String EMPTY_OXYGEN = "commands.galacticraft.oxygen.get.area.none";
    }

    interface DimensionTp {
        String SUCCESS_MULTIPLE = "commands.galacticraft.dimensiontp.success.multiple";
        String SUCCESS_SINGLE = "commands.galacticraft.dimensiontp.success.single";
        String INVALID_PACKET = "disconnect.galacticraft.dimensiontp.invalidPacket";
    }

    interface GcHouston {
        String IN_OTHER_DIMENSION = "commands.galacticraft.gchouston.cannot_detect_signal";
        String CONFIRMATION = "commands.galacticraft.gchouston.confirm";
        String IN_OVERWORLD = "commands.galacticraft.gchouston.on_earth_already";
        String SUCCESS = "commands.galacticraft.gchouston.success";
    }

    interface Config {
        String TITLE = "config.galacticraft.title";
        String RESET = "config.galacticraft.reset";

        String CLIENT = "config.galacticraft.client";
        String SQUARE_CANNED_FOOD = "config.galacticraft.client.square_canned_food";
        String FLUID_CANISTER_CAPACITY = "config.galacticraft.misc.fluid_canister_capacity";
        String OXYGEN_HUD_CORNER = "config.galacticraft.client.oxygen_hud_corner";
        String OXYGEN_HUD_CORNER_DESC = "config.galacticraft.client.oxygen_hud_corner.description";
        String OXYGEN_HUD_X = "config.galacticraft.client.oxygen_hud_x";
        String OXYGEN_HUD_Y = "config.galacticraft.client.oxygen_hud_y";
        String SKYBOX = "config.galacticraft.client.skybox";
        String PLAYER = "config.galacticraft.player";

        String COMMANDS = "config.galacticraft.commands";
        String ENABLE_GC_HOUSTON = "config.galacticraft.commands.enable_gc_houston";

        String MISC = "config.galacticraft.misc";
        String CREATIVE = "config.galacticraft.misc.creative";
        String ENABLE_CREATIVE_GEARINV = "config.galacticraft.misc.creative.enable_gearinv";
        String DISABLE_SPACE_STATION_CREATION = "config.galacticraft.misc.disable_space_station_creation";
        String SPACE_STATION_ALLOWED_BODIES = "config.galacticraft.misc.space_station_allowed_bodies";
        String SPACE_STATION_ALLOWED_BODIES_DESC = "config.galacticraft.misc.space_station_allowed_bodies.description";
        String SPACE_STATION_SHARED_BODIES = "config.galacticraft.misc.space_station_shared_bodies";
        String SPACE_STATION_SHARED_BODIES_DESC = "config.galacticraft.misc.space_station_shared_bodies.description";

        String DEBUG = "config.galacticraft.debug";
        String DEBUG_LOGGING = "config.galacticraft.debug.logging";

        String ENERGY = "config.galacticraft.energy";

        String WIRES = "config.galacticraft.energy.wires";
        String WIRE_ENERGY_TRANSFER_LIMIT = "config.galacticraft.energy.wires.transfer_limit";
        String HEAVY_WIRE_ENERGY_TRANSFER_LIMIT = "config.galacticraft.energy.wires.heavy_transfer_limit";

        String MACHINES = "config.galacticraft.energy.machines";
        String ENERGY_STORAGE_SIZE = "config.galacticraft.energy.machines.energy_storage_size";
        String ENERGY_STORAGE_MODULE_STORAGE_SIZE = "config.galacticraft.energy.machines.energy_storage_module_storage_size";
        String COAL_GENERATOR_ENERGY_PRODUCTION_RATE = "config.galacticraft.energy.machines.coal_generator_energy_production_rate";
        String SOLAR_PANEL_ENERGY_PRODUCTION_RATE = "config.galacticraft.energy.machines.solar_panel_energy_production_rate";
        String CIRCUIT_FABRICATOR_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.circuit_fabricator_energy_consumption_rate";
        String ELECTRIC_COMPRESSOR_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.electric_compressor_energy_consumption_rate";
        String ELECTRIC_FURNACE_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.electric_furnace_energy_consumption_rate";
        String ELECTRIC_ARC_FURNACE_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.electric_arc_furnace_energy_consumption_rate";
        String ELECTRIC_ARC_FURNACE_BONUS_CHANCE = "config.galacticraft.energy.machines.electric_arc_furnace_bonus_chance";
        String OXYGEN_COLLECTOR_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.oxygen_collector_energy_consumption_rate";
        String OXYGEN_COMPRESSOR_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.oxygen_compressor_energy_consumption_rate";
        String OXYGEN_SEALER_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.oxygen_sealer_energy_consumption_rate";
        String OXYGEN_SEALER_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.energy.machines.oxygen_sealer_oxygen_consumption_rate";
        String OXYGEN_SEALER_UNSEALED_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.energy.machines.oxygen_sealer_unsealed_oxygen_consumption_rate";
        String MAX_SEALING_POWER = "config.galacticraft.machines.max_sealing_power";
        String REFINERY_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.refinery_energy_consumption_rate";
        String FUEL_LOADER_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.fuel_loader_energy_consumption_rate";
        String FOOD_CANNER_ENERGY_CONSUMPTION_RATE = "config.galacticraft.energy.machines.food_canner_energy_consumption_rate";

        String LIFE_SUPPORT = "config.galacticraft.lifesupport";
        String SMALL_OXYGEN_TANK_CAPACITY = "config.galacticraft.lifesupport.oxygen_tank_capacity.small";
        String MEDIUM_OXYGEN_TANK_CAPACITY = "config.galacticraft.lifesupport.oxygen_tank_capacity.medium";
        String LARGE_OXYGEN_TANK_CAPACITY = "config.galacticraft.lifesupport.oxygen_tank_capacity.large";
        String PLAYER_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.lifesupport.oxygen_consumption_rate.player";
        String WOLF_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.lifesupport.oxygen_consumption_rate.wolf";
        String CAT_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.lifesupport.oxygen_consumption_rate.cat";
        String PARROT_OXYGEN_CONSUMPTION_RATE = "config.galacticraft.lifesupport.oxygen_consumption_rate.parrot";
        String CANNOT_EAT_IN_NO_ATMOSPHERE = "config.galacticraft.lifesupport.cannot_eat_in_no_atmosphere";
        String CANNOT_EAT_WITH_MASK = "config.galacticraft.lifesupport.cannot_eat_with_mask";

        String ROCKETS = "config.galacticraft.rockets";
        String GC4_ROCKET_FUEL_MODE = "config.galacticraft.rockets.gc4_fuel_mode";
        String GC4_ROCKET_FUEL_MODE_DESC = "config.galacticraft.rockets.gc4_fuel_mode.desc";
        String ROCKET_FUEL_TANK_CAPACITY = "config.galacticraft.rockets.fuel_tank_capacity";
        String ROCKET_FUEL_TANK_CAPACITY_DESC = "config.galacticraft.rockets.fuel_tank_capacity.desc";
        String ROCKET_BURN_TICKS_PER_BUCKET = "config.galacticraft.rockets.burn_ticks_per_bucket";
        String ROCKET_BURN_TICKS_PER_BUCKET_DESC = "config.galacticraft.rockets.burn_ticks_per_bucket.desc";
        String REFINERY_OIL_TO_FUEL_RATIO = "config.galacticraft.rockets.refinery_oil_to_fuel_ratio";
        String REFINERY_OIL_TO_FUEL_RATIO_DESC = "config.galacticraft.rockets.refinery_oil_to_fuel_ratio.desc";

        String DIFFICULTY = "config.galacticraft.difficulty";
        String METEOR_SPAWN_MULTIPLIER = "config.galacticraft.difficulty.meteor_spawn_multiplier";
        String EVOLVE_MOBS_IN_SPACE = "config.galacticraft.difficulty.evolve_mobs_in_space";
        String EVOLVE_MOBS_IN_SPACE_DESC = "config.galacticraft.difficulty.evolve_mobs_in_space.desc";
        String EVOLVED_HEALTH_MULTIPLIER = "config.galacticraft.difficulty.evolved_health_multiplier";
        String EVOLVED_HEALTH_MULTIPLIER_DESC = "config.galacticraft.difficulty.evolved_health_multiplier.desc";
        String METEORS_ENABLED = "config.galacticraft.difficulty.meteors_enabled";
        String METEORS_ENABLED_DESC = "config.galacticraft.difficulty.meteors_enabled.desc";
        String METEOR_IMPACT_BLOCK_DAMAGE = "config.galacticraft.difficulty.meteor_impact_block_damage";
        String METEOR_IMPACT_BLOCK_DAMAGE_DESC = "config.galacticraft.difficulty.meteor_impact_block_damage.desc";
        String METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS = "config.galacticraft.difficulty.meteor_impact_block_damage_exceptions";
        String METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS_DESC = "config.galacticraft.difficulty.meteor_impact_block_damage_exceptions.desc";
        String METEOR_MAX_CRATER_RADIUS = "config.galacticraft.difficulty.meteor_max_crater_radius";
        String METEOR_MAX_CRATER_RADIUS_DESC = "config.galacticraft.difficulty.meteor_max_crater_radius.desc";
        String BOSS_HEALTH_MODIFIER = "config.galacticraft.difficulty.dungeon_boss_health_multiplier";
        String BOSS_HEALTH_MODIFIER_DESC = "config.galacticraft.difficulty.dungeon_boss_health_multiplier.desc";

        String MOON_SURFACE_SHADER_STRENGTH = "config.galacticraft.client.moon_surface_shader_strength";
        String JUPITER_VOLUMETRIC_CLOUDS = "config.galacticraft.client.jupiter_volumetric_clouds";
        String JUPITER_CLOUD_RESOLUTION_DIVISOR = "config.galacticraft.client.jupiter_cloud_resolution_divisor";
        String VOLCANO_CAMERA_SHAKE = "config.galacticraft.client.volcano_camera_shake";
        String ASTRO_MINER_MAX = "config.galacticraft.misc.astro_miner_max";
        String TELESCOPE_REQUIRED_FOR_TRAVEL = "config.galacticraft.rockets.telescope_required_for_travel";
        String METEOR_SHOWERS = "config.galacticraft.difficulty.meteor_showers";
        String METEOR_SPORADIC_INTERVAL = "config.galacticraft.difficulty.meteor_sporadic_interval";
        String METEOR_SHOWER_MEAN_INTERVAL = "config.galacticraft.difficulty.meteor_shower_mean_interval";
        String METEOR_SHOWER_MIN_DURATION = "config.galacticraft.difficulty.meteor_shower_min_duration";
        String METEOR_SHOWER_MAX_DURATION = "config.galacticraft.difficulty.meteor_shower_max_duration";
        String METEOR_SHOWER_INTENSITY = "config.galacticraft.difficulty.meteor_shower_intensity";
        String METEOR_SHOWER_PEAK_MULTIPLIER = "config.galacticraft.difficulty.meteor_shower_peak_multiplier";
        String METEOR_MAX_CONCURRENT = "config.galacticraft.difficulty.meteor_max_concurrent";
        String METEOR_FRAGMENTATION = "config.galacticraft.difficulty.meteor_fragmentation";
        String DUST_STORMS = "config.galacticraft.difficulty.dust_storms";
        String DUST_STORMS_ENABLED = "config.galacticraft.difficulty.dust_storms_enabled";
        String DUST_STORM_MEAN_INTERVAL = "config.galacticraft.difficulty.dust_storm_mean_interval";
        String DUST_STORM_MIN_DURATION = "config.galacticraft.difficulty.dust_storm_min_duration";
        String DUST_STORM_MAX_DURATION = "config.galacticraft.difficulty.dust_storm_max_duration";
        String DUST_STORM_INTENSITY = "config.galacticraft.difficulty.dust_storm_intensity";
        String DUST_STORM_DAMAGE = "config.galacticraft.difficulty.dust_storm_damage";
        String DUST_STORM_SOLAR_PENALTY = "config.galacticraft.difficulty.dust_storm_solar_penalty";
        String MACHINE_DUST_ENABLED = "config.galacticraft.difficulty.machine_dust_enabled";
        String TERRAIN_DUST_ENABLED = "config.galacticraft.difficulty.terrain_dust_enabled";
        String SOLAR_FLARES = "config.galacticraft.difficulty.solar_flares";
        String SOLAR_FLARES_ENABLED = "config.galacticraft.difficulty.solar_flares_enabled";
        String SOLAR_FLARE_MEAN_INTERVAL = "config.galacticraft.difficulty.solar_flare_mean_interval";
        String SOLAR_FLARE_MIN_DURATION = "config.galacticraft.difficulty.solar_flare_min_duration";
        String SOLAR_FLARE_MAX_DURATION = "config.galacticraft.difficulty.solar_flare_max_duration";
        String SOLAR_FLARE_INTENSITY = "config.galacticraft.difficulty.solar_flare_intensity";
        String SOLAR_FLARE_DAMAGE = "config.galacticraft.difficulty.solar_flare_damage";
        String VOLCANOES = "config.galacticraft.difficulty.volcanoes";
        String VOLCANO_ERUPTIONS_ENABLED = "config.galacticraft.difficulty.volcano_eruptions_enabled";
        String VOLCANO_INTERVAL_SCALE = "config.galacticraft.difficulty.volcano_interval_scale";
        String VOLCANO_BLOCK_DAMAGE = "config.galacticraft.difficulty.volcano_block_damage";
    }

    interface Galaxy {
        String MILKY_WAY = "galaxy.galacticraft.milky_way.name";
        String MILKY_WAY_DESCRIPTION = "galaxy.galacticraft.milky_way.description";
    }

    interface Keybindings {
        String ROCKET_INVENTORY = "key.galacticraft.rocket.inventory";
        String OPEN_CELESTIAL_SCREEN = "key.galacticraft.open_celestial_screen";
        String SENSOR_GLASSES_MODE = "key.galacticraft.sensor_glasses_mode";
        String BURROWER_TUNNEL = "key.galacticraft.burrower_tunnel";
        String ROCKET_LANDING = "key.galacticraft.rocket.landing";
        String MOVE_OXYGEN_HUD = "key.galacticraft.move_oxygen_hud";
    }

    interface Items {
        String EMPTY_CAN = "item.galacticraft.empty_can";
        String CANNED_FOOD_TEMPLATE = "item.galacticraft.canned_food.template";

        String FLUID_CANISTER_FILLED = "item.galacticraft.fluid_canister.filled";
        String FLUID_CANISTER_INFINITE = "item.galacticraft.fluid_canister.infinite";
        String TEAM_FLAG = "item.galacticraft.team_flag";
        String TEAM_FLAG_OF = "item.galacticraft.team_flag.of";
    }

    interface CelestialBody {
        String SOL_DESC = "star.galacticraft.sol.description";
        String SOL = "star.galacticraft.sol";

        String ASTEROID_DESC = "planet.galacticraft.asteroid.description";
        String ASTEROID = "planet.galacticraft.asteroid";
        String EARTH_DESC = "planet.galacticraft.earth.description";
        String EARTH = "planet.galacticraft.earth";
        String JUPITER_DESC = "planet.galacticraft.jupiter.description";
        String JUPITER = "planet.galacticraft.jupiter";
        String MARS_DESC = "planet.galacticraft.mars.description";
        String MARS = "planet.galacticraft.mars";
        String MERCURY_DESC = "planet.galacticraft.mercury.description";
        String MERCURY = "planet.galacticraft.mercury";
        String MOON_DESC = "planet.galacticraft.moon.description";
        String MOON = "planet.galacticraft.moon";
        String NEPTUNE_DESC = "planet.galacticraft.neptune.description";
        String NEPTUNE = "planet.galacticraft.neptune";
        String SATURN_DESC = "planet.galacticraft.saturn.description";
        String SATURN = "planet.galacticraft.saturn";
        String URANUS_DESC = "planet.galacticraft.uranus.description";
        String URANUS = "planet.galacticraft.uranus";
        String VENUS_DESC = "planet.galacticraft.venus.description";
        String VENUS = "planet.galacticraft.venus";
        String SATELLITE = "ui.galacticraft.satellite";
        String SATELLITES = "ui.galacticraft.satellites";
        String SATELLITE_DESC = "ui.galacticraft.satellite.description";
    }

    interface Tooltip {
        String CREATIVE_ONLY = "tooltip.galacticraft.creative_only";
        String TEAM_FLAG_UNCLAIMED = "tooltip.galacticraft.team_flag.unclaimed";
        String ENERGY_REMAINING = "tooltip.galacticraft.energy_remaining";
        String INFINITE = "tooltip.galacticraft.infinite";
        String OXYGEN_REMAINING = "tooltip.galacticraft.oxygen_remaining";
        String PRESS_SHIFT = "tooltip.galacticraft.press_shift";
        String STANDARD_WRENCH = "tooltip.galacticraft.standard_wrench";
        String TIME_UNTIL_COOL = "tooltip.galacticraft.time_until_cool";
        String SECONDS_UNIT = "tooltip.galacticraft.seconds_unit";
        String INCORRECT_NUMBER_OF_SLOTS = "tooltip.galacticraft.incorrect_number_of_slots";
        String JEI_NOT_INSTALLED_ON_SERVER = "jei.tooltip.error.recipe.transfer.no.server";

        String FLUID_CANISTER_EMPTY = "tooltip.galacticraft.fluid_canister.empty";
        String FLUID_CANISTER_FLUID_INFO = "tooltip.galacticraft.fluid_canister.fluid_info";
        String FLUID_CANISTER_LOX = "tooltip.galacticraft.fluid_canister.lox";
    }

    interface Gas {
        String GAS = "fluid_type.galacticraft.gas";
        String ARGON = "gas.galacticraft.argon";
        String CARBON_DIOXIDE = "gas.galacticraft.carbon_dioxide";
        String CARBON_MONOXIDE = "gas.galacticraft.carbon_monoxide";
        String HELIUM = "gas.galacticraft.helium";
        String HYDROGEN = "gas.galacticraft.hydrogen";
        String HYDROGEN_DEUTERIUM_OXIDE = "gas.galacticraft.hydrogen_deuterium_oxide";
        String IODINE = "gas.galacticraft.iodine";
        String KRYPTON = "gas.galacticraft.krypton";
        String METHANE = "gas.galacticraft.methane";
        String METHANE_FLUID = "fluid.galacticraft.methane";
        String NEON = "gas.galacticraft.neon";
        String NITRIC_OXIDE = "gas.galacticraft.nitric_oxide";
        String NITROGEN = "gas.galacticraft.nitrogen";
        String NITROGEN_DIOXIDE = "gas.galacticraft.nitrogen_dioxide";
        String NITROUS_OXIDE = "gas.galacticraft.nitrous_oxide";
        String OXYGEN = "gas.galacticraft.oxygen";
        String OZONE = "gas.galacticraft.ozone";
        String WATER_VAPOR = "gas.galacticraft.water_vapor";
        String XENON = "gas.galacticraft.xenon";
    }

    interface SpaceRace {
        String SPACE_RACE_MANAGER = "ui.galacticraft.space_race_manager";
        String ADD_PLAYERS = "ui.galacticraft.space_race_manager.add_players";
        String BACK = "ui.galacticraft.space_race_manager.back";
        String BUTTON = "ui.galacticraft.space_race_manager.button";
        String BUTTON_2 = "ui.galacticraft.space_race_manager.button_2";
        String COMING_SOON = "ui.galacticraft.space_race_manager.coming_soon";
        String EXIT = "ui.galacticraft.space_race_manager.exit";
        String GLOBAL_STATS = "ui.galacticraft.space_race_manager.global_stats";
        String GLOBAL_STATS_ERROR = "ui.galacticraft.space_race_manager.global_stats.error";
        String GLOBAL_STATS_NOT_CONFIGURED = "ui.galacticraft.space_race_manager.global_stats.not_configured";
        String GLOBAL_STATS_SOURCE = "ui.galacticraft.space_race_manager.global_stats.source";
        String LOADING = "ui.galacticraft.space_race_manager.loading";
        String REFRESH = "ui.galacticraft.space_race_manager.refresh";
        String REMOVE_PLAYERS = "ui.galacticraft.space_race_manager.remove_players";
        String SERVER_STATS = "ui.galacticraft.space_race_manager.server_stats";
        String SERVER_STATS_SUMMARY = "ui.galacticraft.space_race_manager.server_stats.summary";
        String FLAG_CONFIRM = "ui.galacticraft.space_race_manager.flag.confirm";
        String FLAG_CONFIRM_MESSAGE = "ui.galacticraft.space_race_manager.flag.confirm.message";
        String CUSTOMIZE_FLAG = "ui.galacticraft.space_race_manager.customize_flag";
        String DRAG_AND_DROP_FLAG = "ui.galacticraft.space_race_manager.drap_and_drop_flag";
        String SELECT_FLAG = "ui.galacticraft.space_race_manager.select_flag";
        String FLAG_REQUIREMENTS = "ui.galacticraft.space_race_manager.flag.requirements";
        String FLAG_INVALID_SIZE = "ui.galacticraft.space_race_manager.flag.invalid_size";
        String FLAG_READ_ERROR = "ui.galacticraft.space_race_manager.flag.read_error";
        String FLAG_PICKER_ERROR = "ui.galacticraft.space_race_manager.flag.picker_error";
        String DRAW_FLAG = "ui.galacticraft.space_race_manager.flag.draw";
        String FLAG_DRAW_HINT = "ui.galacticraft.space_race_manager.flag.draw_hint";
        String FLAG_TOOL_PENCIL = "ui.galacticraft.space_race_manager.flag.tool.pencil";
        String FLAG_TOOL_LINE = "ui.galacticraft.space_race_manager.flag.tool.line";
        String FLAG_TOOL_RECTANGLE = "ui.galacticraft.space_race_manager.flag.tool.rectangle";
        String FLAG_TOOL_ELLIPSE = "ui.galacticraft.space_race_manager.flag.tool.ellipse";
        String FLAG_TOOL_FILL = "ui.galacticraft.space_race_manager.flag.tool.fill";
        String FLAG_TOOL_PICKER = "ui.galacticraft.space_race_manager.flag.tool.picker";
        String FLAG_HINT_PENCIL = "ui.galacticraft.space_race_manager.flag.hint.pencil";
        String FLAG_HINT_LINE = "ui.galacticraft.space_race_manager.flag.hint.line";
        String FLAG_HINT_RECTANGLE = "ui.galacticraft.space_race_manager.flag.hint.rectangle";
        String FLAG_HINT_ELLIPSE = "ui.galacticraft.space_race_manager.flag.hint.ellipse";
        String FLAG_HINT_FILL = "ui.galacticraft.space_race_manager.flag.hint.fill";
        String FLAG_HINT_PICKER = "ui.galacticraft.space_race_manager.flag.hint.picker";
        String FLAG_BRUSH_SIZE = "ui.galacticraft.space_race_manager.flag.brush_size";
        String FLAG_FILLED_SHAPES = "ui.galacticraft.space_race_manager.flag.filled_shapes";
        String FLAG_MIRROR_X = "ui.galacticraft.space_race_manager.flag.mirror_x";
        String FLAG_MIRROR_Y = "ui.galacticraft.space_race_manager.flag.mirror_y";
        String FLAG_GRID = "ui.galacticraft.space_race_manager.flag.grid";
        String FLAG_SWAP = "ui.galacticraft.space_race_manager.flag.swap";
        String FLAG_PRIMARY = "ui.galacticraft.space_race_manager.flag.primary";
        String FLAG_SECONDARY = "ui.galacticraft.space_race_manager.flag.secondary";
        String FLAG_HEX = "ui.galacticraft.space_race_manager.flag.hex";
        String FLAG_UNDO_SHORTCUT = "ui.galacticraft.space_race_manager.flag.undo_shortcut";
        String FLAG_REDO = "ui.galacticraft.space_race_manager.flag.redo";
        String FLAG_REDO_SHORTCUT = "ui.galacticraft.space_race_manager.flag.redo_shortcut";
        String FLAG_PATTERNS = "ui.galacticraft.space_race_manager.flag.patterns";
        String FLAG_PATTERNS_TITLE = "ui.galacticraft.space_race_manager.flag.patterns.title";
        String FLAG_PATTERNS_HINT = "ui.galacticraft.space_race_manager.flag.patterns.hint";
        String FLAG_PATTERN_PREFIX = "ui.galacticraft.space_race_manager.flag.pattern.";
        String FLAG_TOOL_ERASER = "ui.galacticraft.space_race_manager.flag.tool.eraser";
        String FLAG_HINT_ERASER = "ui.galacticraft.space_race_manager.flag.hint.eraser";
        String FLAG_TAB_COLORS = "ui.galacticraft.space_race_manager.flag.tab.colors";
        String FLAG_TAB_LAYERS = "ui.galacticraft.space_race_manager.flag.tab.layers";
        String FLAG_LAYER_ADD = "ui.galacticraft.space_race_manager.flag.layer.add";
        String FLAG_LAYER_DUPLICATE = "ui.galacticraft.space_race_manager.flag.layer.duplicate";
        String FLAG_LAYER_DELETE = "ui.galacticraft.space_race_manager.flag.layer.delete";
        String FLAG_LAYER_UP = "ui.galacticraft.space_race_manager.flag.layer.up";
        String FLAG_LAYER_DOWN = "ui.galacticraft.space_race_manager.flag.layer.down";
        String FLAG_LAYER_MERGE = "ui.galacticraft.space_race_manager.flag.layer.merge";
        String FLAG_LAYER_VISIBILITY = "ui.galacticraft.space_race_manager.flag.layer.visibility";
        String FLAG_LAYER_BACKGROUND = "ui.galacticraft.space_race_manager.flag.layer.background";
        String FLAG_LAYER_NAME = "ui.galacticraft.space_race_manager.flag.layer.name";
        String FLAG_LAYER_COPY = "ui.galacticraft.space_race_manager.flag.layer.copy";
        String FLAG_CRAFT_HINT = "ui.galacticraft.space_race_manager.flag.craft_hint";
        String FLAG_UNDO = "ui.galacticraft.space_race_manager.flag.undo";
        String FLAG_USE = "ui.galacticraft.space_race_manager.flag.use";
        String FLAG_SAVE_ERROR = "ui.galacticraft.space_race_manager.flag.save_error";
        String TEAM_COLOR_1 = "ui.galacticraft.space_race_manager.team_color_1";
        String TEAM_COLOR_2 = "ui.galacticraft.space_race_manager.team_color_2";
        String TEAM_COLOR_3 = "ui.galacticraft.space_race_manager.team_color_3";
        String RED = "ui.galacticraft.space_race_manager.color.red";
        String GREEN = "ui.galacticraft.space_race_manager.color.green";
        String BLUE = "ui.galacticraft.space_race_manager.color.blue";
    }

    interface SolarPanel {
        String ATMOSPHERIC_INTERFERENCE = "ui.galacticraft.machine.solar_panel.atmospheric_interference";
        String BLOCKED = "ui.galacticraft.machine.solar_panel.blocked";
        String DAY = "ui.galacticraft.machine.solar_panel.day";
        String MISSING_SOURCE = "ui.galacticraft.machine.solar_panel.missing_source";
        String NIGHT = "ui.galacticraft.machine.solar_panel.night";
        String OVERCAST = "ui.galacticraft.machine.solar_panel.overcast";
        String STORMY = "ui.galacticraft.machine.solar_panel.stormy";
        String LIGHT_SOURCE = "ui.galacticraft.machine.solar_panel.source";
        String LIGHT_SOURCE_MOON = "ui.galacticraft.machine.solar_panel.source.moon";
        String LIGHT_SOURCE_EARTH = "ui.galacticraft.machine.solar_panel.source.earth";
        String LIGHT_SOURCE_NONE = "ui.galacticraft.machine.solar_panel.source.none";
        String LIGHT_SOURCE_RAIN = "ui.galacticraft.machine.solar_panel.source.rain";
        String LIGHT_SOURCE_THUNDER = "ui.galacticraft.machine.solar_panel.source.thunder";
        String LIGHT_SOURCE_SUN = "ui.galacticraft.machine.solar_panel.source.sun";
        String STATUS = "ui.galacticraft.machine.solar_panel.status";
        String STRENGTH = "ui.galacticraft.machine.solar_panel.strength";
    }

    interface MachineStatus {
        String GENERATING = "ui.galacticraft.status.generating";
        String NO_FUEL = "ui.galacticraft.status.no_fuel";
        String WARMING_UP = "ui.galacticraft.status.warming_up";
        String COOLING_DOWN = "ui.galacticraft.status.cooling_down";
        String PARTIALLY_GENERATING = "ui.galacticraft.status.partially_generating";
        String NOT_GENERATING = "ui.galacticraft.status.not_generating";
        String BLOCKED = "ui.galacticraft.status.blocked";
        String FABRICATING = "ui.galacticraft.status.fabricating";
        String COMPRESSING = "ui.galacticraft.status.compressing";
        String SMELTING = "ui.galacticraft.status.smelting";
        String NOT_ENOUGH_OXYGEN = "ui.galacticraft.status.not_enough_oxygen";
        String COLLECTING = "ui.galacticraft.status.collecting";
        String COMPRESSING_OXYGEN = "ui.galacticraft.status.compressing_oxygen";
        String DECOMPRESSING = "ui.galacticraft.status.decompressing";
        String MISSING_OXYGEN_TANK = "ui.galacticraft.status.missing_oxygen_tank";
        String OXYGEN_TANK_FULL = "ui.galacticraft.status.oxygen_tank_full";
        String EMPTY_OXYGEN_TANK = "ui.galacticraft.status.empty_oxygen_tank";
        String ALREADY_SEALED = "ui.galacticraft.status.already_sealed";
        String AREA_TOO_LARGE = "ui.galacticraft.status.area_too_large";
        String SEALED = "ui.galacticraft.status.sealed";
        String DISTRIBUTING = "ui.galacticraft.status.distributing";
        String TERRAFORMING = "ui.galacticraft.status.terraforming";
        String BUBBLE_EXPANDING = "ui.galacticraft.status.bubble_expanding";
        String TERRAFORMER_DISABLED = "ui.galacticraft.status.terraformer_disabled";
        String NOT_ENOUGH_WATER = "ui.galacticraft.status.not_enough_water";
        String NOT_ENOUGH_BONE_MEAL = "ui.galacticraft.status.not_enough_bone_meal";
        String NOT_ENOUGH_SEEDS = "ui.galacticraft.status.not_enough_seeds";
        String NOT_ENOUGH_SAPLINGS = "ui.galacticraft.status.not_enough_saplings";
        String NO_VALID_TREE_BLOCKS = "ui.galacticraft.status.no_valid_tree_blocks";
        String NO_VALID_GRASS_BLOCKS = "ui.galacticraft.status.no_valid_grass_blocks";
        String REFINING = "ui.galacticraft.status.refining";
        String MISSING_OIL = "ui.galacticraft.status.missing_oil";
        String FUEL_TANK_FULL = "ui.galacticraft.status.fuel_tank_full";
        String PREPARING = "ui.galacticraft.status.preparing";
        String LOADING = "ui.galacticraft.status.loading";
        String NOT_ENOUGH_FUEL = "ui.galacticraft.status.not_enough_fuel";
        String NO_ROCKET = "ui.galacticraft.status.no_rocket";
        String ROCKET_IS_FULL = "ui.galacticraft.status.rocket_is_full";
        String CANNING = "ui.galacticraft.status.canning";
        String TRANSFERRING_CAN = "ui.galacticraft.status.transferring_can";
        String NO_FOOD = "ui.galacticraft.status.no_food";
        String MISSING_EMPTY_CAN = "ui.galacticraft.status.missing_empty_can";
    }

    interface CelestialSelection {
        String BACK = "ui.galacticraft.celestialselection.back";
        String CANCEL = "ui.galacticraft.celestialselection.cancel";
        String CATALOG = "ui.galacticraft.celestialselection.catalog";
        String SYSTEMS = "ui.galacticraft.celestialselection.systems";
        String LAUNCH = "ui.galacticraft.celestialselection.launch";
        String RENAME = "ui.galacticraft.celestialselection.rename";
        String TIER = "ui.galacticraft.celestialselection.tier";
        String ASSIGN_NAME = "ui.galacticraft.celestialselection.assign_name";
        String APPLY = "ui.galacticraft.celestialselection.apply";
        String EXIT = "ui.galacticraft.celestialselection.exit";
        String SELECT_SS = "ui.galacticraft.celestialselection.select_ss";
        String SS_OWNER = "ui.galacticraft.celestialselection.ss_owner";
        String CAN_CREATE_SPACE_STATION = "ui.galacticraft.celestialselection.can_create_space_station";
        String CANNOT_CREATE_SPACE_STATION = "ui.galacticraft.celestialselection.cannot_create_space_station";
        String CREATE_SPACE_STATION = "ui.galacticraft.celestialselection.create_ss";
        String DAY_NIGHT_CYCLE = "ui.galacticraft.celestialselection.day_night_cycle";
        String SURFACE_GRAVITY = "ui.galacticraft.celestialselection.surface_gravity";
        String SURFACE_COMPOSITION = "ui.galacticraft.celestialselection.surface_composition";
        String ATMOSPHERE = "ui.galacticraft.celestialselection.atmosphere";
        String MEAN_SURFACE_TEMP = "ui.galacticraft.celestialselection.mean_surface_temp";

        String CLICK_AGAIN = "ui.galacticraft.celestialselection.click_again";
        String CLICK_AGAIN_MOONS = "ui.galacticraft.celestialselection.click_again.moons";
        String CLICK_AGAIN_SATELLITES = "ui.galacticraft.celestialselection.click_again.satellites";
        String CLICK_AGAIN_MOONS_AND_SATELLITES = "ui.galacticraft.celestialselection.click_again.moons_and_satellites";
    }

    interface Ui {
        String SENSOR_ADVANCED = "ui.galacticraft.sensor.advanced";
        String SENSOR_ADVANCED_ON = "ui.galacticraft.sensor.advanced_on";
        String SENSOR_ADVANCED_OFF = "ui.galacticraft.sensor.advanced_off";
        String CONE = "ui.galacticraft.cone";
        String BODY = "ui.galacticraft.body";
        String FINS = "ui.galacticraft.fins";
        String BOOSTER = "ui.galacticraft.booster";
        String ENGINE = "ui.galacticraft.engine";
        String UPGRADE = "ui.galacticraft.upgrade";
        String COLOR = "ui.galacticraft.color";
        String LAUNCH_PAD_ADDRESS = "ui.galacticraft.launch_pad.address";
        String LAUNCH_PAD_DESTINATION = "ui.galacticraft.launch_pad.destination";
        String LAUNCH_PAD_ROUTING = "ui.galacticraft.launch_pad.routing";
        String LAUNCH_PAD_SAVE = "ui.galacticraft.launch_pad.save";
        String LAUNCH_PAD_ROUTE_READY = "ui.galacticraft.launch_pad.route_ready";
        String LAUNCH_PAD_ROUTE_UNAVAILABLE = "ui.galacticraft.launch_pad.route_unavailable";
        String CARGO_ROCKET_ALREADY_FLYING = "ui.galacticraft.cargo_rocket.already_flying";
        String CARGO_ROCKET_DESTINATION_BLOCKED = "ui.galacticraft.cargo_rocket.destination_blocked";
        String CARGO_ROCKET_DESTINATION_UNAVAILABLE = "ui.galacticraft.cargo_rocket.destination_unavailable";
        String CARGO_ROCKET_NO_FUEL = "ui.galacticraft.cargo_rocket.no_fuel";
        String CARGO_ROCKET_NO_PAD = "ui.galacticraft.cargo_rocket.no_pad";
        String CARGO_ROCKET_NO_ROUTE = "ui.galacticraft.cargo_rocket.no_route";
        String CARGO_ROCKET_TELEPORT_FAILED = "ui.galacticraft.cargo_rocket.teleport_failed";
        String BUGGY_FUEL = "ui.galacticraft.buggy.fuel";
        String BUGGY_FUEL_PERCENT = "ui.galacticraft.buggy.fuel_percent";

        String AIRLOCK_REDSTONE_SIGNAL = "ui.galacticraft.airlock.redstone_signal";
        String AIRLOCK_OWNER = "ui.galacticraft.airlock.owner";
        String AIRLOCK_PLAYER_DISTANCE = "ui.galacticraft.airlock.player_distance";
        String AIRLOCK_DISTANCE_1 = "ui.galacticraft.airlock.distance.1";
        String AIRLOCK_DISTANCE_2 = "ui.galacticraft.airlock.distance.2";
        String AIRLOCK_DISTANCE_5 = "ui.galacticraft.airlock.distance.5";
        String AIRLOCK_DISTANCE_10 = "ui.galacticraft.airlock.distance.10";
        String AIRLOCK_PLAYER_NAME = "ui.galacticraft.airlock.player_name";
        String AIRLOCK_INVERT_SELECTION = "ui.galacticraft.airlock.invert_selection";
        String AIRLOCK_HORIZONTAL_MODE = "ui.galacticraft.airlock.horizontal_mode";
        String AIRLOCK_STATUS = "ui.galacticraft.airlock.status";
        String AIRLOCK_OPEN = "ui.galacticraft.airlock.open";
        String AIRLOCK_CLOSED = "ui.galacticraft.airlock.closed";

        String OXYGEN_COMPRESSOR_DECOMPRESSOR_TITLE = "ui.galacticraft.oxygen_compressor.decompressor_mode";
        String BUBBLE_CURRENT_SIZE = "ui.galacticraft.bubble_distributor.current_size";
        String BUBBLE_NOT_VISIBLE = "ui.galacticraft.bubble_distributor.not_visible";
        String BUBBLE_TARGET_SIZE = "ui.galacticraft.bubble_distributor.size";
        String BUBBLE_VISIBLE = "ui.galacticraft.bubble_distributor.visible";
        String TERRAFORMER_ENABLE_TREES = "ui.galacticraft.terraformer.enable_trees";
        String TERRAFORMER_DISABLE_TREES = "ui.galacticraft.terraformer.disable_trees";
        String TERRAFORMER_ENABLE_GRASS = "ui.galacticraft.terraformer.enable_grass";
        String TERRAFORMER_DISABLE_GRASS = "ui.galacticraft.terraformer.disable_grass";
        String TERRAFORMER_BUBBLE_VISIBLE = "ui.galacticraft.terraformer.bubble_visible";

        String COLLECTING = "ui.galacticraft.machine.collecting";
        String CURRENT_OXYGEN = "ui.galacticraft.machine.current_oxygen";
        String GJT = "ui.galacticraft.machine.gj_per_t";
        String MILLIBUCKETS = "ui.galacticraft.machine.millibuckets";
        String MAX_OXYGEN = "ui.galacticraft.machine.max_oxygen";
        String MACHINE_STATUS = "ui.galacticraft.machine.status";
        String SEALER_RECHECK = "ui.galacticraft.machine.sealer_recheck";
        String MACHINE_ONLINE = "ui.galacticraft.machine.online";
        String MACHINE_OFFLINE = "ui.galacticraft.machine.offline";
        String MACHINE_NO_POWER = "ui.galacticraft.machine.no_power";
        String MACHINE_POWER = "ui.galacticraft.machine.power";
        String RADAR_ARRAY = "ui.galacticraft.radar.array";
        String RADAR_TRACK_COUNT = "ui.galacticraft.radar.track_count";
        String RADAR_NORTH = "ui.galacticraft.radar.north";
        String RADAR_RANGE = "ui.galacticraft.radar.range";
        String RADAR_SCAN_STATUS = "ui.galacticraft.radar.scan_status";
        String RADAR_CONNECT_ENERGY = "ui.galacticraft.radar.connect_energy";
        String RADAR_SWEEP_STOPPED = "ui.galacticraft.radar.sweep_stopped";
        String RADAR_ALL_CLEAR = "ui.galacticraft.radar.all_clear";
        String RADAR_NO_INBOUND_TRACKS = "ui.galacticraft.radar.no_inbound_tracks";
        String RADAR_SWEEP_ACTIVE = "ui.galacticraft.radar.sweep_active";
        String RADAR_CONTACT = "ui.galacticraft.radar.contact";
        String RADAR_ETA = "ui.galacticraft.radar.eta";
        String RADAR_FIRE_CONTROL = "ui.galacticraft.radar.fire_control";
        String RADAR_CLASS_STONY = "ui.galacticraft.radar.class.stony";
        String RADAR_CLASS_IRON = "ui.galacticraft.radar.class.iron";
        String RADAR_CLASS_PALLASITE = "ui.galacticraft.radar.class.pallasite";
        String CANNON_HEADER = "ui.galacticraft.cannon.header";
        String CANNON_TARGETING = "ui.galacticraft.cannon.targeting";
        String CANNON_LOCK = "ui.galacticraft.cannon.lock";
        String CANNON_SCAN = "ui.galacticraft.cannon.scan";
        String CANNON_WEAPON_STATUS = "ui.galacticraft.cannon.weapon_status";
        String CANNON_TRACKING = "ui.galacticraft.cannon.tracking";
        String CANNON_STANDBY = "ui.galacticraft.cannon.standby";
        String CANNON_TARGET = "ui.galacticraft.cannon.target";
        String CANNON_CONTACT_LOCK = "ui.galacticraft.cannon.contact_lock";
        String CANNON_NO_CONTACT = "ui.galacticraft.cannon.no_contact";
        String CANNON_CAPACITOR = "ui.galacticraft.cannon.capacitor";
        String CANNON_READY = "ui.galacticraft.cannon.ready";
        String CANNON_CHARGING = "ui.galacticraft.cannon.charging";
        String CANNON_AUTO_DEFENSE = "ui.galacticraft.cannon.auto_defense";
        String OXYGEN_TANK_1_LEVEL = "ui.galacticraft.player_inv_screen.oxygen_tank_1_level";
        String OXYGEN_TANK_2_LEVEL = "ui.galacticraft.player_inv_screen.oxygen_tank_2_level";
        String OLD_JAR_TITLE = "ui.galacticraft.old_jar.title";
        String OLD_JAR_MESSAGE = "ui.galacticraft.old_jar.message";
        String OLD_JAR_OPEN_FOLDER = "ui.galacticraft.old_jar.open_folder";
        String OXYGEN_HUD_HINT = "ui.galacticraft.oxygen.hud_hint";
        String OXYGEN_WARNING = "ui.galacticraft.oxygen.warning";
        String OXYGEN_SETUP_INVALID = "ui.galacticraft.oxygen.invalid_setup";
        String DUST_STORM_INCOMING = "ui.galacticraft.dust_storm.incoming";
        String DUST_STORM_CLEARING = "ui.galacticraft.dust_storm.clearing";
        String METEOR_SHOWER_INCOMING = "ui.galacticraft.meteor_shower.incoming";
        String METEOR_SHOWER_BEGAN = "ui.galacticraft.meteor_shower.began";
        String METEOR_SHOWER_ENDED = "ui.galacticraft.meteor_shower.ended";
        String METEOR_IMPACTOR_WARNING = "ui.galacticraft.meteor_shower.impactor";
        String ROCKET_FUEL = "ui.galacticraft.rocket.fuel";
        String ROCKET_FULL = "ui.galacticraft.rocket.full";
        String ROCKET_NO_FUEL = "ui.galacticraft.rocket.no_fuel";
        String ROCKET_LANDING = "ui.galacticraft.rocket.landing";
        String ROCKET_LANDING_HINT = "ui.galacticraft.rocket.landing_hint";
        String ROCKET_LANDING_THRUST = "ui.galacticraft.rocket.landing_thrust";
        String LANDER_WARNING = "ui.galacticraft.lander.warning";
        String LANDER_CONTROLS = "ui.galacticraft.lander.controls";
        String LANDER_VELOCITY = "ui.galacticraft.lander.velocity";

        String SMALL_STEP = "ui.galacticraft.small_step";
        String GIANT_LEAP = "ui.galacticraft.giant_leap";
        String PREPARE_FOR_ENTRY = "ui.galacticraft.prepare_for_entry";
        String TRAVELING_TO = "ui.galacticraft.traveling_to";
        String TOTAL_NUTRITION = "ui.galacticraft.total_nutrition";
        String SPACE_STATION_NAME = "ui.galacticraft.space_station_name";

        String CAPE_BUTTON = "ui.options.cape";
        String CAPES_TITLE = "ui.capes.title";
        String CAPES_STATE = "galacticraft.capes.state.";
        String CAPE = "cape.galacticraft.";
    }

    interface Boss {
        String SKELETON_BOSS_DESPAWN = "gui.skeleton_boss.message";
    }

    interface Slimeling {
        String NAME = "ui.galacticraft.slimeling.name";
        String UNNAMED = "ui.galacticraft.slimeling.unnamed";
        String OWNER = "ui.galacticraft.slimeling.owner";
        String KILLS = "ui.galacticraft.slimeling.kills";
        String SCALE = "ui.galacticraft.slimeling.scale";
        String DAMAGE = "ui.galacticraft.slimeling.damage";
        String FOOD = "ui.galacticraft.slimeling.food";
        String SITTING = "ui.galacticraft.slimeling.sitting";
        String FOLLOWING = "ui.galacticraft.slimeling.following";
        String SIT = "ui.galacticraft.slimeling.sit";
        String FOLLOW = "ui.galacticraft.slimeling.follow";
        String GROW = "ui.galacticraft.slimeling.grow";
        String BREED = "ui.galacticraft.slimeling.breed";
        String STRENGTHEN = "ui.galacticraft.slimeling.strengthen";
        String HEAL = "ui.galacticraft.slimeling.heal";
        String WRONG_PLAYER = "chat.galacticraft.slimeling.wrong_player";
        String EGG_DESCRIPTION = "tooltip.galacticraft.slimeling_egg";
        String STICKY_DESH_PICKAXE_DESCRIPTION = "tooltip.galacticraft.sticky_desh_pickaxe";
        String CREEPER_EGG_DESCRIPTION = "tooltip.galacticraft.creeper_egg";
    }

    interface TreasureChest {
        String LOCKED = "ui.galacticraft.treasure_chest.locked";
    }

    interface RocketWorkbench {
        String MISSING_RESEARCH = "ui.galacticraft.rocket_workbench.missing_research";
        String MISSING_RESEARCH_HINT = "ui.galacticraft.rocket_workbench.missing_research_hint";
        String MISSING_RESEARCH_UNKNOWN = "ui.galacticraft.rocket_workbench.missing_research_unknown";
        String UNLOCK_BY_ADVANCEMENT = "ui.galacticraft.rocket_workbench.unlock_by_advancement";
        String UNLOCK_BY_SCHEMATIC = "ui.galacticraft.rocket_workbench.unlock_by_schematic";
        String REFIT_RESEARCH_SOURCE = "gui.galacticraft.rocket_refit.research_source";

        String PAGE_ADD_SCHEMATIC = "ui.galacticraft.rocket_workbench.page.add_schematic";
        String PAGE_BUGGY = "ui.galacticraft.rocket_workbench.page.buggy";
        String PAGE_CARGO_ROCKET = "ui.galacticraft.rocket_workbench.page.cargo_rocket";
        String PAGE_ASTRO_MINER = "ui.galacticraft.rocket_workbench.page.astro_miner";

        String BUTTON_BACK = "ui.galacticraft.rocket_workbench.button.back";
        String BUTTON_NEXT = "ui.galacticraft.rocket_workbench.button.next";
        String BUTTON_UNLOCK = "ui.galacticraft.rocket_workbench.button.unlock";

        String SCHEMATIC_SLOT_HINT = "ui.galacticraft.rocket_workbench.schematic_slot_hint";
        String SCHEMATIC_ALREADY_UNLOCKED = "ui.galacticraft.rocket_workbench.schematic_already_unlocked";
    }

    interface Misc {
        String UPGRADE_TITANIUM_APPLIES_TO = "smithing_template.galacticraft.titanium_upgrade.applies_to";
        String UPGRADE_TITANIUM_INGREDIENTS = "smithing_template.galacticraft.titanium_upgrade.ingredients";
        String UPGRADE_TITANIUM_DESCRIPTION = "smithing_template.galacticraft.titanium_upgrade.description";
        String UPGRADE_TITANIUM_BASE_SLOT_DESCRIPTION = "smithing_template.galacticraft.titanium_upgrade.base_slot_description";
        String UPGRADE_TITANIUM_ADDITIONS_SLOT_DESCRIPTON = "smithing_template.galacticraft.titanium_upgrade.additions_slot_description";
    }
}

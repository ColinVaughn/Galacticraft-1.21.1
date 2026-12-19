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

package dev.galacticraft.mod.content.item;

import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.content.rocket.RocketPrefabs;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.entity.vehicle.Buggy;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import static dev.galacticraft.mod.content.GCBlocks.*;
import static dev.galacticraft.mod.content.item.GCItems.*;

public class GCCreativeModeTabs {

    public static final CreativeModeTab MOON_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(MOON_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.MOON))
            .displayItems((parameters, output) -> {

                // MOON UNDERGROUND
                output.accept(VESICULAR_LUNAR_BASALT);
                output.accept(ICE_BEARING_BRECCIA);
                output.accept(LUNAR_BREAKDOWN_RUBBLE);
                output.accept(LUNAR_SCATTERED_FRAGMENTS);
                output.accept(LUNAR_FALLEN_ROOF_SLAB);
                output.accept(LUNAR_FRACTURED_OUTCROP);
                output.accept(LUNAR_BASALT_WALL_SHELF);
                output.accept(LUNAR_CEILING_BREAKDOWN);
                output.accept(LUNAR_BASALT_BREAKDOWN_RUBBLE);
                output.accept(LUNAR_FROSTED_BREAKDOWN_RUBBLE);
                output.accept(ABANDONED_SURVEY_BEACON);
                output.accept(HELION_NODULES);
                output.accept(HELION_WALL_CRUST);
                output.accept(HELIUM_3_VENT);
                output.accept(BURROWER_EGG_CLUSTER);
                output.accept(LUNAR_BURROWER_EGG);
                output.accept(BURROWER_BROKEN_EGGSHELL);
                output.accept(BURROWER_EXCAVATED_TAILINGS);
                output.accept(BURROWER_DEN_SCRAPS);

                // MOON NATURAL
                output.accept(MOON_TURF);
                output.accept(MOON_ROCKY_REGOLITH);
                output.accept(MOON_ICY_REGOLITH);
                output.accept(MOON_MARE_REGOLITH);
                output.accept(MOON_ANORTHOSITE);
                output.accept(MOON_IMPACT_BRECCIA);
                output.accept(MOON_DIRT);
                output.accept(MOON_DIRT_PATH);
                output.accept(MOON_DUNGEON_BRICK);

                output.accept(MOON_SURFACE_ROCK);
                output.accept(MOON_SURFACE_ROCK_STAIRS);
                output.accept(MOON_SURFACE_ROCK_SLAB);
                output.accept(MOON_SURFACE_ROCK_WALL);

                output.accept(MOON_ROCK);
                output.accept(MOON_ROCK_STAIRS);
                output.accept(MOON_ROCK_SLAB);
                output.accept(MOON_ROCK_WALL);

                output.accept(MOON_ROCK_BRICK);
                output.accept(MOON_ROCK_BRICK_STAIRS);
                output.accept(MOON_ROCK_BRICK_SLAB);
                output.accept(MOON_ROCK_BRICK_WALL);

                output.accept(CRACKED_MOON_ROCK_BRICK);
                output.accept(CRACKED_MOON_ROCK_BRICK_STAIRS);
                output.accept(CRACKED_MOON_ROCK_BRICK_SLAB);
                output.accept(CRACKED_MOON_ROCK_BRICK_WALL);

                output.accept(POLISHED_MOON_ROCK);
                output.accept(POLISHED_MOON_ROCK_STAIRS);
                output.accept(POLISHED_MOON_ROCK_SLAB);
                output.accept(POLISHED_MOON_ROCK_WALL);

                output.accept(CHISELED_MOON_ROCK_BRICK);
                output.accept(MOON_ROCK_PILLAR);

                output.accept(COBBLED_MOON_ROCK);
                output.accept(COBBLED_MOON_ROCK_STAIRS);
                output.accept(COBBLED_MOON_ROCK_SLAB);
                output.accept(COBBLED_MOON_ROCK_WALL);

                output.accept(LUNASLATE);
                output.accept(LUNASLATE_STAIRS);
                output.accept(LUNASLATE_SLAB);
                output.accept(LUNASLATE_WALL);

                output.accept(COBBLED_LUNASLATE);
                output.accept(COBBLED_LUNASLATE_STAIRS);
                output.accept(COBBLED_LUNASLATE_SLAB);
                output.accept(COBBLED_LUNASLATE_WALL);

                output.accept(MOON_BASALT);
                output.accept(MOON_BASALT_STAIRS);
                output.accept(MOON_BASALT_SLAB);
                output.accept(MOON_BASALT_WALL);

                output.accept(MOON_BASALT_BRICK);
                output.accept(MOON_BASALT_BRICK_STAIRS);
                output.accept(MOON_BASALT_BRICK_SLAB);
                output.accept(MOON_BASALT_BRICK_WALL);

                output.accept(CRACKED_MOON_BASALT_BRICK);
                output.accept(CRACKED_MOON_BASALT_BRICK_STAIRS);
                output.accept(CRACKED_MOON_BASALT_BRICK_SLAB);
                output.accept(CRACKED_MOON_BASALT_BRICK_WALL);

                // MOON PLANTS
                output.accept(MOON_WEED);
                output.accept(MOON_SHRUBS);
                output.accept(MOON_MOSS);
                output.accept(MOON_TANGLE);

                output.accept(MOON_COPPER_ORE);
                output.accept(LUNASLATE_COPPER_ORE);
                output.accept(MOON_TIN_ORE);
                output.accept(LUNASLATE_TIN_ORE);
                output.accept(MOON_CHEESE_ORE);
                output.accept(LUNAR_SAPPHIRE_ORE);
                output.accept(LUNAR_SAPPHIRE_BLOCK);
                output.accept(OLIVINE_BASALT);
                output.accept(RICH_OLIVINE_BASALT);

                // CHEESE BLOCKS
                output.accept(MOON_CHEESE_BLOCK);
                output.accept(MOON_CHEESE_LOG);
                output.accept(MOON_CHEESE_LEAVES);

                // MOON GLASSES
                output.accept(OLIVINE_GLASS);
                output.accept(OLIVINE_GLASS_PANE);
                output.accept(MOON_GLASS);
                output.accept(MOON_GLASS_PANE);

                output.accept(OLIVINE_BLOCK);
                output.accept(BUDDING_OLIVINE);
                output.accept(OLIVINE_CLUSTER);

            }).build();

    public static final CreativeModeTab MARS_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 1)
            .icon(() -> new ItemStack(MARS_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.MARS))
            .displayItems((parameters, output) -> {

                // MARS NATURAL
                output.accept(MARS_SURFACE_ROCK);
                output.accept(MARS_ROCKY_REGOLITH);
                output.accept(MARS_BASALTIC_SAND);
                output.accept(MARS_WEATHERED_BASALT);
                output.accept(MARS_SEDIMENTARY_ROCK);
                output.accept(MARS_WATER_ICE);
                output.accept(MARS_LAYERED_ICE);
                output.accept(MARS_DRY_ICE);
                output.accept(MARS_FROZEN_BRINE);
                output.accept(MARS_SUB_SURFACE_ROCK);
                output.accept(MARS_STONE);
                output.accept(MARS_STONE_STAIRS);
                output.accept(MARS_STONE_SLAB);
                output.accept(MARS_STONE_WALL);
                output.accept(MARS_COBBLESTONE);
                output.accept(MARS_COBBLESTONE_STAIRS);
                output.accept(MARS_COBBLESTONE_SLAB);
                output.accept(MARS_COBBLESTONE_WALL);
                output.accept(RAW_DESH_BLOCK);
                output.accept(DESH_BLOCK);

                // MARS ORES
                output.accept(MARS_IRON_ORE);
                output.accept(MARS_COPPER_ORE);
                output.accept(MARS_TIN_ORE);
                output.accept(DESH_ORE);

                // SLIMELINGS
                output.accept(RED_SLIMELING_EGG);
                output.accept(BLUE_SLIMELING_EGG);
                output.accept(YELLOW_SLIMELING_EGG);
                output.accept(SLIMELING_INVENTORY_BAG);
                output.accept(CREEPER_EGG);

            }).build();

    public static final CreativeModeTab VENUS_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 2)
            .icon(() -> new ItemStack(VENUS_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.VENUS))
            .displayItems((parameters, output) -> {
                output.accept(SOFT_VENUS_ROCK);
                output.accept(HARD_VENUS_ROCK);
                output.accept(SCORCHED_VENUS_ROCK);
                output.accept(VENUS_PLAINS_BASALT);
                output.accept(VENUS_TESSERA_ROCK);
                output.accept(VENUS_FLOW_BASALT);
                output.accept(VENUS_STONY_REGOLITH);
                output.accept(VOLCANIC_ROCK);
                output.accept(PUMICE);
                output.accept(VAPOR_SPOUT);
                output.accept(VOLCANO_VENT);
                output.accept(FUMAROLE);
                output.accept(HOT_LAVA_ROCK);
                output.accept(FRESH_VOLCANIC_ROCK);
                output.accept(LAVA_BOMB_CORE);
                output.accept(VOLCANIC_GLASS);
                output.accept(VENUS_COPPER_ORE);
                output.accept(VENUS_TIN_ORE);
                output.accept(VENUS_ALUMINUM_ORE);
                output.accept(GALENA_ORE);
                output.accept(SOLAR_ORE);
                output.accept(RAW_LEAD_BLOCK);
                output.accept(LEAD_BLOCK);
            }).build();

    public static final CreativeModeTab MERCURY_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 3)
            .icon(() -> new ItemStack(MERCURY_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.MERCURY))
            .displayItems((parameters, output) -> {
                output.accept(MERCURY_ROCKY_REGOLITH);
                output.accept(MERCURY_PLAINS_ROCK);
                output.accept(MERCURY_IMPACT_BRECCIA);
                output.accept(MERCURY_DARK_REGOLITH);
                output.accept(MERCURY_SURFACE_ROCK);
                output.accept(MERCURY_SUB_SURFACE_ROCK);
                output.accept(MERCURY_STONE);
                output.accept(MERCURY_SCARP_ROCK);
                output.accept(MERCURY_CRYSTAL_CLUSTER);
                output.accept(POLAR_ICE);
                output.accept(HOLLOW_DEPOSIT);
                output.accept(CALORIS_VAULT_BRICKS);
                output.accept(CHISELED_CALORIS_VAULT_BRICKS);
                output.accept(CALORIS_VAULT_LAMP);
            }).build();

    public static final CreativeModeTab JUPITER_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 4)
            .icon(() -> new ItemStack(JUPITER_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.JUPITER))
            .displayItems((parameters, output) -> {
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.NAMES.keySet().stream()
                        .filter(block -> !dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.MACHINES.contains(block))
                        .forEach(output::accept);
                output.accept(DENSE_CLOUD);
                output.accept(PACKED_CLOUD);
                output.accept(AMMONIA_FROST);
            }).build();

    public static final CreativeModeTab ASTEROIDS_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 5)
            .icon(() -> new ItemStack(ASTEROID_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.ASTEROIDS))
            .displayItems((parameters, output) -> {
                output.accept(ASTEROID_ROCK);
                output.accept(ASTEROID_ROCK_1);
                output.accept(ASTEROID_ROCK_2);
                output.accept(ASTEROID_IRON_ORE);
                output.accept(ASTEROID_ALUMINUM_ORE);
                output.accept(ILMENITE_ORE);
                output.accept(ASTEROID_SILICON_ORE);
            }).build();

    public static final CreativeModeTab BLOCKS_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.TOP, 6)
            .icon(() -> new ItemStack(EARTH_PICTURE))
            .title(Component.translatable(Translations.ItemGroup.BLOCKS))
            .displayItems((parameters, output) -> {
                // DECORATION BLOCKS
                for (GCBlockRegistry.DecorationSet decorationSet : BLOCKS.getDecorations()) {
                    output.accept(decorationSet.item());
                    output.accept(decorationSet.stairsItem());
                    output.accept(decorationSet.slabItem());
                    output.accept(decorationSet.wallItem());
                    output.accept(decorationSet.detailedItem());
                    output.accept(decorationSet.detailedStairsItem());
                    output.accept(decorationSet.detailedSlabItem());
                    output.accept(decorationSet.detailedWallItem());
                }

                // SHARED WORLD GEN
                output.accept(DENSE_ICE);

                // ORES
                output.accept(SILICON_ORE);
                output.accept(DEEPSLATE_SILICON_ORE);
                output.accept(TIN_ORE);
                output.accept(DEEPSLATE_TIN_ORE);
                output.accept(ALUMINUM_ORE);
                output.accept(DEEPSLATE_ALUMINUM_ORE);
                output.accept(FALLEN_METEOR);

                // COMPACT MINERAL BLOCKS
                output.accept(RAW_TIN_BLOCK);
                output.accept(RAW_ALUMINUM_BLOCK);
                output.accept(RAW_METEORIC_IRON_BLOCK);
                output.accept(RAW_TITANIUM_BLOCK);

                output.accept(SILICON_BLOCK);

                output.accept(TIN_BLOCK);
                output.accept(ALUMINUM_BLOCK);
                output.accept(METEORIC_IRON_BLOCK);
                output.accept(TITANIUM_BLOCK);

                // MOON VILLAGER SPECIAL
                output.accept(LUNAR_CARTOGRAPHY_TABLE);

                // TORCHES
                output.accept(GCItems.GLOWSTONE_TORCH);
                output.accept(GCItems.UNLIT_TORCH);
                output.accept(GCItems.UNLIT_SOUL_TORCH);

                // LANTERNS
                output.accept(GCItems.GLOWSTONE_LANTERN);
                output.accept(GCItems.UNLIT_LANTERN);
                output.accept(GCItems.UNLIT_SOUL_LANTERN);

                // FLAGS
                for (Item flag : GCItems.FLAGS.colorMap().values()) {
                    output.accept(flag);
                }
                output.accept(FlagItem.teamFlag());
                for (net.minecraft.resources.ResourceLocation design : dev.galacticraft.mod.content.FlagDesigns.ALL) {
                    output.accept(FlagItem.withDesign(design));
                }

                // MISC DECOR
                output.accept(WALKWAY);
                output.accept(WIRE_WALKWAY);
                output.accept(HEAVY_WIRE_WALKWAY);
                output.accept(FLUID_PIPE_WALKWAY);
                output.accept(TIN_LADDER);
                output.accept(IRON_GRATING);
                output.accept(METEORIC_IRON_DOOR);

                // SPECIAL
                output.accept(SEALABLE_ALUMINUM_WIRE);
                output.accept(HEAVY_SEALABLE_ALUMINUM_WIRE);
                for (PipeColor color : PipeColor.byRainbowOrder()) {
                    output.accept(SEALABLE_GLASS_FLUID_PIPES.get(color));
                }

                for (DyeColor color : GCBlockRegistry.COLOR_ORDER) {
                    ItemStack stack = new ItemStack(PARACHEST);
                    stack.set(DataComponents.BASE_COLOR, color);
                    output.accept(stack);
                }

                // VACUUM GLASS
                output.accept(VACUUM_GLASS);
                output.accept(CLEAR_VACUUM_GLASS);
                output.accept(STRONG_VACUUM_GLASS);

                // MISC WORLD GEN
                output.accept(CAVERNOUS_VINES);
            }).build();

    public static final CreativeModeTab MACHINES_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.BOTTOM, 0)
            .icon(() -> new ItemStack(COAL_GENERATOR))
            .title(Component.translatable(Translations.ItemGroup.MACHINES))
            .displayItems((parameters, output) -> {
                output.accept(CIRCUIT_FABRICATOR);
                output.accept(COMPRESSOR);
                output.accept(ELECTRIC_COMPRESSOR);
                output.accept(COAL_GENERATOR);
                output.accept(SHORT_RANGE_TELEPAD);
                output.accept(GEOTHERMAL_GENERATOR);
                output.accept(BASIC_SOLAR_PANEL);
                output.accept(ADVANCED_SOLAR_PANEL);
                output.accept(TELESCOPE);
                output.accept(HEAT_SINK);
                output.accept(SURGE_ARRESTOR);
                output.accept(ENERGY_STORAGE_MODULE);
                output.accept(ENERGY_STORAGE_CLUSTER);
                output.accept(ELECTRIC_FURNACE);
                output.accept(ELECTRIC_ARC_FURNACE);
                output.accept(REFINERY);
                output.accept(GAS_LIQUEFIER);
                output.accept(METHANE_SYNTHESIZER);
                output.accept(WATER_ELECTROLYZER);
                output.accept(WATER_PUMP);
                output.accept(MOISTURE_CONDENSER);
                output.accept(FUEL_LOADER);
                output.accept(CARGO_LOADER);
                output.accept(LAUNCH_CONTROLLER);
                output.accept(CARGO_UNLOADER);
                output.accept(ASTRO_MINER_BASE);
                output.accept(RADAR);
                output.accept(CANNON);
                output.accept(OXYGEN_COLLECTOR);
                output.accept(OXYGEN_SEALER);
                output.accept(OXYGEN_BUBBLE_DISTRIBUTOR);
                output.accept(TERRAFORMER);
                output.accept(OXYGEN_DETECTOR);
                output.accept(OXYGEN_COMPRESSOR);
                output.accept(OXYGEN_STORAGE_MODULE);
                output.accept(FOOD_CANNER);
                output.accept(FLUID_TANK);
                output.accept(PAINTER);
                output.accept(DECONSTRUCTOR);
                output.accept(AIR_LOCK_FRAME);
                output.accept(AIR_LOCK_CONTROLLER);
                output.accept(CRYOGENIC_CHAMBER);
                output.accept(PLAYER_TRANSPORT_TUBE);
                output.accept(ROCKET_LAUNCH_PAD);
                output.accept(FUELING_PAD);
                output.accept(ROCKET_WORKBENCH);
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.MACHINES.forEach(output::accept);
                for (PipeColor color : PipeColor.byRainbowOrder())
                    if (COLORED_ALUMINUM_WIRES.containsKey(color))
                        output.accept(COLORED_ALUMINUM_WIRES.get(color));

                for (PipeColor color : PipeColor.byRainbowOrder())
                    if (COLORED_HEAVY_ALUMINUM_WIRES.containsKey(color))
                        output.accept(COLORED_HEAVY_ALUMINUM_WIRES.get(color));

                for (PipeColor color : PipeColor.byRainbowOrder()) {
                    output.accept(GLASS_FLUID_PIPES.get(color));
                }
            }).build();

    public static final CreativeModeTab ITEMS_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.BOTTOM, 1)
            .icon(() -> new ItemStack(OXYGEN_GEAR))
            .title(Component.translatable(Translations.ItemGroup.ITEMS))
            .displayItems((parameters, output) -> {

                // BATTERIES
                dev.galacticraft.mod.content.item.jupiter.JupiterItems.NAMES.keySet().forEach(output::accept);
                for (var controller : java.util.List.of(dev.galacticraft.mod.content.item.jupiter.JupiterItems.PRESSURE_CONTROLLER_MK1, dev.galacticraft.mod.content.item.jupiter.JupiterItems.PRESSURE_CONTROLLER_MK2)) {
                    ItemStack charged = new ItemStack(controller);
                    controller.setStoredEnergy(charged, controller.getEnergyCapacity(charged));
                    output.accept(charged);
                }
                output.accept(BATTERY);
                ItemStack chargedBattery = new ItemStack(BATTERY);
                BATTERY.setStoredEnergy(chargedBattery, BATTERY.getEnergyCapacity(chargedBattery));
                output.accept(chargedBattery);
                output.accept(INFINITE_BATTERY);

                // FLUID CANISTERS
                output.accept(FLUID_CANISTER);
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.CRUDE_OIL));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.FUEL));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.SULFURIC_ACID));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, Gases.METHANE));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.LIQUID_OXYGEN));
                output.accept(FluidCanisterItem.getInfiniteCanister(FLUID_CANISTER, GCFluids.CRUDE_OIL));
                output.accept(FluidCanisterItem.getInfiniteCanister(FLUID_CANISTER, GCFluids.FUEL));
                output.accept(FluidCanisterItem.getInfiniteCanister(FLUID_CANISTER, GCFluids.SULFURIC_ACID));
                output.accept(FluidCanisterItem.getInfiniteCanister(FLUID_CANISTER, Gases.METHANE));
                output.accept(FluidCanisterItem.getInfiniteCanister(FLUID_CANISTER, GCFluids.LIQUID_OXYGEN));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, Gases.HYDROGEN));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, Gases.OXYGEN));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, Gases.NITROGEN));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.ARGON));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.LIQUID_NITROGEN));
                output.accept(FluidCanisterItem.getFilledCanister(FLUID_CANISTER, GCFluids.LIQUID_ARGON));

                output.accept(SMALL_OXYGEN_TANK);
                output.accept(OxygenTankItem.getFullTank(SMALL_OXYGEN_TANK));
                output.accept(MEDIUM_OXYGEN_TANK);
                output.accept(OxygenTankItem.getFullTank(MEDIUM_OXYGEN_TANK));
                output.accept(LARGE_OXYGEN_TANK);
                output.accept(OxygenTankItem.getFullTank(LARGE_OXYGEN_TANK));
                output.accept(INFINITE_OXYGEN_TANK);

                // GEAR
                output.accept(OXYGEN_MASK);
                output.accept(OXYGEN_GEAR);
                output.accept(FREQUENCY_MODULE);
                output.accept(SHIELD_CONTROLLER);

                output.accept(PARACHUTE);
                for (DyeColor color : GCBlockRegistry.COLOR_ORDER) {
                    output.accept(DYED_PARACHUTES.get(color));
                }

                output.accept(EMERGENCY_KIT);

                output.accept(TIER_1_DUNGEON_KEY);
                output.accept(TIER_2_DUNGEON_KEY);
                output.accept(TIER_3_DUNGEON_KEY);

                // MATERIALS
                output.accept(RAW_TIN);
                output.accept(RAW_ALUMINUM);
                output.accept(RAW_METEORIC_IRON);
                output.accept(RAW_DESH);
                output.accept(RAW_TITANIUM);
                output.accept(RAW_LEAD);
                output.accept(SILICON);
                output.accept(LUNAR_SAPPHIRE);
                output.accept(OLIVINE_SHARD);

                output.accept(TIN_NUGGET);
                output.accept(ALUMINUM_NUGGET);
                output.accept(METEORIC_IRON_NUGGET);
                output.accept(DESH_NUGGET);
                output.accept(TITANIUM_NUGGET);
                output.accept(LEAD_NUGGET);

                output.accept(TIN_INGOT);
                output.accept(ALUMINUM_INGOT);
                output.accept(METEORIC_IRON_INGOT);
                output.accept(DESH_INGOT);
                output.accept(TITANIUM_INGOT);
                output.accept(LEAD_INGOT);

                output.accept(COMPRESSED_IRON);
                output.accept(COMPRESSED_COPPER);
                output.accept(COMPRESSED_TIN);
                output.accept(COMPRESSED_ALUMINUM);
                output.accept(COMPRESSED_STEEL);
                output.accept(COMPRESSED_BRONZE);
                output.accept(COMPRESSED_METEORIC_IRON);
                output.accept(COMPRESSED_DESH);
                output.accept(COMPRESSED_TITANIUM);

                output.accept(TIER_1_HEAVY_DUTY_PLATE);
                output.accept(TIER_2_HEAVY_DUTY_PLATE);
                output.accept(TIER_3_HEAVY_DUTY_PLATE);

                output.accept(COPPER_CANISTER);
                output.accept(TIN_CANISTER);
                output.accept(STEEL_POLE);
                output.accept(DESH_STICK);

                output.accept(BASIC_WAFER);
                output.accept(ADVANCED_WAFER);
                output.accept(BLUE_SOLAR_WAFER);
                output.accept(SINGLE_SOLAR_MODULE);
                output.accept(FULL_SOLAR_PANEL);
                output.accept(SOLAR_DUST);
                output.accept(VOLCANIC_GLASS_SHARD);
                output.accept(MERCURY_CRYSTAL_SHARD);
                output.accept(HOLLOW_SALTS);
                output.accept(REFLECTIVE_COATING);
                output.accept(SOLAR_ARRAY_WAFER);
                output.accept(SOLAR_ARRAY_PANEL);

                output.accept(OXYGEN_CONCENTRATOR);
                output.accept(OXYGEN_FAN);
                output.accept(OXYGEN_VENT);

                output.accept(CANVAS);
                output.accept(THERMAL_CLOTH);
                output.accept(ISOTHERMAL_FABRIC);

                output.accept(BEAM_CORE);
                output.accept(SENSOR_LENS);
                output.accept(CARBON_FRAGMENTS);
                output.accept(ATMOSPHERIC_VALVE);
                output.accept(FLUID_MANIPULATOR);
                output.accept(AMBIENT_THERMAL_CONTROLLER);
                output.accept(ORION_DRIVE);

                // FOOD
                output.accept(MOON_CHEESE_CURD);
                output.accept(GCItems.MOON_CHEESE_WHEEL);
                output.accept(MOON_CHEESE_SLICE);
                output.accept(CRACKER);
                output.accept(CHEESE_CRACKER);
                output.accept(GROUND_BEEF);
                output.accept(BEEF_PATTY);
                output.accept(BURGER_BUN);
                output.accept(CHEESEBURGER);
                output.accept(MOON_TANGLE_FRUIT);

                output.accept(THROWABLE_METEOR_CHUNK);
                output.accept(HOT_THROWABLE_METEOR_CHUNK);

                // ROCKET PARTS
                output.accept(NOSE_CONE);
                output.accept(HEAVY_NOSE_CONE);
                output.accept(ROCKET_FIN);
                output.accept(HEAVY_ROCKET_FIN);
                output.accept(ROCKET_ENGINE);
                output.accept(HEAVY_ROCKET_ENGINE);
                output.accept(ROCKET_BOOSTER);
                ROCKET_MODULES.forEach(output::accept);
                // Parts with no module item of their own, such as datapack parts, as generic modules.
                for (var registry : java.util.List.of(dev.galacticraft.api.registry.RocketRegistries.ROCKET_CONE,
                        dev.galacticraft.api.registry.RocketRegistries.ROCKET_BODY, dev.galacticraft.api.registry.RocketRegistries.ROCKET_FIN,
                        dev.galacticraft.api.registry.RocketRegistries.ROCKET_BOOSTER, dev.galacticraft.api.registry.RocketRegistries.ROCKET_ENGINE)) {
                    parameters.holders().lookup(registry).ifPresent(lookup -> lookup.listElementIds()
                            .sorted(java.util.Comparator.comparing(key -> key.location().toString()))
                            .filter(key -> ROCKET_MODULES.stream().noneMatch(module -> dev.galacticraft.mod.machine.workbench.RocketRefit.key(module.rocketData(), dev.galacticraft.api.rocket.part.RocketPartTypes.fromPart(key)).equals(java.util.Optional.of(key))))
                            .forEach(key -> output.accept(GenericRocketModuleItem.stackFor(key))));
                }

                // BUGGY PARTS
                output.accept(BUGGY_WHEEL);
                output.accept(BUGGY_SEAT);
                output.accept(BUGGY_STORAGE);

                // ROCKETS
                var tier1 = new ItemStack(ROCKET);
                tier1.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_1);
                output.accept(tier1);

                var tier2 = new ItemStack(ROCKET);
                tier2.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_2);
                output.accept(tier2);

                var tier3 = new ItemStack(ROCKET);
                tier3.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_3);
                output.accept(tier3);

                // CREATIVE ROCKETS (infinite fuel)
                var creativeTier1 = new ItemStack(ROCKET);
                creativeTier1.set(GCDataComponents.CREATIVE, true);
                creativeTier1.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_1);
                output.accept(creativeTier1);

                var creativeTier2 = new ItemStack(ROCKET);
                creativeTier2.set(GCDataComponents.CREATIVE, true);
                creativeTier2.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_2);
                output.accept(creativeTier2);

                var creativeTier3 = new ItemStack(ROCKET);
                creativeTier3.set(GCDataComponents.CREATIVE, true);
                creativeTier3.set(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_3);
                output.accept(creativeTier3);

                // ASTRO MINER
                output.accept(ASTRO_MINER);

                // CARGO ROCKET
                output.accept(CARGO_ROCKET);

                // BUGGIES, one per cargo fitting, since the fitting is a component rather than an item
                for (Buggy.BuggyType variant : Buggy.BuggyType.values()) {
                    var buggy = new ItemStack(BUGGY);
                    buggy.set(GCDataComponents.BUGGY_TYPE, variant.getId());
                    output.accept(buggy);
                }

                // SCHEMATICS
                output.accept(BASIC_ROCKET_CONE_SCHEMATIC);
                output.accept(BASIC_ROCKET_BODY_SCHEMATIC);
                output.accept(BASIC_ROCKET_FINS_SCHEMATIC);
                output.accept(BASIC_ROCKET_ENGINE_SCHEMATIC);
                output.accept(TIER_2_ROCKET_SCHEMATIC);
                output.accept(CARGO_ROCKET_SCHEMATIC);
                output.accept(MOON_BUGGY_SCHEMATIC);
                output.accept(TIER_3_ROCKET_SCHEMATIC);
                output.accept(ASTRO_MINER_SCHEMATIC);

                // SMITHING TEMPLATES
                output.accept(TITANTIUM_UPGRADE_SMITHING_TEMPLATE);

                // TOOLS + WEAPONS
                output.accept(HEAVY_DUTY_SWORD);
                output.accept(HEAVY_DUTY_SHOVEL);
                output.accept(HEAVY_DUTY_PICKAXE);
                output.accept(HEAVY_DUTY_AXE);
                output.accept(HEAVY_DUTY_HOE);

                output.accept(DESH_SWORD);
                output.accept(DESH_SHOVEL);
                output.accept(DESH_PICKAXE);
                output.accept(STICKY_DESH_PICKAXE);
                output.accept(DESH_AXE);
                output.accept(DESH_HOE);

                output.accept(TITANIUM_SWORD);
                output.accept(TITANIUM_SHOVEL);
                output.accept(TITANIUM_PICKAXE);
                output.accept(TITANIUM_AXE);
                output.accept(TITANIUM_HOE);

                output.accept(STANDARD_WRENCH);

                // ARMOR
                output.accept(HEAVY_DUTY_HELMET);
                output.accept(HEAVY_DUTY_CHESTPLATE);
                output.accept(HEAVY_DUTY_LEGGINGS);
                output.accept(HEAVY_DUTY_BOOTS);

                output.accept(DESH_HELMET);
                output.accept(DESH_CHESTPLATE);
                output.accept(DESH_LEGGINGS);
                output.accept(DESH_BOOTS);

                output.accept(TITANIUM_HELMET);
                output.accept(TITANIUM_CHESTPLATE);
                output.accept(TITANIUM_LEGGINGS);
                output.accept(TITANIUM_BOOTS);

                output.accept(SENSOR_GLASSES);

                // THERMAL PADDING
                output.accept(THERMAL_PADDING_HELMET);
                output.accept(THERMAL_PADDING_CHESTPIECE);
                output.accept(THERMAL_PADDING_LEGGINGS);
                output.accept(THERMAL_PADDING_BOOTS);

                output.accept(ISOTHERMAL_PADDING_HELMET);
                output.accept(ISOTHERMAL_PADDING_CHESTPIECE);
                output.accept(ISOTHERMAL_PADDING_LEGGINGS);
                output.accept(ISOTHERMAL_PADDING_BOOTS);

                // LEGACY MUSIC DISCS
                output.accept(LEGACY_MUSIC_DISC_MARS);
                output.accept(LEGACY_MUSIC_DISC_MIMAS);
                output.accept(LEGACY_MUSIC_DISC_ORBIT);
                output.accept(LEGACY_MUSIC_DISC_SPACERACE);

                // FLUID BUCKETS
                output.accept(HELIUM_3_BUCKET);
                output.accept(CRUDE_OIL_BUCKET);
                output.accept(FUEL_BUCKET);
                output.accept(SULFURIC_ACID_BUCKET);
                output.accept(BACTERIAL_SLUDGE_BUCKET);

                // PICTURES
                output.accept(EARTH_PICTURE);
                output.accept(MOON_PICTURE);
                output.accept(MARS_PICTURE);
                output.accept(VENUS_PICTURE);
                output.accept(MERCURY_PICTURE);
                output.accept(JUPITER_PICTURE);
                output.accept(ASTEROID_PICTURE);
            })
            .build();

    public static final CreativeModeTab CANNED_FOOD_GROUP = CreativeModeTab
            .builder(CreativeModeTab.Row.BOTTOM, 2)
            .icon(() -> new ItemStack(GCItems.CANNED_FOOD))
            .title(Component.translatable(Translations.ItemGroup.CANNED_FOOD))
            .displayItems((parameters, output) -> {
                output.accept(EMPTY_CAN);
                CannedFoodItem.getDefaultCannedFoods().forEach(cannedFoodItem -> output.accept(cannedFoodItem));
            }).build();

    public static void registerSpawnEggs() {
        CreativeTabPlatformHooks.registerSpawnEggs();
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("moon"), MOON_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("mars"), MARS_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("venus"), VENUS_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("mercury"), MERCURY_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("jupiter"), JUPITER_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("asteroids"), ASTEROIDS_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("1." + Constant.Block.ITEM_GROUP_BLOCKS), BLOCKS_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("2." + Constant.Block.ITEM_GROUP_MACHINES), MACHINES_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("3." + Constant.Item.ITEM_GROUP), ITEMS_GROUP);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constant.id("4." + Constant.Item.ITEM_GROUP_CANS), CANNED_FOOD_GROUP);
        registerSpawnEggs();
    }
}

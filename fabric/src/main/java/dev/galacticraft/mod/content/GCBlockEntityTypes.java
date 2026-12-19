/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.content;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.block.entity.*;
import dev.galacticraft.mod.content.block.entity.decoration.CannedFoodBlockEntity;
import dev.galacticraft.mod.content.block.entity.decoration.FlagBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.*;
import dev.galacticraft.mod.content.block.jupiter.JupiterBlocks;
import dev.galacticraft.mod.content.block.jupiter.encounter.StormRelayBlockEntity;
import dev.galacticraft.mod.content.block.jupiter.encounter.StormheartPedestalBlockEntity;
import dev.galacticraft.mod.content.block.jupiter.machine.*;
import dev.galacticraft.mod.content.block.entity.networked.GlassFluidPipeBlockEntity;
import dev.galacticraft.mod.content.block.entity.networked.WireBlockEntity;
import dev.galacticraft.mod.content.block.special.launchpad.LaunchPadBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class GCBlockEntityTypes {
    public static final GCRegistry<BlockEntityType<?>> BLOCK_ENTITIES = new GCRegistry<>(BuiltInRegistries.BLOCK_ENTITY_TYPE);
    // POWER GENERATION
    public static final BlockEntityType<SlimelingEggBlockEntity> SLIMELING_EGG = register(Constant.Block.SLIMELING_EGG, SlimelingEggBlockEntity::new, GCBlocks.RED_SLIMELING_EGG, GCBlocks.BLUE_SLIMELING_EGG, GCBlocks.YELLOW_SLIMELING_EGG);
    public static final BlockEntityType<CoalGeneratorBlockEntity> COAL_GENERATOR = register(Constant.Block.COAL_GENERATOR, CoalGeneratorBlockEntity::new, GCBlocks.COAL_GENERATOR);
    public static final BlockEntityType<ShortRangeTelepadBlockEntity> SHORT_RANGE_TELEPAD = register(Constant.Block.SHORT_RANGE_TELEPAD, ShortRangeTelepadBlockEntity::new, GCBlocks.SHORT_RANGE_TELEPAD);
    public static final BlockEntityType<GeothermalGeneratorBlockEntity> GEOTHERMAL_GENERATOR = register(Constant.Block.GEOTHERMAL_GENERATOR, GeothermalGeneratorBlockEntity::new, GCBlocks.GEOTHERMAL_GENERATOR);
    public static final BlockEntityType<BasicSolarPanelBlockEntity> BASIC_SOLAR_PANEL = register(Constant.Block.BASIC_SOLAR_PANEL, BasicSolarPanelBlockEntity::new, GCBlocks.BASIC_SOLAR_PANEL);
    public static final BlockEntityType<AdvancedSolarPanelBlockEntity> ADVANCED_SOLAR_PANEL = register(Constant.Block.ADVANCED_SOLAR_PANEL, AdvancedSolarPanelBlockEntity::new, GCBlocks.ADVANCED_SOLAR_PANEL);

    // WIRES, PIPES, WALKWAYS
    public static final BlockEntityType<WireBlockEntity> WIRE_T1 = register(Constant.Block.GRAY_ALUMINUM_WIRE, (pos, state) -> WireBlockEntity.createT1(GCBlockEntityTypes.WIRE_T1, pos, state), wireBlocks(GCBlocks.SEALABLE_ALUMINUM_WIRE, GCBlocks.WIRE_WALKWAY, GCBlocks.COLORED_ALUMINUM_WIRES));
    public static final BlockEntityType<WireBlockEntity> WIRE_T2 = register(Constant.Block.GRAY_HEAVY_ALUMINUM_WIRE, (pos, state) -> WireBlockEntity.createT2(GCBlockEntityTypes.WIRE_T2, pos, state), wireBlocks(GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE, GCBlocks.HEAVY_WIRE_WALKWAY, GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES));

    private static Block[] wireBlocks(Block sealable, Block walkway, java.util.Map<?, Block> colored) {
        java.util.List<Block> blocks = new java.util.ArrayList<>(colored.values());
        blocks.add(sealable);
        blocks.add(walkway);
        return blocks.toArray(new Block[0]);
    }
    public static final BlockEntityType<GlassFluidPipeBlockEntity> GLASS_FLUID_PIPE = register(Constant.Block.GLASS_FLUID_PIPE, GlassFluidPipeBlockEntity::new, GlassFluidPipeBlockEntity.COMPATIBLE_BLOCKS.toArray(new Block[0]));
    public static final BlockEntityType<WalkwayBlockEntity> WALKWAY = register(Constant.Block.WALKWAY, WalkwayBlockEntity::new, GCBlocks.WALKWAY);

    // MACHINES
    public static final BlockEntityType<CircuitFabricatorBlockEntity> CIRCUIT_FABRICATOR = register(Constant.Block.CIRCUIT_FABRICATOR, CircuitFabricatorBlockEntity::new, GCBlocks.CIRCUIT_FABRICATOR);
    public static final BlockEntityType<CompressorBlockEntity> COMPRESSOR = register(Constant.Block.COMPRESSOR, CompressorBlockEntity::new, GCBlocks.COMPRESSOR);
    public static final BlockEntityType<ElectricCompressorBlockEntity> ELECTRIC_COMPRESSOR = register(Constant.Block.ELECTRIC_COMPRESSOR, ElectricCompressorBlockEntity::new, GCBlocks.ELECTRIC_COMPRESSOR);
    public static final BlockEntityType<ElectricFurnaceBlockEntity> ELECTRIC_FURNACE = register(Constant.Block.ELECTRIC_FURNACE, ElectricFurnaceBlockEntity::new, GCBlocks.ELECTRIC_FURNACE);
    public static final BlockEntityType<ElectricArcFurnaceBlockEntity> ELECTRIC_ARC_FURNACE = register(Constant.Block.ELECTRIC_ARC_FURNACE, ElectricArcFurnaceBlockEntity::new, GCBlocks.ELECTRIC_ARC_FURNACE);
    public static final BlockEntityType<GasLiquefierBlockEntity> GAS_LIQUEFIER = register(Constant.Block.GAS_LIQUEFIER, GasLiquefierBlockEntity::new, GCBlocks.GAS_LIQUEFIER);
    public static final BlockEntityType<MethaneSynthesizerBlockEntity> METHANE_SYNTHESIZER = register(Constant.Block.METHANE_SYNTHESIZIER, MethaneSynthesizerBlockEntity::new, GCBlocks.METHANE_SYNTHESIZER);
    public static final BlockEntityType<WaterElectrolyzerBlockEntity> WATER_ELECTROLYZER = register(Constant.Block.WATER_ELECTROLYZER, WaterElectrolyzerBlockEntity::new, GCBlocks.WATER_ELECTROLYZER);
    public static final BlockEntityType<WaterPumpBlockEntity> WATER_PUMP = register(Constant.Block.WATER_PUMP, WaterPumpBlockEntity::new, GCBlocks.WATER_PUMP);
    public static final BlockEntityType<MoistureCondenserBlockEntity> MOISTURE_CONDENSER = register(Constant.Block.MOISTURE_CONDENSER, MoistureCondenserBlockEntity::new, GCBlocks.MOISTURE_CONDENSER);
    public static final BlockEntityType<RefineryBlockEntity> REFINERY = register(Constant.Block.REFINERY, RefineryBlockEntity::new, GCBlocks.REFINERY);
    public static final BlockEntityType<FoodCannerBlockEntity> FOOD_CANNER = register(Constant.Block.FOOD_CANNER, FoodCannerBlockEntity::new, GCBlocks.FOOD_CANNER);

    // OXYGEN MACHINES
    public static final BlockEntityType<OxygenCollectorBlockEntity> OXYGEN_COLLECTOR = register(Constant.Block.OXYGEN_COLLECTOR, OxygenCollectorBlockEntity::new, GCBlocks.OXYGEN_COLLECTOR);
    public static final BlockEntityType<OxygenCompressorBlockEntity> OXYGEN_COMPRESSOR = register(Constant.Block.OXYGEN_COMPRESSOR, OxygenCompressorBlockEntity::new, GCBlocks.OXYGEN_COMPRESSOR);
    public static final BlockEntityType<OxygenSealerBlockEntity> OXYGEN_SEALER = register(Constant.Block.OXYGEN_SEALER, OxygenSealerBlockEntity::new, GCBlocks.OXYGEN_SEALER);
    public static final BlockEntityType<OxygenBubbleDistributorBlockEntity> OXYGEN_BUBBLE_DISTRIBUTOR = register(Constant.Block.OXYGEN_BUBBLE_DISTRIBUTOR, OxygenBubbleDistributorBlockEntity::new, GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR);
    public static final BlockEntityType<TerraformerBlockEntity> TERRAFORMER = register(Constant.Block.TERRAFORMER, TerraformerBlockEntity::new, GCBlocks.TERRAFORMER);
    public static final BlockEntityType<OxygenDetectorBlockEntity> OXYGEN_DETECTOR = register(Constant.Block.OXYGEN_DETECTOR, OxygenDetectorBlockEntity::new, GCBlocks.OXYGEN_DETECTOR);

    // RESOURCE STORAGE
    public static final BlockEntityType<EnergyStorageModuleBlockEntity> ENERGY_STORAGE_MODULE = register(Constant.Block.ENERGY_STORAGE_MODULE, EnergyStorageModuleBlockEntity::new, GCBlocks.ENERGY_STORAGE_MODULE);
    public static final BlockEntityType<EnergyStorageClusterBlockEntity> ENERGY_STORAGE_CLUSTER = register(Constant.Block.ENERGY_STORAGE_CLUSTER, EnergyStorageClusterBlockEntity::new, GCBlocks.ENERGY_STORAGE_CLUSTER);
    public static final BlockEntityType<OxygenStorageModuleBlockEntity> OXYGEN_STORAGE_MODULE = register(Constant.Block.OXYGEN_STORAGE_MODULE, OxygenStorageModuleBlockEntity::new, GCBlocks.OXYGEN_STORAGE_MODULE);

    // ROCKETS
    public static final BlockEntityType<LaunchPadBlockEntity> LAUNCH_PAD = register(Constant.Block.ROCKET_LAUNCH_PAD, LaunchPadBlockEntity::new, GCBlocks.ROCKET_LAUNCH_PAD, GCBlocks.FUELING_PAD);
    public static final BlockEntityType<FuelLoaderBlockEntity> FUEL_LOADER = register(Constant.Block.FUEL_LOADER, FuelLoaderBlockEntity::new, GCBlocks.FUEL_LOADER);
    public static final BlockEntityType<CargoLoaderBlockEntity> CARGO_LOADER = register(Constant.Block.CARGO_LOADER, CargoLoaderBlockEntity::new, GCBlocks.CARGO_LOADER);
    public static final BlockEntityType<LaunchControllerBlockEntity> LAUNCH_CONTROLLER = register(Constant.Block.LAUNCH_CONTROLLER, LaunchControllerBlockEntity::new, GCBlocks.LAUNCH_CONTROLLER);
    public static final BlockEntityType<CargoUnloaderBlockEntity> CARGO_UNLOADER = register(Constant.Block.CARGO_UNLOADER, CargoUnloaderBlockEntity::new, GCBlocks.CARGO_UNLOADER);
    public static final BlockEntityType<AstroMinerBaseBlockEntity> ASTRO_MINER_BASE = register(Constant.Block.ASTRO_MINER_BASE, AstroMinerBaseBlockEntity::new, GCBlocks.ASTRO_MINER_BASE);
    public static final BlockEntityType<RadarBlockEntity> RADAR = register(Constant.Block.RADAR, RadarBlockEntity::new, GCBlocks.RADAR);
    public static final BlockEntityType<CannonBlockEntity> CANNON = register(Constant.Block.CANNON, CannonBlockEntity::new, GCBlocks.CANNON);
    public static final BlockEntityType<FluidTankBlockEntity> FLUID_TANK = register(Constant.Block.FLUID_TANK, FluidTankBlockEntity::new, GCBlocks.FLUID_TANK);
    public static final BlockEntityType<PainterBlockEntity> PAINTER = register(Constant.Block.PAINTER, PainterBlockEntity::new, GCBlocks.PAINTER);
    public static final BlockEntityType<DeconstructorBlockEntity> DECONSTRUCTOR = register(Constant.Block.DECONSTRUCTOR, DeconstructorBlockEntity::new, GCBlocks.DECONSTRUCTOR);
    public static final BlockEntityType<ParachestBlockEntity> PARACHEST = register(Constant.Block.PARACHEST, ParachestBlockEntity::new, GCBlocks.PARACHEST);

    // MISC
    public static final BlockEntityType<SolarPanelPartBlockEntity> SOLAR_PANEL_PART = register(Constant.Block.SOLAR_PANEL_PART, SolarPanelPartBlockEntity::new, GCBlocks.SOLAR_PANEL_PART);
    public static final BlockEntityType<CryogenicChamberBlockEntity> CRYOGENIC_CHAMBER = register(Constant.Block.CRYOGENIC_CHAMBER, CryogenicChamberBlockEntity::new, GCBlocks.CRYOGENIC_CHAMBER);
    public static final BlockEntityType<CryogenicChamberPartBlockEntity> CRYOGENIC_CHAMBER_PART = register(Constant.Block.CRYOGENIC_CHAMBER_PART, CryogenicChamberPartBlockEntity::new, GCBlocks.CRYOGENIC_CHAMBER_PART);
    public static final BlockEntityType<DungeonSpawnerBlockEntity> DUNGEON_BOSS_SPAWNER = register(Constant.Block.BOSS_SPAWNER, DungeonSpawnerBlockEntity::new, GCBlocks.BOSS_SPAWNER);
    public static final BlockEntityType<VolcanoVentBlockEntity> VOLCANO_VENT = register(Constant.Block.VOLCANO_VENT, VolcanoVentBlockEntity::new, GCBlocks.VOLCANO_VENT);
    public static final BlockEntityType<TreasureChestBlockEntity> TREASURE_CHEST = register(Constant.Block.TREASURE_CHEST, TreasureChestBlockEntity::new, GCBlocks.TREASURE_CHEST_TIER_1, GCBlocks.TREASURE_CHEST_TIER_2, GCBlocks.TREASURE_CHEST_TIER_3);

    // DECORATION
    public static final BlockEntityType<CannedFoodBlockEntity> CANNED_FOOD = register(Constant.Block.CANNED_FOOD, CannedFoodBlockEntity::new, GCBlocks.CANNED_FOOD);
    public static final BlockEntityType<FlagBlockEntity> FLAG = register(Constant.Block.FLAG, FlagBlockEntity::new, GCBlocks.FLAGS.colorMap().values().toArray(new Block[0]));

    public static final BlockEntityType<AirlockControllerBlockEntity> AIRLOCK_CONTROLLER = register(Constant.Block.AIR_LOCK_CONTROLLER, AirlockControllerBlockEntity::new, GCBlocks.AIR_LOCK_CONTROLLER);
    public static final BlockEntityType<RocketWorkbenchBlockEntity> ROCKET_WORKBENCH = register(Constant.Block.ROCKET_WORKBENCH, RocketWorkbenchBlockEntity::new, GCBlocks.ROCKET_WORKBENCH);

    // JUPITER
    public static final BlockEntityType<AtmosphericCollectorBlockEntity> ATMOSPHERIC_COLLECTOR = register("atmospheric_collector", AtmosphericCollectorBlockEntity::new, JupiterBlocks.ATMOSPHERIC_COLLECTOR);
    public static final BlockEntityType<CondensateSeparatorBlockEntity> CONDENSATE_SEPARATOR = register("condensate_separator", CondensateSeparatorBlockEntity::new, JupiterBlocks.CONDENSATE_SEPARATOR);
    public static final BlockEntityType<VehicleDockBlockEntity> VEHICLE_DOCK = register("vehicle_dock", VehicleDockBlockEntity::new, JupiterBlocks.VEHICLE_DOCK);
    public static final BlockEntityType<SurveyBeaconBlockEntity> SURVEY_BEACON = register("survey_beacon", SurveyBeaconBlockEntity::new, JupiterBlocks.SURVEY_BEACON);
    public static final BlockEntityType<StormCapacitorBlockEntity> STORM_CAPACITOR = register("storm_capacitor", StormCapacitorBlockEntity::new, JupiterBlocks.STORM_CAPACITOR);
    public static final BlockEntityType<LightningGrounderBlockEntity> LIGHTNING_GROUNDER = register("lightning_grounder", LightningGrounderBlockEntity::new, JupiterBlocks.LIGHTNING_GROUNDER);
    public static final BlockEntityType<PressureStabilizerBlockEntity> PRESSURE_STABILIZER = register("pressure_stabilizer", PressureStabilizerBlockEntity::new, JupiterBlocks.PRESSURE_STABILIZER);
    public static final BlockEntityType<StormRelayBlockEntity> STORM_RELAY = register("storm_relay", StormRelayBlockEntity::new, JupiterBlocks.STORM_RELAY);
    public static final BlockEntityType<StormheartPedestalBlockEntity> STORMHEART_PEDESTAL = register("stormheart_pedestal", StormheartPedestalBlockEntity::new, JupiterBlocks.STORMHEART_PEDESTAL);
    public static final java.util.List<BlockEntityType<?>> JUPITER_MACHINES = java.util.List.of(ATMOSPHERIC_COLLECTOR, CONDENSATE_SEPARATOR, VEHICLE_DOCK,
            SURVEY_BEACON, STORM_CAPACITOR, LIGHTNING_GROUNDER, PRESSURE_STABILIZER, STORM_RELAY, STORMHEART_PEDESTAL);

    private static<T extends BlockEntity> BlockEntityType<T> register(String id, BlockEntityType.BlockEntitySupplier<T> supplier, Block... compatibleBlocks) {
        return BLOCK_ENTITIES.register(id, BlockEntityType.Builder.of(supplier, compatibleBlocks).build(null));
    }
}

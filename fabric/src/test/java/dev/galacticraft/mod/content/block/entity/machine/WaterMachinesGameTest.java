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

package dev.galacticraft.mod.content.block.entity.machine;

import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.machinelib.api.machine.MachineStatuses;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.gametest.GalacticraftGameTest;
import dev.galacticraft.mod.machine.GCMachineStatuses;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

import static dev.galacticraft.mod.content.block.entity.machine.GasProcessingBlockEntity.MILLIBUCKET;

public final class WaterMachinesGameTest implements GalacticraftGameTest {
    private static final BlockPos MACHINE = new BlockPos(3, 3, 3);

    private static void tick(GameTestHelper context, MachineBlockEntity machine, BlockPos pos, int ticks) {
        for (int i = 0; i < ticks; i++) {
            machine.tickBase(context.getLevel(), context.absolutePos(pos), machine.getBlockState(), context.getLevel().getProfiler());
        }
    }

    private static void basin(GameTestHelper context, int radius) {
        for (int x = 3 - radius - 1; x <= 3 + radius + 1; x++) {
            for (int z = 3 - radius - 1; z <= 3 + radius + 1; z++) {
                context.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                context.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
    }

    private WaterPumpBlockEntity pump(GameTestHelper context) {
        context.setBlock(MACHINE, GCBlocks.WATER_PUMP);
        WaterPumpBlockEntity pump = context.getBlockEntity(MACHINE);
        pump.energyStorage().setEnergy(pump.energyStorage().getCapacity());
        return pump;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void pumpDrainsALoneSourceBelowIt(GameTestHelper context) {
        basin(context, 0);
        context.setBlock(MACHINE.below(), Blocks.WATER);
        var pump = pump(context);
        tick(context, pump, MACHINE, WaterPumpBlockEntity.TICKS_PER_BUCKET);
        context.assertValueEqual(pump.fluidStorage().slot(WaterPumpBlockEntity.WATER_TANK).getAmount(), WaterPumpBlockEntity.BUCKET, "one bucket pumped");
        context.assertBlockState(MACHINE.below(), state -> state.isAir(), () -> "a lone source is used up");
        tick(context, pump, MACHINE, 60);
        context.assertTrue(pump.getState().getStatus() == GCMachineStatuses.NO_WATER_SOURCE, "dry pump status: " + pump.getState().getStatus());
        context.assertValueEqual(pump.fluidStorage().slot(WaterPumpBlockEntity.WATER_TANK).getAmount(), WaterPumpBlockEntity.BUCKET, "nothing more to pump");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void pumpNeverDrainsASelfRefillingPool(GameTestHelper context) {
        basin(context, 1);
        for (int x = 2; x <= 4; x++) for (int z = 2; z <= 4; z++) context.setBlock(new BlockPos(x, 2, z), Blocks.WATER);
        var pump = pump(context);
        tick(context, pump, MACHINE, 3 * WaterPumpBlockEntity.TICKS_PER_BUCKET);
        context.assertValueEqual(pump.fluidStorage().slot(WaterPumpBlockEntity.WATER_TANK).getAmount(), 3 * WaterPumpBlockEntity.BUCKET, "three buckets pumped");
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                BlockPos pos = new BlockPos(x, 2, z);
                context.assertTrue(context.getLevel().getFluidState(context.absolutePos(pos)).isSource(), "pool block drained at " + pos);
            }
        }
        context.assertValueEqual(pump.readoutA(), -1, "readout shows an unlimited source");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void pumpDrainsAChannelFromItsFarEnds(GameTestHelper context) {
        for (int x = 0; x <= 6; x++) {
            context.setBlock(new BlockPos(x, 1, 3), Blocks.STONE);
            context.setBlock(new BlockPos(x, 2, 2), Blocks.STONE);
            context.setBlock(new BlockPos(x, 2, 4), Blocks.STONE);
        }
        context.setBlock(new BlockPos(0, 2, 3), Blocks.STONE);
        context.setBlock(new BlockPos(6, 2, 3), Blocks.STONE);
        for (int x = 1; x <= 5; x++) context.setBlock(new BlockPos(x, 2, 3), Blocks.WATER);
        BlockPos intake = context.absolutePos(MACHINE.below());
        var sources = WaterPumpLogic.scan(context.getLevel(), intake);
        context.assertValueEqual(sources.size(), 5, "every channel source found");
        context.assertTrue(sources.getFirst().distSqr(intake) == 4, "a far end is drained first, got " + sources.getFirst());
        context.assertTrue(!WaterPumpLogic.isInfinite(context.getLevel(), sources.getFirst()), "a channel end has only one source neighbour");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void pumpUnwaterlogsInsteadOfBreakingBlocks(GameTestHelper context) {
        basin(context, 0);
        context.setBlock(MACHINE.below(), Blocks.STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        var pump = pump(context);
        tick(context, pump, MACHINE, WaterPumpBlockEntity.TICKS_PER_BUCKET);
        context.assertValueEqual(pump.fluidStorage().slot(WaterPumpBlockEntity.WATER_TANK).getAmount(), WaterPumpBlockEntity.BUCKET, "waterlogged slab gave a bucket");
        context.assertBlockState(MACHINE.below(), state -> state.getBlock() instanceof SlabBlock && !state.getValue(BlockStateProperties.WATERLOGGED), () -> "slab kept, water removed");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void pumpWithoutPowerMovesNoWater(GameTestHelper context) {
        basin(context, 0);
        context.setBlock(MACHINE.below(), Blocks.WATER);
        var pump = pump(context);
        pump.energyStorage().setEnergy(0);
        tick(context, pump, MACHINE, 40);
        context.assertTrue(pump.fluidStorage().slot(WaterPumpBlockEntity.WATER_TANK).isEmpty(), "unpowered pump stays empty");
        context.assertTrue(context.getLevel().getFluidState(context.absolutePos(MACHINE.below())).isSource(), "source untouched");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void condenserRatesFollowMoisture(GameTestHelper context) {
        context.assertValueEqual(CondenserClimate.of(1).millibucketsPerSecond(), CondenserClimate.BASE_RATE, "temperate Earth air");
        context.assertValueEqual(CondenserClimate.of(2).millibucketsPerSecond(), 2 * CondenserClimate.BASE_RATE, "rain doubles the yield");
        context.assertValueEqual(CondenserClimate.of(0.25).millibucketsPerSecond(), 3, "deserts are dry");
        context.assertValueEqual(CondenserClimate.of(5).humidityPercent(), 100, "humidity readout caps at 100%");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void condenserCollectsFromOpenAirAndStopsWhenCovered(GameTestHelper context) {
        context.setBlock(MACHINE, GCBlocks.MOISTURE_CONDENSER);
        MoistureCondenserBlockEntity condenser = context.getBlockEntity(MACHINE);
        condenser.energyStorage().setEnergy(condenser.energyStorage().getCapacity());
        tick(context, condenser, MACHINE, 100);
        long collected = condenser.fluidStorage().slot(MoistureCondenserBlockEntity.WATER_TANK).getAmount();
        int rate = condenser.readoutB();
        context.assertTrue(rate > 0 && collected > 0, "overworld air should condense, rate " + rate);
        context.assertValueEqual(collected, rate * 5 * MoistureCondenserBlockEntity.MILLIBUCKET, "five seconds at the sampled rate");

        // The climate is sampled once per second of game time, so check a covered machine placed fresh.
        BlockPos covered = new BlockPos(5, 3, 3);
        context.setBlock(covered.above(), Blocks.STONE);
        context.setBlock(covered, GCBlocks.MOISTURE_CONDENSER);
        MoistureCondenserBlockEntity blocked = context.getBlockEntity(covered);
        blocked.energyStorage().setEnergy(blocked.energyStorage().getCapacity());
        tick(context, blocked, covered, 40);
        context.assertTrue(blocked.getState().getStatus() == GCMachineStatuses.INTAKE_BLOCKED, "covered status: " + blocked.getState().getStatus());
        context.assertTrue(blocked.fluidStorage().slot(MoistureCondenserBlockEntity.WATER_TANK).isEmpty(), "no water through a blocked intake");
        context.succeed();
    }

    private WaterElectrolyzerBlockEntity electrolyzer(GameTestHelper context) {
        context.setBlock(MACHINE, GCBlocks.WATER_ELECTROLYZER);
        return context.getBlockEntity(MACHINE);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void electrolysisMakesTwiceAsMuchHydrogenAsOxygen(GameTestHelper context) {
        var machine = electrolyzer(context);
        machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK).set(Fluids.WATER, 100 * MILLIBUCKET);
        machine.doLiquefaction();
        context.assertValueEqual(machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK).getAmount(), 90 * MILLIBUCKET, "ten mB water used");
        context.assertTrue(machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.OXYGEN_TANK).getResource() == Gases.OXYGEN, "oxygen tank holds oxygen");
        context.assertValueEqual(machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.OXYGEN_TANK).getAmount(), 10 * MILLIBUCKET, "ten mB oxygen");
        context.assertTrue(machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.HYDROGEN_TANK).getResource() == Gases.HYDROGEN, "hydrogen tank holds hydrogen");
        context.assertValueEqual(machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.HYDROGEN_TANK).getAmount(), 20 * MILLIBUCKET, "twenty mB hydrogen");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void electrolysisNeedsPowerAndRoomForBothGases(GameTestHelper context) {
        var machine = electrolyzer(context);
        var water = machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK);
        water.set(Fluids.WATER, 500 * MILLIBUCKET);
        tick(context, machine, MACHINE, 20);
        context.assertValueEqual(water.getAmount(), 500 * MILLIBUCKET, "no power, no electrolysis");

        machine.energyStorage().setEnergy(100000);
        var hydrogen = machine.fluidStorage().slot(WaterElectrolyzerBlockEntity.HYDROGEN_TANK);
        hydrogen.set(Gases.HYDROGEN, hydrogen.getCapacity());
        tick(context, machine, MACHINE, 20);
        context.assertValueEqual(water.getAmount(), 500 * MILLIBUCKET, "a full hydrogen tank stalls the cell");
        context.assertTrue(machine.getState().getStatus() == MachineStatuses.OUTPUT_FULL, "stalled status: " + machine.getState().getStatus());

        hydrogen.set(null, 0);
        tick(context, machine, MACHINE, 20);
        context.assertTrue(water.getAmount() < 500 * MILLIBUCKET, "runs again once there is room");
        context.assertTrue(machine.getState().getStatus() == GCMachineStatuses.ELECTROLYZING, "working status: " + machine.getState().getStatus());
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void waterAndGasMachinesConnectToPipes(GameTestHelper context) {
        var blocks = new net.minecraft.world.level.block.Block[]{GCBlocks.WATER_PUMP, GCBlocks.MOISTURE_CONDENSER, GCBlocks.WATER_ELECTROLYZER,
                GCBlocks.METHANE_SYNTHESIZER, GCBlocks.GAS_LIQUEFIER};
        BlockPos[] spots = {new BlockPos(1, 2, 1), new BlockPos(3, 2, 1), new BlockPos(5, 2, 1), new BlockPos(1, 2, 4), new BlockPos(3, 2, 4)};
        for (int i = 0; i < blocks.length; i++) context.setBlock(spots[i], blocks[i]);
        // Face defaults are applied on a machine's first tick, not on placement.
        context.runAfterDelay(5, () -> {
            for (int i = 0; i < blocks.length; i++) {
                BlockPos pos = context.absolutePos(spots[i]);
                boolean exposed = false;
                for (Direction direction : Direction.values()) {
                    exposed |= FluidStorage.SIDED.find(context.getLevel(), pos, direction) != null;
                }
                context.assertTrue(exposed, blocks[i] + " exposes no fluid storage to pipes");
            }
            context.succeed();
        });
    }
}

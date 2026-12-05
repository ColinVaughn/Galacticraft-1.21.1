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
import dev.galacticraft.machinelib.api.filter.ResourceFilters;
import dev.galacticraft.machinelib.api.machine.MachineStatus;
import dev.galacticraft.machinelib.api.machine.MachineStatuses;
import dev.galacticraft.machinelib.api.menu.MachineMenu;
import dev.galacticraft.machinelib.api.storage.MachineEnergyStorage;
import dev.galacticraft.machinelib.api.storage.MachineFluidStorage;
import dev.galacticraft.machinelib.api.storage.MachineItemStorage;
import dev.galacticraft.machinelib.api.storage.StorageSpec;
import dev.galacticraft.machinelib.api.storage.slot.FluidResourceSlot;
import dev.galacticraft.machinelib.api.storage.slot.ItemResourceSlot;
import dev.galacticraft.machinelib.api.transfer.TransferType;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.machine.GCMachineStatuses;
import dev.galacticraft.mod.screen.GCMenuTypes;
import dev.galacticraft.mod.screen.GasProcessingMenu;
import dev.galacticraft.mod.util.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class WaterElectrolyzerBlockEntity extends GasProcessingBlockEntity {
    public static final int CHARGE_SLOT = 0, WATER_INPUT_SLOT = 1, OXYGEN_OUTPUT_SLOT = 2, HYDROGEN_OUTPUT_SLOT = 3;
    public static final int WATER_TANK = 0, OXYGEN_TANK = 1, HYDROGEN_TANK = 2;
    public static final long ENERGY_PER_TICK = 50;
    public static final long WATER_PER_CYCLE = 10 * MILLIBUCKET;

    private static final StorageSpec SPEC = StorageSpec.of(
            MachineItemStorage.spec(
                    ItemResourceSlot.builder(TransferType.TRANSFER).pos(34, 50).capacity(1).filter(ResourceFilters.CAN_EXTRACT_ENERGY),
                    ItemResourceSlot.builder(TransferType.PROCESSING).pos(7, 7).capacity(1).filter(ResourceFilters.canExtractFluid(Fluids.WATER)),
                    outputSlot(132, Gases.OXYGEN),
                    outputSlot(153, Gases.HYDROGEN)
            ),
            MachineEnergyStorage.spec(Galacticraft.CONFIG.machineEnergyStorageSize(), ENERGY_PER_TICK * 2, 0),
            MachineFluidStorage.spec(
                    FluidResourceSlot.builder(TransferType.INPUT).pos(7, 28).height(38).unmarked().capacity(FluidUtil.bucketsToDroplets(4)).filter(ResourceFilters.ofResource(Fluids.WATER)),
                    FluidResourceSlot.builder(TransferType.OUTPUT).pos(132, 28).height(38).unmarked().capacity(FluidUtil.bucketsToDroplets(2)).filter(ResourceFilters.ofResource(Gases.OXYGEN)),
                    FluidResourceSlot.builder(TransferType.OUTPUT).pos(153, 28).height(38).unmarked().capacity(FluidUtil.bucketsToDroplets(4)).filter(ResourceFilters.ofResource(Gases.HYDROGEN))
            )
    );

    private static ItemResourceSlot.Spec outputSlot(int x, Fluid gas) {
        return ItemResourceSlot.builder(TransferType.PROCESSING).pos(x, 7).capacity(1)
                .filter((item, components) -> item == GCItems.ATMOSPHERIC_VALVE || ResourceFilters.canInsertFluid(gas).test(item, components));
    }

    public WaterElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(GCBlockEntityTypes.WATER_ELECTROLYZER, pos, state, SPEC, ENERGY_PER_TICK, 10);
    }

    @Override
    protected void tickConstant(ServerLevel level, BlockPos pos, BlockState state, ProfilerFiller profiler) {
        super.tickConstant(level, pos, state, profiler);
        takeFluidFromSlot(WATER_INPUT_SLOT, WATER_TANK, Fluids.WATER);
        drainOrVent(OXYGEN_OUTPUT_SLOT, OXYGEN_TANK);
        drainOrVent(HYDROGEN_OUTPUT_SLOT, HYDROGEN_TANK);
    }

    @Override
    public boolean canProcess() {
        return !isManuallyDisabled() && !fluidStorage().slot(WATER_TANK).isEmpty()
                && !fluidStorage().slot(OXYGEN_TANK).isFull() && !fluidStorage().slot(HYDROGEN_TANK).isFull();
    }

    @Override
    public void doLiquefaction() {
        FluidResourceSlot water = fluidStorage().slot(WATER_TANK);
        FluidResourceSlot oxygen = fluidStorage().slot(OXYGEN_TANK);
        FluidResourceSlot hydrogen = fluidStorage().slot(HYDROGEN_TANK);
        long amount = Math.min(Math.min(water.getAmount(), WATER_PER_CYCLE),
                Math.min(oxygen.tryInsert(Gases.OXYGEN, WATER_PER_CYCLE), hydrogen.tryInsert(Gases.HYDROGEN, 2 * WATER_PER_CYCLE) / 2));
        if (amount <= 0) return;
        water.extract(Fluids.WATER, amount);
        oxygen.insert(Gases.OXYGEN, amount);
        hydrogen.insert(Gases.HYDROGEN, 2 * amount);
        setChanged();
    }

    @Override protected MachineStatus workingStatus() { return GCMachineStatuses.ELECTROLYZING; }

    @Override
    protected MachineStatus blockedStatus() {
        if (fluidStorage().slot(WATER_TANK).isEmpty()) return GCMachineStatuses.NOT_ENOUGH_WATER;
        return MachineStatuses.OUTPUT_FULL;
    }

    @Override
    public MachineMenu<?> createMenu(int syncId, Inventory inventory, Player player) {
        return new GasProcessingMenu<>(GCMenuTypes.WATER_ELECTROLYZER, syncId, player, this);
    }
}

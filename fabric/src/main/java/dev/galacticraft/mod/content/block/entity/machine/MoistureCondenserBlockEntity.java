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

import com.mojang.datafixers.util.Pair;
import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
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
import dev.galacticraft.machinelib.api.util.FluidSource;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.machine.GCMachineStatuses;
import dev.galacticraft.mod.screen.GCMenuTypes;
import dev.galacticraft.mod.screen.WaterMachineMenu;
import dev.galacticraft.mod.util.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MoistureCondenserBlockEntity extends MachineBlockEntity implements WaterMachineMenu.Readout {
    public static final int CHARGE_SLOT = 0, BUCKET_SLOT = 1;
    public static final int WATER_TANK = 0;
    public static final long ENERGY_PER_TICK = 20;
    public static final long MILLIBUCKET = FluidUtil.bucketsToDroplets(1) / 1000;
    public static final long CAPACITY = FluidUtil.bucketsToDroplets(4);
    private static final int SAMPLE_INTERVAL = 20;

    private static final StorageSpec SPEC = StorageSpec.of(
            MachineItemStorage.spec(
                    ItemResourceSlot.builder(TransferType.TRANSFER).pos(8, 62).capacity(1)
                            .filter(ResourceFilters.CAN_EXTRACT_ENERGY)
                            .icon(Pair.of(InventoryMenu.BLOCK_ATLAS, Constant.SlotSprite.ENERGY)),
                    ItemResourceSlot.builder(TransferType.PROCESSING).pos(152, 62).capacity(1)
                            .filter(ResourceFilters.canInsertFluid(Fluids.WATER))
                            .icon(Pair.of(InventoryMenu.BLOCK_ATLAS, Constant.SlotSprite.BUCKET))
            ),
            MachineEnergyStorage.spec(Galacticraft.CONFIG.machineEnergyStorageSize(), ENERGY_PER_TICK * 2, 0),
            MachineFluidStorage.spec(
                    FluidResourceSlot.builder(TransferType.OUTPUT).pos(152, 8).capacity(CAPACITY)
                            .filter(ResourceFilters.ofResource(Fluids.WATER))
            )
    );

    private final FluidSource fluidSource = new FluidSource(this);
    private CondenserClimate.Sample climate;
    // Rates are in mB per second; this carries the fraction of a droplet a tick can't hand out.
    private long pending;

    public MoistureCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(GCBlockEntityTypes.MOISTURE_CONDENSER, pos, state, SPEC);
    }

    @Override
    protected void tickConstant(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ProfilerFiller profiler) {
        super.tickConstant(level, pos, state, profiler);
        this.chargeFromSlot(CHARGE_SLOT);
        this.drainFluidToSlot(BUCKET_SLOT, WATER_TANK);
        this.fluidSource.trySpreadFluids(level, pos, state);
        if (this.climate == null || (level.getGameTime() + pos.asLong()) % SAMPLE_INTERVAL == 0) {
            this.climate = CondenserClimate.sample(level, pos);
        }
    }

    @Override
    protected @NotNull MachineStatus tick(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ProfilerFiller profiler) {
        if (this.climate == null) this.climate = CondenserClimate.sample(level, pos);
        if (this.climate.blocked()) return GCMachineStatuses.INTAKE_BLOCKED;
        if (this.climate.millibucketsPerSecond() <= 0) return GCMachineStatuses.TOO_DRY;
        FluidResourceSlot tank = this.fluidStorage().slot(WATER_TANK);
        if (tank.isFull()) return MachineStatuses.OUTPUT_FULL;
        if (!this.energyStorage().canExtract(ENERGY_PER_TICK)) return MachineStatuses.NOT_ENOUGH_ENERGY;

        this.energyStorage().extract(ENERGY_PER_TICK);
        this.pending += this.climate.millibucketsPerSecond() * MILLIBUCKET;
        long droplets = this.pending / 20;
        this.pending -= droplets * 20;
        if (droplets > 0) tank.insert(Fluids.WATER, Math.min(droplets, tank.getCapacity() - tank.getAmount()));
        return GCMachineStatuses.CONDENSING;
    }

    public CondenserClimate.Sample getClimate() {
        return this.climate;
    }

    @Override
    public int readoutA() {
        return this.climate == null ? 0 : this.climate.humidityPercent();
    }

    @Override
    public int readoutB() {
        return this.climate == null ? 0 : this.climate.millibucketsPerSecond();
    }

    @Override
    public @Nullable MachineMenu<? extends MachineBlockEntity> createMenu(int syncId, Inventory inventory, Player player) {
        return new WaterMachineMenu<>(GCMenuTypes.MOISTURE_CONDENSER, syncId, player, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putLong("pending", this.pending);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        this.pending = Math.clamp(tag.getLong("pending"), 0, 19);
        this.climate = null;
    }
}

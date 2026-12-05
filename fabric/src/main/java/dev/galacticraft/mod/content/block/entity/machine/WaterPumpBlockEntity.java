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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;

public class WaterPumpBlockEntity extends MachineBlockEntity implements WaterMachineMenu.Readout {
    public static final int CHARGE_SLOT = 0, BUCKET_SLOT = 1;
    public static final int WATER_TANK = 0;
    public static final long ENERGY_PER_TICK = 30;
    public static final int TICKS_PER_BUCKET = 10;
    public static final long BUCKET = FluidUtil.bucketsToDroplets(1);
    public static final long CAPACITY = FluidUtil.bucketsToDroplets(8);
    private static final int RESCAN_DELAY = 40;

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
    private final ArrayDeque<BlockPos> sources = new ArrayDeque<>();
    private long nextScan;
    private int progress;
    private boolean infinite;

    public WaterPumpBlockEntity(BlockPos pos, BlockState state) {
        super(GCBlockEntityTypes.WATER_PUMP, pos, state, SPEC);
    }

    @Override
    protected void tickConstant(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ProfilerFiller profiler) {
        super.tickConstant(level, pos, state, profiler);
        this.chargeFromSlot(CHARGE_SLOT);
        this.drainFluidToSlot(BUCKET_SLOT, WATER_TANK);
        this.fluidSource.trySpreadFluids(level, pos, state);
    }

    @Override
    protected @NotNull MachineStatus tick(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ProfilerFiller profiler) {
        FluidResourceSlot tank = this.fluidStorage().slot(WATER_TANK);
        if (tank.tryInsert(Fluids.WATER, BUCKET) < BUCKET) return MachineStatuses.OUTPUT_FULL;

        if (this.sources.isEmpty() && level.getGameTime() >= this.nextScan) this.rescan(level, pos);
        if (this.sources.isEmpty()) {
            this.progress = 0;
            return GCMachineStatuses.NO_WATER_SOURCE;
        }
        if (!this.energyStorage().canExtract(ENERGY_PER_TICK)) return MachineStatuses.NOT_ENOUGH_ENERGY;

        this.energyStorage().extract(ENERGY_PER_TICK);
        if (++this.progress >= TICKS_PER_BUCKET) {
            this.progress = 0;
            if (this.pumpOnce(level)) {
                tank.insert(Fluids.WATER, BUCKET);
                if (level.getGameTime() % 40 < TICKS_PER_BUCKET) {
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.2F, 0.7F);
                }
            }
        }
        return GCMachineStatuses.PUMPING;
    }

    private boolean pumpOnce(ServerLevel level) {
        while (!this.sources.isEmpty()) {
            BlockPos source = this.sources.peek();
            if (!level.isLoaded(source) || !WaterPumpLogic.isPumpable(level, source)) {
                this.sources.poll();
                continue;
            }
            if (WaterPumpLogic.isInfinite(level, source)) {
                this.infinite = true;
                return true;
            }
            this.infinite = false;
            this.sources.poll();
            if (WaterPumpLogic.drain(level, source)) return true;
        }
        return false;
    }

    private void rescan(ServerLevel level, BlockPos pos) {
        this.sources.clear();
        this.sources.addAll(WaterPumpLogic.scan(level, pos.below()));
        this.infinite = !this.sources.isEmpty() && WaterPumpLogic.isInfinite(level, this.sources.peek());
        this.nextScan = level.getGameTime() + RESCAN_DELAY;
    }

    @Override
    protected void tickDisabled(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ProfilerFiller profiler) {
        this.progress = 0;
    }

    /** Known sources, or -1 when a source refills (unlimited). */
    @Override
    public int readoutA() {
        return this.infinite ? -1 : this.sources.size();
    }

    @Override
    public int readoutB() {
        return this.progress;
    }

    @Override
    public @Nullable MachineMenu<? extends MachineBlockEntity> createMenu(int syncId, Inventory inventory, Player player) {
        return new WaterMachineMenu<>(GCMenuTypes.WATER_PUMP, syncId, player, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("progress", this.progress);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        this.progress = Math.clamp(tag.getInt("progress"), 0, TICKS_PER_BUCKET - 1);
        this.sources.clear();
        this.nextScan = 0;
    }
}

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

package dev.galacticraft.neoforge.compat.create;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Makes {@link #ENERGY_PER_RPM} energy per tick for every RPM. */
public class KineticGeneratorBlockEntity extends KineticBlockEntity {
    public static final double ENERGY_PER_RPM = 0.5;
    public static final int CAPACITY = 20_000;
    private static final int MAX_PUSH = 1_000;

    private int energy;
    private double fraction;

    private final IEnergyStorage output = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) {
            int taken = Math.min(amount, KineticGeneratorBlockEntity.this.energy);
            if (!simulate && taken > 0) {
                KineticGeneratorBlockEntity.this.energy -= taken;
                KineticGeneratorBlockEntity.this.setChanged();
            }
            return taken;
        }
        @Override public int getEnergyStored() { return KineticGeneratorBlockEntity.this.energy; }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return false; }
    };

    public KineticGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public @Nullable IEnergyStorage energy(@Nullable Direction side) {
        return side != null && side.getAxis() == this.getBlockState().getValue(KineticGeneratorBlock.AXIS) ? null : this.output;
    }

    public int getEnergy() {
        return this.energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) return;
        this.fraction += Math.abs(this.getSpeed()) * ENERGY_PER_RPM;
        int made = (int) this.fraction;
        this.fraction -= made;
        if (made > 0) this.energy = Math.min(CAPACITY, this.energy + made);
        if (this.energy <= 0) return;
        Direction.Axis axis = this.getBlockState().getValue(KineticGeneratorBlock.AXIS);
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() == axis || this.energy <= 0) continue;
            IEnergyStorage target = this.level.getCapability(Capabilities.EnergyStorage.BLOCK, this.worldPosition.relative(direction), direction.getOpposite());
            if (target == null || !target.canReceive()) continue;
            this.energy -= target.receiveEnergy(Math.min(this.energy, MAX_PUSH), false);
        }
        this.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable(CreateCompat.GENERATING_KEY,
                (int) (Math.abs(this.getSpeed()) * ENERGY_PER_RPM), this.energy, CAPACITY).withStyle(ChatFormatting.AQUA)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", this.energy);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.energy = tag.getInt("Energy");
    }
}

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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WaterPumpLogic {
    public static final int HORIZONTAL_RADIUS = 24;
    public static final int MAX_DEPTH = 48;
    public static final int MAX_SCANNED = 4096;

    private WaterPumpLogic() {}

    public static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    /** Kelp and seagrass hold a source but can't give it up, so they are flowed through, not drained. */
    public static boolean isPumpable(Level level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource() && level.getBlockState(pos).getBlock() instanceof BucketPickup;
    }

    /** Highest then farthest first, so a pool drains top-down and edges-inward rather than holing under the pump. */
    public static List<BlockPos> scan(Level level, BlockPos intake) {
        if (!isWater(level, intake)) return List.of();
        List<BlockPos> sources = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(intake);
        queue.add(intake);
        while (!queue.isEmpty() && visited.size() < MAX_SCANNED) {
            BlockPos pos = queue.poll();
            if (isPumpable(level, pos)) sources.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.getY() > intake.getY() || intake.getY() - next.getY() > MAX_DEPTH
                        || Math.abs(next.getX() - intake.getX()) > HORIZONTAL_RADIUS
                        || Math.abs(next.getZ() - intake.getZ()) > HORIZONTAL_RADIUS
                        || !level.isLoaded(next) || !visited.add(next) || !isWater(level, next)) {
                    continue;
                }
                queue.add(next);
            }
        }
        sources.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).reversed()
                .thenComparing(Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(intake)).reversed()));
        return sources;
    }

    /** Mirrors vanilla's water source conversion rule. */
    public static boolean isInfinite(Level level, BlockPos pos) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION)) return false;
        int neighbours = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            FluidState fluid = level.getFluidState(pos.relative(direction));
            if (fluid.is(FluidTags.WATER) && fluid.isSource()) neighbours++;
        }
        if (neighbours < 2) return false;
        BlockPos below = pos.below();
        FluidState belowFluid = level.getFluidState(below);
        return level.getBlockState(below).isSolid() || belowFluid.is(FluidTags.WATER) && belowFluid.isSource();
    }

    public static boolean drain(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BucketPickup pickup)) return false;
        return !pickup.pickupBlock(null, level, pos, state).isEmpty();
    }
}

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

package dev.galacticraft.mod.machine;

import dev.galacticraft.mod.tag.GCBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * How air moves between blocks. A thin wall or pane whose full-height sides cross its block splits it
 * into separate pockets of air, one per side, so it is walked as several cells instead of one.
 */
public final class SealGeometry {
    /** {@link Cell#region()} of a cell that is a whole block. */
    public static final int WHOLE = 0;
    /** Bounds the search from a head inside a split block for the air it touches. */
    private static final int MAX_REGIONS_SEARCHED = 16;

    // Quadrants run clockwise from the north-west: 0 NW, 1 NE, 2 SE, 3 SW. Arm q lies between quadrants q and q + 1.
    private static final Direction[] ARMS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    /** A block, or one pocket of a split block given as a mask of its quadrants. */
    public record Cell(BlockPos pos, int region) {
    }

    private SealGeometry() {
    }

    /** Each quadrant's pocket as a quadrant mask, or null when the block is not split. */
    public static int @Nullable [] regions(BlockState state) {
        if (!state.is(GCBlockTags.SEALABLE_PARTITIONS) || state.is(GCBlockTags.UNSEALABLE)) return null;
        int arms = 0;
        for (int q = 0; q < 4; q++) {
            if (reachesFullHeight(state, ARMS[q])) arms |= 1 << q;
        }
        if (Integer.bitCount(arms) < 2) return null;

        int[] regions = new int[4];
        int start = Integer.numberOfTrailingZeros(arms);
        int pocket = 0;
        for (int i = 1; i <= 4; i++) {
            int q = (start + i) & 3;
            pocket |= 1 << q;
            if ((arms & 1 << q) != 0) {
                for (int member = 0; member < 4; member++) {
                    if ((pocket & 1 << member) != 0) regions[member] = pocket;
                }
                pocket = 0;
            }
        }
        return regions;
    }

    /** A low wall side leaves a gap over its top, so only a tall one divides the block. */
    private static boolean reachesFullHeight(BlockState state, Direction side) {
        BooleanProperty connected = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
        if (state.hasProperty(connected)) return state.getValue(connected);
        EnumProperty<WallSide> wallSide = switch (side) {
            case NORTH -> WallBlock.NORTH_WALL;
            case SOUTH -> WallBlock.SOUTH_WALL;
            case WEST -> WallBlock.WEST_WALL;
            default -> WallBlock.EAST_WALL;
        };
        return state.hasProperty(wallSide) && state.getValue(wallSide) == WallSide.TALL;
    }

    public static boolean isSealedFace(BlockGetter level, BlockState state, BlockPos pos, Direction direction) {
        if (state.is(GCBlockTags.UNSEALABLE)) return false;
        return state.isFaceSturdy(level, pos, direction) || state.is(GCBlockTags.SEALABLE);
    }

    /**
     * Hands {@code into} every cell air in {@code cell} reaches directly, and null for each way out into a
     * block {@code states} does not know.
     */
    public static void neighbors(BlockGetter level, Function<BlockPos, @Nullable BlockState> states,
                                 Cell cell, BlockState state, Consumer<@Nullable Cell> into) {
        boolean whole = cell.region() == WHOLE;
        for (Direction direction : Direction.values()) {
            boolean vertical = direction.getAxis() == Direction.Axis.Y;
            int touching = touchingQuadrants(level, cell, state, whole, vertical, direction);
            if (touching == -1) continue;
            neighborsAcross(level, states, cell.pos(), direction, vertical, touching, into);
        }
    }

    /** -1 when air cannot leave that way. */
    private static int touchingQuadrants(BlockGetter level, Cell cell, BlockState state, boolean whole, boolean vertical, Direction direction) {
        if (vertical || whole) {
            if (isSealedFace(level, state, cell.pos(), direction)) return -1;
            return vertical ? (whole ? 0b1111 : cell.region()) : faceQuadrants(direction);
        }
        // The arms meet the face in its middle, so each half stays open.
        int touching = cell.region() & faceQuadrants(direction);
        return touching == 0 ? -1 : touching;
    }

    private static void neighborsAcross(BlockGetter level, Function<BlockPos, @Nullable BlockState> states, BlockPos pos,
                                        Direction direction, boolean vertical, int touching, Consumer<@Nullable Cell> into) {
        BlockPos next = pos.relative(direction);
        BlockState nextState = states.apply(next);
        if (nextState == null) {
            into.accept(null);
            return;
        }
        int[] nextRegions = regions(nextState);
        if (nextRegions == null || vertical) {
            if (isSealedFace(level, nextState, next, direction.getOpposite())) return;
            if (nextRegions == null) {
                into.accept(new Cell(next, WHOLE));
                return;
            }
        }
        int across = vertical ? touching : mirror(touching, direction);
        int handed = 0;
        for (int q = 0; q < 4; q++) {
            if ((across & 1 << q) == 0 || (handed & nextRegions[q]) != 0) continue;
            handed |= nextRegions[q];
            into.accept(new Cell(next, nextRegions[q]));
        }
    }

    private static int faceQuadrants(Direction direction) {
        return switch (direction) {
            case NORTH -> 0b0011;
            case EAST -> 0b0110;
            case SOUTH -> 0b1100;
            default -> 0b1001;
        };
    }

    /** The same quadrants as seen from the block across the face. */
    private static int mirror(int quadrants, Direction direction) {
        if (direction.getAxis() == Direction.Axis.Z) {
            return (Integer.reverse(quadrants) >>> 28) & 0b1111;
        }
        return ((quadrants & 0b0101) << 1) | ((quadrants & 0b1010) >> 1);
    }

    /** Split blocks hold no air themselves, so a point inside one breathes if its pocket touches breathable air. */
    public static boolean isBreathableInside(Level level, BlockPos pos, double x, double z) {
        BlockState state = level.getBlockState(pos);
        int[] regions = regions(state);
        if (regions == null) return false;
        boolean north = z - pos.getZ() < 0.5;
        boolean west = x - pos.getX() < 0.5;
        int quadrant = north ? (west ? 0 : 1) : (west ? 3 : 2);

        Cell start = new Cell(pos, regions[quadrant]);
        Deque<Cell> queue = new ArrayDeque<>();
        Set<Cell> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        boolean[] breathable = {false};
        Function<BlockPos, @Nullable BlockState> states = next -> level.isLoaded(next) ? level.getBlockState(next) : null;
        for (int searched = 0; searched < MAX_REGIONS_SEARCHED && !queue.isEmpty(); searched++) {
            Cell cell = queue.poll();
            neighbors(level, states, cell, level.getBlockState(cell.pos()), next -> {
                if (next == null) return;
                if (next.region() == WHOLE) {
                    if (level.isBreathable(next.pos())) breathable[0] = true;
                } else if (seen.add(next)) {
                    queue.add(next);
                }
            });
            if (breathable[0]) return true;
        }
        return false;
    }
}

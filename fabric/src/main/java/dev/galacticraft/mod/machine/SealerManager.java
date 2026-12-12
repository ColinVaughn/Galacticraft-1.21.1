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

package dev.galacticraft.mod.machine;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.block.entity.machine.OxygenSealerBlockEntity;
import dev.galacticraft.mod.network.s2c.SensorGlassesLeakPayload;
import dev.galacticraft.mod.tag.GCBlockTags;
import dev.galacticraft.mod.tag.GCItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.*;

import static dev.galacticraft.mod.content.block.entity.machine.OxygenSealerBlockEntity.SEAL_CHECK_TIME;

public class SealerManager {

    private static class SpaceToSeal {

        private final List<OxygenSealerBlockEntity> sealers = new ArrayList<>();
        private final Set<BlockPos> blocksToSeal = new HashSet<>();
        private final Deque<BlockPos> floodFillQueue = new ArrayDeque<>();
        private final Map<BlockPos, BlockPos> routeParents = new HashMap<>();
        private BlockPos leakEnd;
        /**
         * Whether the fill is enclosed within the volume budget. Joining a known enclosed space can
         * leave queued positions, so queue emptiness does not determine this.
         */
        private boolean enclosed = false;
        private boolean reachesUnloaded = false;

        public SpaceToSeal(OxygenSealerBlockEntity sealer) {
            sealers.add(sealer);
            BlockPos start = sealer.getBlockPos().offset(0, 1, 0);
            floodFillQueue.add(start);
            routeParents.put(start, null);
        }

        public boolean willSealSucceed() {
            return enclosed && !reachesUnloaded;
        }

        public boolean isUndecided() {
            return enclosed && reachesUnloaded;
        }

        public List<BlockPos> leakTrace() {
            if (this.leakEnd == null) return List.of();
            LinkedList<BlockPos> trace = new LinkedList<>();
            BlockPos cursor = this.leakEnd;
            while (cursor != null) {
                trace.addFirst(cursor);
                cursor = this.routeParents.get(cursor);
            }
            // Legacy only followed 90 parent links. Keep the packet and particle count bounded the same way.
            return trace.size() > 91 ? List.copyOf(trace.subList(0, 91)) : List.copyOf(trace);
        }

    }

    private final Level level;
    private final Map<BlockPos, OxygenSealerBlockEntity> sealers = new HashMap<>();
    private final Map<BlockPos, SealerState> sealerStates = new HashMap<>();
    /** Kept after a sealer's chunk unloads, so its room keeps its air. */
    private final Map<BlockPos, Set<BlockPos>> heldBySealer = new HashMap<>();
    private final Set<BlockPos> sealedBlocks = new HashSet<>();
    private final Set<BlockPos> observedBlocks = new HashSet<>();
    private final Map<ServerPlayer, List<BlockPos>> sentLeakTraces = new HashMap<>();
    private boolean sealUpdateQueued = false;
    private boolean hasUnsettledSpaces = false;

    public SealerManager(Level level) {
        this.level = level;
    }

    private static final double MAX_SEALER_VOLUME = 1024;

    public void tick() {
        for (Map.Entry<BlockPos, OxygenSealerBlockEntity> entry : this.sealers.entrySet()) {
            SealerState state = this.sealerStates.get(entry.getKey());
            if (state == null) {
                state = new SealerState();
                this.sealerStates.put(entry.getKey(), state);
            }
            if (state.update(entry.getValue())) {
                this.sealUpdateQueued = true;
            }
        }

        // Sealed spaces are event-driven. Open spaces, and those cut short by an unloaded chunk, retry periodically.
        if (this.sealUpdateQueued
                || (this.hasUnsettledSpaces && this.level.getGameTime() % SEAL_CHECK_TIME == 0)) {
            updateSealedBlocks();
        }

        if (!this.sentLeakTraces.isEmpty()) {
            // The client clears its trace in these cases, so it must be resent.
            this.sentLeakTraces.keySet().removeIf(player -> player.isRemoved() || player.level() != this.level
                    || !wearsSensorGlasses(player));
        }
    }

    public void updateSealedBlocks() {
        if (level.isClientSide) return;

        // If the level is breathable oxygen sealers don't change anything
        if (level.getDefaultBreathable()) return;

        if (level.getServer() != null && !level.getServer().isReady()) {
            Constant.LOGGER.debug("World is not fully loaded, skipping sealing calculation");
            return;
        }

        this.sealUpdateQueued = false;
        // Unsealing can load a chunk whose sealers register mid-pass.
        List<OxygenSealerBlockEntity> sealersThisPass = List.copyOf(this.sealers.values());
        Set<SpaceToSeal> spacesToSeal = new HashSet<>();
        Set<BlockPos> nextObservedBlocks = new HashSet<>();
        for (OxygenSealerBlockEntity sealer : sealersThisPass) {
            if (!sealer.canSeal()) continue;

            // Flood fill to find all blocks this sealer is trying to seal
            SpaceToSeal spaceToSeal = new SpaceToSeal(sealer);
            this.floodFillSpace(spaceToSeal, spacesToSeal, nextObservedBlocks);
            spacesToSeal.add(spaceToSeal);
        }

        Map<BlockPos, Set<BlockPos>> nextHeld = new HashMap<>();
        // Sealers in unloaded chunks keep their rooms.
        this.heldBySealer.forEach((pos, held) -> {
            if (!this.sealers.containsKey(pos)) nextHeld.put(pos, held);
        });
        Set<OxygenSealerBlockEntity> sealedSealers = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean unsettled = false;
        for (SpaceToSeal spaceToSeal : spacesToSeal) {
            if (spaceToSeal.willSealSucceed()) {
                for (OxygenSealerBlockEntity sealer : spaceToSeal.sealers) {
                    sealedSealers.add(sealer);
                    nextHeld.put(sealer.getBlockPos(), spaceToSeal.blocksToSeal);
                }
            } else if (spaceToSeal.isUndecided()) {
                unsettled = true;
                Set<BlockPos> carried = this.carriedBlocks(spaceToSeal);
                for (OxygenSealerBlockEntity sealer : spaceToSeal.sealers) {
                    if (!sealer.isSealed()) continue;
                    sealedSealers.add(sealer);
                    nextHeld.put(sealer.getBlockPos(), carried);
                }
            } else {
                unsettled = true;
            }
        }

        for (OxygenSealerBlockEntity sealer : sealersThisPass) {
            sealer.setSealed(sealedSealers.contains(sealer));
        }
        Set<BlockPos> nextSealedBlocks = new HashSet<>();
        nextHeld.values().forEach(nextSealedBlocks::addAll);
        this.heldBySealer.clear();
        this.heldBySealer.putAll(nextHeld);
        this.updateBreathability(nextSealedBlocks);

        this.sealedBlocks.clear();
        this.sealedBlocks.addAll(nextSealedBlocks);
        this.observedBlocks.clear();
        this.observedBlocks.addAll(nextObservedBlocks);
        this.hasUnsettledSpaces = unsettled;
        this.syncLeakTraces(spacesToSeal);
    }

    /** Previously held blocks plus loaded air, so a sealer reloaded after a restart keeps its room. */
    private Set<BlockPos> carriedBlocks(SpaceToSeal spaceToSeal) {
        Set<BlockPos> carried = new HashSet<>();
        boolean anySealed = false;
        for (OxygenSealerBlockEntity sealer : spaceToSeal.sealers) {
            if (!sealer.isSealed()) continue;
            anySealed = true;
            Set<BlockPos> held = this.heldBySealer.get(sealer.getBlockPos());
            if (held != null) carried.addAll(held);
        }
        if (anySealed) {
            for (BlockPos pos : spaceToSeal.blocksToSeal) {
                if (this.level.isBreathable(pos)) carried.add(pos);
            }
        }
        return carried;
    }

    private void floodFillSpace(SpaceToSeal spaceToSeal, Set<SpaceToSeal> spacesToSeal, Set<BlockPos> nextObservedBlocks) {
        // Draining the queue means every direction ran into a boundary; only the volume budget
        // running out leaves the space genuinely open.
        boolean withinBudget = true;
        while (!spaceToSeal.floodFillQueue.isEmpty()) {
            BlockPos pos = spaceToSeal.floodFillQueue.pollFirst();
            if (spaceToSeal.blocksToSeal.contains(pos)) continue;
            nextObservedBlocks.add(pos);
            BlockState blockState = this.loadedBlockState(pos);
            if (blockState == null) {
                spaceToSeal.reachesUnloaded = true;
                continue;
            }
            if (this.isFullySealedBlock(blockState, pos)) continue;

            spaceToSeal.blocksToSeal.add(pos);
            this.enqueueUnsealedNeighbors(spaceToSeal, pos, blockState, nextObservedBlocks);

            // If we just combined with a space that was already filled,
            // we must be in the same space, so we don't need to continue flood fill
            if (this.mergeIntersectingSpace(spaceToSeal, pos, spacesToSeal)) break;

            // If the space has become too large to fill, stop performing flood fill
            if (spaceToSeal.blocksToSeal.size() > spaceToSeal.sealers.size() * MAX_SEALER_VOLUME) {
                withinBudget = false;
                spaceToSeal.leakEnd = pos;
                break;
            }
        }
        spaceToSeal.enclosed = withinBudget;
    }

    private void enqueueUnsealedNeighbors(SpaceToSeal spaceToSeal, BlockPos pos, BlockState blockState, Set<BlockPos> nextObservedBlocks) {
        for (Direction direction : Direction.values()) {
            BlockPos adjacent = pos.relative(direction);
            nextObservedBlocks.add(adjacent);
            BlockState adjacentState = this.loadedBlockState(adjacent);
            if (adjacentState == null) {
                if (!this.isSealedFace(blockState, pos, direction)) spaceToSeal.reachesUnloaded = true;
                continue;
            }
            if (!this.isSealedBetween(pos, blockState, adjacent, adjacentState, direction)) {
                if (!spaceToSeal.routeParents.containsKey(adjacent)) {
                    spaceToSeal.routeParents.put(adjacent, pos);
                    spaceToSeal.floodFillQueue.add(adjacent);
                }
            }
        }
    }

    /** The fill must never load chunks. */
    private @Nullable BlockState loadedBlockState(BlockPos pos) {
        if (this.level.isOutsideBuildHeight(pos)) return Blocks.VOID_AIR.defaultBlockState();
        LevelChunk chunk = this.level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    private boolean mergeIntersectingSpace(SpaceToSeal spaceToSeal, BlockPos pos, Set<SpaceToSeal> spacesToSeal) {
        for (Iterator<SpaceToSeal> iterator = spacesToSeal.iterator(); iterator.hasNext();) {
            SpaceToSeal otherSpace = iterator.next();
            if (spaceToSeal == otherSpace) continue;
            if (!otherSpace.blocksToSeal.contains(pos)) continue;
            // We have encountered a block that another sealer is trying to seal,
            // so both sealers must be within the same space, so we combine them.
            spaceToSeal.sealers.addAll(otherSpace.sealers);
            spaceToSeal.blocksToSeal.addAll(otherSpace.blocksToSeal);
            spaceToSeal.floodFillQueue.addAll(otherSpace.floodFillQueue);
            otherSpace.routeParents.forEach((routePos, parent) -> {
                if (!spaceToSeal.routeParents.containsKey(routePos)) {
                    spaceToSeal.routeParents.put(routePos, parent);
                }
            });
            spaceToSeal.reachesUnloaded |= otherSpace.reachesUnloaded;
            boolean alreadyFollowed = otherSpace.enclosed;
            iterator.remove();
            return alreadyFollowed;
        }
        return false;
    }

    private void updateBreathability(Set<BlockPos> nextSealedBlocks) {
        for (BlockPos pos : this.sealedBlocks) {
            if (!nextSealedBlocks.contains(pos)) this.unseal(pos);
        }
        for (BlockPos pos : nextSealedBlocks) {
            if (!this.sealedBlocks.contains(pos)) this.level.setBreathable(pos, true);
        }
    }

    private void syncLeakTraces(Set<SpaceToSeal> spaces) {
        if (!(this.level instanceof ServerLevel serverLevel)) return;
        List<SpaceToSeal> failedSpaces = spaces.stream().filter(space -> !space.enclosed).toList();
        for (ServerPlayer player : serverLevel.players()) {
            if (!wearsSensorGlasses(player)) continue;
            SpaceToSeal nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (SpaceToSeal space : failedSpaces) {
                for (OxygenSealerBlockEntity sealer : space.sealers) {
                    double distance = player.distanceToSqr(
                            sealer.getBlockPos().getX() + 0.5D,
                            sealer.getBlockPos().getY() + 0.5D,
                            sealer.getBlockPos().getZ() + 0.5D);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = space;
                    }
                }
            }
            List<BlockPos> trace = nearest == null ? List.of() : nearest.leakTrace();
            if (trace.equals(this.sentLeakTraces.get(player))) continue;
            this.sentLeakTraces.put(player, trace);
            NetworkManager.sendToPlayer(player, new SensorGlassesLeakPayload(trace));
        }
    }

    private static boolean wearsSensorGlasses(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(GCItemTags.SENSOR_GLASSES);
    }

    public void onBlockChanged(BlockPos pos, BlockState oldState, BlockState newState) {
        if (this.level.isClientSide || this.level.getDefaultBreathable() || this.sealers.isEmpty()) return;
        if (oldState.equals(newState)) return;
        if (!this.observedBlocks.contains(pos)) return;
        if (this.sealsTheSame(pos, oldState, newState)) return;

        // Keep air until recompute; clearing it early permanently extinguishes torches.
        this.sealUpdateQueued = true;
    }

    /**
     * Checks whether an in-place state change preserves every face read by the seal flood fill.
     * Cosmetic machine changes must not recompute all rooms. Compare only states of the same block:
     * the new state is checked before placement, while the old block entity is still present.
     */
    private boolean sealsTheSame(BlockPos pos, BlockState oldState, BlockState newState) {
        if (oldState.getBlock() != newState.getBlock()) return false;
        for (Direction direction : Direction.values()) {
            if (this.isSealedFace(oldState, pos, direction) != this.isSealedFace(newState, pos, direction)) {
                return false;
            }
        }
        return true;
    }

    /** A bubble writes the same air and only rewrites its own edge, so it would never put this back. */
    private void unseal(BlockPos pos) {
        if (!this.level.galacticraft$getBubbleManager().covers(pos, null)) this.level.setBreathable(pos, false);
    }

    public boolean isSealed(BlockPos pos) {
        return this.sealedBlocks.contains(pos);
    }

    /** Returns whether a room recompute is queued for the next tick. */
    @VisibleForTesting
    public boolean isRecomputeQueued() {
        return this.sealUpdateQueued;
    }

    private boolean isFullySealedBlock(BlockState state, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!this.isSealedFace(state, pos, direction)) {
                return false;
            }
        }
        return true;
    }

    private boolean isSealedBetween(BlockPos pos, BlockState state, BlockPos adjacent, BlockState adjacentState, Direction direction) {
        return this.isSealedFace(state, pos, direction) || this.isSealedFace(adjacentState, adjacent, direction.getOpposite());
    }

    private boolean isSealedFace(BlockState state, BlockPos pos, Direction direction) {
        if (state.is(GCBlockTags.UNSEALABLE)) return false;
        if (state.is(GCBlockTags.SEALABLE)) return true;
        if (direction.getAxis().isHorizontal() && spansItsBlock(state)) return true;
        return state.isFaceSturdy(this.level, pos, direction);
    }

    /** The fill treats a block as one node, so the sides seal whole; top and bottom stay open for a wall in a ceiling hole. */
    private static boolean spansItsBlock(BlockState state) {
        if (!state.is(GCBlockTags.SEALABLE_PARTITIONS)) return false;
        int fullHeightSides = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (reachesFullHeight(state, side)) fullHeightSides++;
        }
        return fullHeightSides >= 2;
    }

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

    public void addSealer(OxygenSealerBlockEntity sealer) {
        BlockPos pos = sealer.getBlockPos();
        Constant.LOGGER.debug("Adding sealer at {} in dimension {}", pos, level.dimension().location());
        this.sealers.put(pos, sealer);
        this.sealerStates.remove(pos);
        this.sealUpdateQueued = true;
    }

    public void removeSealer(OxygenSealerBlockEntity sealer) {
        BlockPos pos = sealer.getBlockPos();
        // A block entity replaced in place is removed after its successor registers.
        if (!this.sealers.remove(pos, sealer)) return;
        this.sealerStates.remove(pos);
        if (!this.level.hasChunkAt(pos)) {
            Constant.LOGGER.debug("Unloading sealer at {} in dimension {}", pos, level.dimension().location());
            return;
        }
        Constant.LOGGER.debug("Removing sealer at {} in dimension {}", pos, level.dimension().location());
        this.heldBySealer.remove(pos);
        this.sealUpdateQueued = true;
    }

    /** Watches one sealer for the moment it starts or stops being able to hold a space. */
    private static final class SealerState {
        private boolean initialized;
        private boolean canSeal;

        private boolean update(OxygenSealerBlockEntity sealer) {
            boolean canSeal = sealer.canSeal();
            boolean changed = !this.initialized || this.canSeal != canSeal;
            this.initialized = true;
            this.canSeal = canSeal;
            return changed;
        }
    }

}

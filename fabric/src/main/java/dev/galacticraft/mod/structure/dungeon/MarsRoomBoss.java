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

package dev.galacticraft.mod.structure.dungeon;

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.boss.AbstractBossEntity;
import dev.galacticraft.mod.structure.GCStructurePieceTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The Mars dungeon boss room. Identical to {@link RoomBoss} except that it
 * spawns the Mars {@link dev.galacticraft.mod.content.entity.boss.CreeperBoss}, and creeper eggs line its floor.
 */
public class MarsRoomBoss extends RoomBoss {
    public MarsRoomBoss(CompoundTag tag) {
        super(GCStructurePieceTypes.MARS_ROOM_BOSS, tag);
    }

    public MarsRoomBoss(DungeonConfiguration configuration, RandomSource rand, int blockPosX, int blockPosZ, Direction entranceDir, int genDepth) {
        super(GCStructurePieceTypes.MARS_ROOM_BOSS, configuration, rand, blockPosX, blockPosZ, entranceDir, genDepth);
    }

    public MarsRoomBoss(DungeonConfiguration configuration, RandomSource rand, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, Direction entranceDir, int genDepth) {
        super(GCStructurePieceTypes.MARS_ROOM_BOSS, configuration, rand, blockPosX, blockPosZ, sizeX, sizeY, sizeZ, entranceDir, genDepth);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        super.postProcess(level, structureManager, generator, random, chunkBox, chunkPos, pivot);
        // Each cell seeds its own roll so the pattern does not depend on which chunk generates it.
        for (int x = 1; x < this.sizeX; x++) {
            for (int z = 1; z < this.sizeZ; z++) {
                if (x > 2 && z > 2 && x < this.sizeX - 2 && z < this.sizeZ - 2) continue;
                BlockPos pos = new BlockPos(this.getWorldX(x, z), this.getWorldY(1), this.getWorldZ(x, z));
                if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()) continue;
                if (RandomSource.create(Mth.getSeed(pos)).nextInt(6) == 0) {
                    level.setBlock(pos, GCBlocks.CREEPER_EGG.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    @Override
    protected EntityType<? extends AbstractBossEntity> getBossType() {
        return GCEntityTypes.CREEPER_BOSS;
    }
}

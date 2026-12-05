/*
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

package dev.galacticraft.mod.world.gen.feature;

import com.mojang.serialization.Codec;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.GCLootTables;
import dev.galacticraft.mod.content.block.entity.DungeonSpawnerBlockEntity;
import dev.galacticraft.mod.world.gen.mercury.MercuryLandforms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Everything stays within one decoration window of the chunk that holds the basin's center. */
public class CalorisVaultFeature extends Feature<NoneFeatureConfiguration> {
    static final int HALF = 11;
    static final int HEIGHT = 11;
    static final int DEPTH = 24;

    public CalorisVaultFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static BlockPos center(MercuryLandforms field, double x, double z) {
        MercuryLandforms.Site basin = field.calorisAt(x, z);
        return BlockPos.containing(basin.cx(), 0, basin.cz());
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockPos center = center(MercuryLandforms.forLevel(level.getLevel()), origin.getX(), origin.getZ());
        if (!new ChunkPos(center).equals(new ChunkPos(origin))) return false;
        int surface = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, center.getX(), center.getZ());
        build(level, center.atY(surface), context.random());
        return true;
    }

    static void build(WorldGenLevel level, BlockPos top, RandomSource random) {
        int cx = top.getX(), cz = top.getZ(), surface = top.getY();
        int floor = surface - DEPTH;
        // The stair goes toward the side of the chunk with more room in the decoration window.
        int dir = Math.floorMod(cz, 16) >= 8 ? -1 : 1;
        BlockState brick = GCBlocks.CALORIS_VAULT_BRICKS.defaultBlockState();
        BlockState chiseled = GCBlocks.CHISELED_CALORIS_VAULT_BRICKS.defaultBlockState();
        BlockState lamp = GCBlocks.CALORIS_VAULT_LAMP.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        Vault v = new Vault(level, cx, cz, surface, floor, dir, brick, chiseled, lamp, air);

        buildHall(v);
        buildSunGlyph(v);
        buildPillars(v);

        placeChestAndSpawner(v, random);

        int shaftZ = cz + dir * (HALF + 8);
        buildCorridor(v);
        buildSpiralStair(v, shaftZ);
        buildLanding(v, shaftZ);

        buildPlaza(v, shaftZ);
        buildObelisks(v, shaftZ);
    }

    private static void buildHall(Vault v) {
        for (int x = -HALF - 1; x <= HALF + 1; x++) {
            for (int z = -HALF - 1; z <= HALF + 1; z++) {
                for (int y = 0; y <= HEIGHT + 1; y++) {
                    set(v.level(), v.cx() + x, v.floor() + y, v.cz() + z, hallState(v, x, y, z));
                }
            }
        }
    }

    private static BlockState hallState(Vault v, int x, int y, int z) {
        boolean shell = Math.abs(x) == HALF + 1 || Math.abs(z) == HALF + 1 || y == 0 || y == HEIGHT + 1;
        if (shell) {
            boolean band = y == 4 && (Math.abs(x) == HALF + 1 || Math.abs(z) == HALF + 1);
            boolean ceilingLamp = y == HEIGHT + 1 && Math.floorMod(x, 6) == 3 && Math.floorMod(z, 6) == 3;
            return ceilingLamp ? v.lamp() : band ? v.chiseled() : v.brick();
        }
        return v.air();
    }

    private static void buildSunGlyph(Vault v) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                double r = Math.sqrt(x * x + z * z);
                if (isSunGlyph(x, z, r)) set(v.level(), v.cx() + x, v.floor(), v.cz() + z, v.chiseled());
            }
        }
        set(v.level(), v.cx(), v.floor(), v.cz(), v.lamp());
    }

    private static boolean isSunGlyph(int x, int z, double r) {
        return r > 4.5 && r < 5.6 || (x == 0 || z == 0) && r >= 5.6 && r < 6.5;
    }

    private static void buildPillars(Vault v) {
        for (int px : new int[]{-7, 6}) {
            for (int pz : new int[]{-7, 6}) {
                buildPillar(v, px, pz);
            }
        }
    }

    private static void buildPillar(Vault v, int px, int pz) {
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                for (int y = 1; y <= HEIGHT; y++) {
                    set(v.level(), v.cx() + px + x, v.floor() + y, v.cz() + pz + z, y == 1 || y == HEIGHT ? v.chiseled() : v.brick());
                }
            }
        }
    }

    private static void placeChestAndSpawner(Vault v, RandomSource random) {
        WorldGenLevel level = v.level();
        int cx = v.cx(), cz = v.cz(), floor = v.floor(), dir = v.dir();
        BlockPos spawnerPos = new BlockPos(cx, floor + 1, cz);
        BlockPos chestPos = new BlockPos(cx, floor + 1, cz - dir * (HALF - 1));
        level.setBlock(chestPos, GCBlocks.TREASURE_CHEST_TIER_3.defaultBlockState().setValue(ChestBlock.FACING, dir > 0 ? Direction.SOUTH : Direction.NORTH), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(GCLootTables.dungeonChest(3), random.nextLong());
        }
        level.setBlock(spawnerPos, GCBlocks.BOSS_SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(spawnerPos) instanceof DungeonSpawnerBlockEntity spawner) {
            spawner.setEntityId(GCEntityTypes.CALORIS_SENTINEL, random);
            spawner.setRoom(new Vec3i(cx - HALF, floor + 1, cz - HALF), new Vec3i(HALF * 2 + 1, HEIGHT, HALF * 2 + 1));
            spawner.setChestPos(chestPos);
        }
    }

    private static void buildCorridor(Vault v) {
        for (int step = HALF + 1; step <= HALF + 6; step++) {
            for (int x = -2; x <= 2; x++) {
                for (int y = 0; y <= 4; y++) {
                    boolean wall = Math.abs(x) == 2 || y == 0 || y == 4;
                    set(v.level(), v.cx() + x, v.floor() + y, v.cz() + v.dir() * step, wall ? v.brick() : v.air());
                }
            }
        }
    }

    private static void buildSpiralStair(Vault v, int shaftZ) {
        int[][] ring = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        for (int y = v.floor(); y <= v.surface() + 4; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    setShaftCell(v, x, y, z, shaftZ);
                }
            }
        }
        int steps = v.surface() - v.floor();
        for (int k = 0; k < steps; k++) {
            int[] cell = ring[k % ring.length];
            set(v.level(), v.cx() + cell[0], v.surface() - k - 1, shaftZ + cell[1], v.brick());
        }
    }

    private static void setShaftCell(Vault v, int x, int y, int z, int shaftZ) {
        boolean outer = Math.abs(x) == 2 || Math.abs(z) == 2;
        if (y > v.surface()) {
            if (!outer) set(v.level(), v.cx() + x, y, shaftZ + z, v.air());
            return;
        }
        set(v.level(), v.cx() + x, y, shaftZ + z, y == v.floor() || outer || x == 0 && z == 0 ? v.brick() : v.air());
    }

    private static void buildLanding(Vault v, int shaftZ) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;
                for (int y = 1; y <= 3; y++) set(v.level(), v.cx() + x, v.floor() + y, shaftZ + z, v.air());
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) set(v.level(), v.cx() + x, v.floor() + y, shaftZ - v.dir() * 2, v.air());
        }
    }

    private static void buildPlaza(Vault v, int shaftZ) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (Math.abs(x) <= 2 && Math.abs(z) <= 2) continue;
                if (x * x + z * z > 30) continue;
                set(v.level(), v.cx() + x, v.surface(), shaftZ + z, (x + z & 1) == 0 ? v.brick() : v.chiseled());
                for (int y = 1; y <= 4; y++) set(v.level(), v.cx() + x, v.surface() + y, shaftZ + z, v.air());
            }
        }
    }

    private static void buildObelisks(Vault v, int shaftZ) {
        for (int[] o : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            for (int y = 1; y <= 3; y++) set(v.level(), v.cx() + o[0], v.surface() + y, shaftZ + o[1], y == 3 ? v.chiseled() : v.brick());
            set(v.level(), v.cx() + o[0], v.surface() + 4, shaftZ + o[1], v.lamp());
        }
    }

    private static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
    }

    private record Vault(WorldGenLevel level, int cx, int cz, int surface, int floor, int dir,
                         BlockState brick, BlockState chiseled, BlockState lamp, BlockState air) {
    }
}

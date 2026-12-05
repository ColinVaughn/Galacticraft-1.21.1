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
import dev.galacticraft.mod.content.GCLootTables;
import dev.galacticraft.mod.world.gen.volcano.LavaTube;
import dev.galacticraft.mod.world.gen.volcano.VolcanoColumn;
import dev.galacticraft.mod.world.gen.volcano.VolcanoField;
import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import dev.galacticraft.mod.world.gen.volcano.VolcanoMath;
import dev.galacticraft.mod.world.gen.volcano.VolcanoSite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.List;

public class VolcanoDetailFeature extends Feature<NoneFeatureConfiguration> {
    public VolcanoDetailFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        VolcanoField field = VolcanoField.forLevel(level.getLevel());
        int minX = context.origin().getX() & ~15;
        int minZ = context.origin().getZ() & ~15;
        List<VolcanoSite> sites = field.sitesTouching(minX, minZ, minX + 15, minZ + 15);
        if (sites.isEmpty()) return false;

        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                paintColumn(level, field, m, x, z);
            }
        }

        RandomSource random = context.random();
        for (VolcanoSite site : sites) {
            if (site.cx >= minX && site.cx < minX + 16 && site.cz >= minZ && site.cz < minZ + 16) {
                buildVent(level, site, m);
            }
            for (LavaTube tube : site.tubes) {
                placeTubeCache(level, field, site, tube, minX, minZ, m, random);
            }
            BlockPos outpost = VolcanoOutpost.origin(site);
            if (outpost != null && outpost.getX() >= minX && outpost.getX() < minX + 16 && outpost.getZ() >= minZ && outpost.getZ() < minZ + 16) {
                VolcanoOutpost.build(level, site, outpost, random);
            }
        }
        scatterFumaroles(level, field, minX, minZ, m);
        return true;
    }

    private static void paintColumn(WorldGenLevel level, VolcanoField field, BlockPos.MutableBlockPos m, int x, int z) {
        VolcanoColumn column = field.column(x, z);
        if (column.hasCavities()) decorateTubeFloor(level, field, column, m, x, z);
        VolcanoSite site = column.site;
        if (site == null || nearOutpost(site, x, z)) return;
        int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        int shaped = (int) Math.floor(column.height);
        // Plain terrain stands above the cone, or a skylight drops through.
        if (ground > shaped + 1 || ground < shaped - 3) return;
        double px = x + 0.5, pz = z + 0.5;
        m.set(x, ground, z);
        if (!level.getBlockState(m).isSolid()) return;

        if (site.kind == VolcanoKind.CINDER) {
            BlockState scoria = GCBlocks.SCORCHED_VENUS_ROCK.defaultBlockState();
            setDown(level, m, ground, 3, site.inCrater(px, pz) ? GCBlocks.VENUS_FLOW_BASALT.defaultBlockState() : scoria);
            return;
        }

        if (site.inCrater(px, pz)) {
            paintCrater(level, site, m, x, z, ground);
            return;
        }

        double gully = site.gullyness(px, pz);
        if (gully > 0.45) {
            paintGully(level, field, site, m, x, z, ground);
            return;
        }

        double t = site.t(px, pz);
        double summit = site.rimR / site.radius + 0.12;
        if (t < summit) {
            double patch = VolcanoMath.valueNoise(field.seed ^ 0x7E9AL, x / 9.0, z / 9.0);
            BlockState tephra = patch > 0.2 ? GCBlocks.SCORCHED_VENUS_ROCK.defaultBlockState() : GCBlocks.FRESH_VOLCANIC_ROCK.defaultBlockState();
            setDown(level, m, ground, 2, tephra);
            return;
        }

        if (site.ridgeness(px, pz) > 0.5 && VolcanoMath.valueNoise(field.seed ^ 0x41D6EL, x / 23.0, z / 23.0) > -0.35) {
            setDown(level, m, ground, 1, GCBlocks.SCORCHED_VENUS_ROCK.defaultBlockState());
        }
    }

    private static void paintCrater(WorldGenLevel level, VolcanoSite site, BlockPos.MutableBlockPos m, int x, int z, int ground) {
        double px = x + 0.5, pz = z + 0.5;
        if (!Double.isNaN(site.lakeY) && ground < site.lakeY) {
            int lake = (int) Math.floor(site.lakeY);
            setDown(level, m, ground, 2, Blocks.MAGMA_BLOCK.defaultBlockState());
            for (int y = ground + 1; y <= lake; y++) {
                m.set(x, y, z);
                level.setBlock(m, Blocks.LAVA.defaultBlockState(), 2);
            }
            return;
        }
        // The vent's spatter cone may straddle a chunk edge; whichever side decorates last must not repaint it.
        if (site.kind == VolcanoKind.SHIELD && Math.hypot(px - site.cx, pz - site.cz) < 6.0) return;
        boolean shore = !Double.isNaN(site.lakeY) && ground <= site.lakeY + 1;
        BlockState wall = shore ? Blocks.MAGMA_BLOCK.defaultBlockState()
                : Math.floorMod(ground / 3, 3) == 0 ? GCBlocks.SCORCHED_VENUS_ROCK.defaultBlockState() : GCBlocks.VENUS_FLOW_BASALT.defaultBlockState();
        setDown(level, m, ground, 2, wall);
    }

    private static void paintGully(WorldGenLevel level, VolcanoField field, VolcanoSite site, BlockPos.MutableBlockPos m, int x, int z, int ground) {
        double px = x + 0.5, pz = z + 0.5;
        if (site.isChannelGully(px, pz)) {
            boolean seam = VolcanoMath.hash01(field.seed ^ 0x5EA4L, x, z) < 0.08;
            setDown(level, m, ground, 2, GCBlocks.FRESH_VOLCANIC_ROCK.defaultBlockState());
            if (seam) {
                m.set(x, ground, z);
                level.setBlock(m, Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
            }
        } else {
            setDown(level, m, ground, 2, GCBlocks.VENUS_FLOW_BASALT.defaultBlockState());
        }
    }

    /** Neighboring chunks may decorate after the outpost is built. */
    private static boolean nearOutpost(VolcanoSite site, int x, int z) {
        BlockPos outpost = VolcanoOutpost.origin(site);
        return outpost != null && Math.abs(outpost.getX() - x) <= 14 && Math.abs(outpost.getZ() - z) <= 14;
    }

    private static void setDown(WorldGenLevel level, BlockPos.MutableBlockPos m, int top, int depth, BlockState state) {
        int x = m.getX(), z = m.getZ();
        for (int y = top; y > top - depth; y--) {
            m.set(x, y, z);
            if (level.getBlockState(m).isSolid()) level.setBlock(m, state, 2);
        }
    }

    private static void buildVent(WorldGenLevel level, VolcanoSite site, BlockPos.MutableBlockPos m) {
        if (site.kind == VolcanoKind.CINDER) {
            int x = (int) Math.floor(site.cx), z = (int) Math.floor(site.cz);
            int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            level.setBlock(new BlockPos(x, y, z), GCBlocks.FUMAROLE.defaultBlockState(), 2);
            return;
        }
        BlockPos vent = site.ventPos();
        if (site.kind == VolcanoKind.SHIELD) buildSpatterCone(level, site, vent, m);
        level.setBlock(vent, GCBlocks.VOLCANO_VENT.defaultBlockState(), 2);
        for (int y = 1; y <= 4; y++) {
            level.setBlock(vent.above(y), Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void buildSpatterCone(WorldGenLevel level, VolcanoSite site, BlockPos vent, BlockPos.MutableBlockPos m) {
        int bottom = (int) Math.floor(site.floorY) - 1;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 5.2) continue;
                int top = vent.getY() - 1 - (int) Math.floor(d * 0.9);
                for (int y = bottom; y <= top; y++) {
                    m.set(vent.getX() + dx, y, vent.getZ() + dz);
                    level.setBlock(m, spatterState(d, dx, dz, y, top), 2);
                }
            }
        }
    }

    private static BlockState spatterState(double d, int dx, int dz, int y, int top) {
        return d < 1.5 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                : (y == top && Math.floorMod(dx + dz, 3) == 0 ? GCBlocks.SCORCHED_VENUS_ROCK.defaultBlockState() : GCBlocks.FRESH_VOLCANIC_ROCK.defaultBlockState());
    }

    private static void scatterFumaroles(WorldGenLevel level, VolcanoField field, int minX, int minZ, BlockPos.MutableBlockPos m) {
        RandomSource random = RandomSource.create(VolcanoMath.hash(field.seed, minX >> 4, minZ >> 4, 0xF0AL));
        if (random.nextInt(3) != 0) return;
        int x = minX + 3 + random.nextInt(10);
        int z = minZ + 3 + random.nextInt(10);
        VolcanoSite site = field.column(x, z).site;
        if (site == null || site.kind == VolcanoKind.CINDER || nearOutpost(site, x, z)) return;
        double px = x + 0.5, pz = z + 0.5;
        double t = site.t(px, pz);
        boolean rim = !site.inCrater(px, pz) && t < site.rimR / site.radius + 0.06;
        boolean upperFlank = t < 0.5 && site.gullyness(px, pz) < 0.2;
        if (!rim && !upperFlank) return;
        int count = 1 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            int fx = x + random.nextInt(5) - 2;
            int fz = z + random.nextInt(5) - 2;
            int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, fx, fz) - 1;
            m.set(fx, ground, fz);
            if (!level.getBlockState(m).isSolid() || !level.getBlockState(m.above()).isAir()) continue;
            level.setBlock(m, GCBlocks.FUMAROLE.defaultBlockState(), 2);
        }
    }

    private static void decorateTubeFloor(WorldGenLevel level, VolcanoField field, VolcanoColumn column, BlockPos.MutableBlockPos m, int x, int z) {
        double floor = column.tubeFloor();
        if (Double.isNaN(floor)) return;
        int y = (int) Math.floor(floor);
        m.set(x, y, z);
        if (!level.getBlockState(m).isSolid() || !level.getBlockState(m.above()).isAir()) return;
        double roll = VolcanoMath.hash01(field.seed ^ 0x70BEL, x, z);
        BlockState floorState;
        if (roll < 0.04) {
            floorState = GCBlocks.VOLCANIC_GLASS.defaultBlockState();
        } else if (roll < 0.07) {
            floorState = GCBlocks.GALENA_ORE.defaultBlockState();
        } else {
            floorState = GCBlocks.VENUS_FLOW_BASALT.defaultBlockState();
        }
        level.setBlock(m, floorState, 2);
    }

    private static void placeTubeCache(WorldGenLevel level, VolcanoField field, VolcanoSite site, LavaTube tube,
                                       int minX, int minZ, BlockPos.MutableBlockPos m, RandomSource random) {
        double r = (tube.rStart() + tube.rEnd()) * 0.5;
        double theta = tube.thetaAt(r);
        int x = (int) Math.floor(site.cx + Math.cos(theta) * r);
        int z = (int) Math.floor(site.cz + Math.sin(theta) * r);
        if (x < minX || x >= minX + 16 || z < minZ || z >= minZ + 16) return;
        double floor = field.column(x, z).tubeFloor();
        if (Double.isNaN(floor)) return;
        m.set(x, (int) Math.floor(floor) + 1, z);
        if (!level.getBlockState(m).isAir() || !level.getBlockState(m.below()).isSolid()) return;
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        level.setBlock(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, m.immutable(), GCLootTables.VENUS_LAVA_TUBE);
    }
}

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

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCLootTables;
import dev.galacticraft.mod.world.gen.volcano.VolcanoSite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

/** Everything stays within 12 blocks of the origin so one decoration pass can build it. */
public final class VolcanoOutpost {
    private VolcanoOutpost() {
    }

    @Nullable
    public static BlockPos origin(VolcanoSite site) {
        if (Double.isNaN(site.outpostX)) return null;
        return BlockPos.containing(site.outpostX, 0, site.outpostZ);
    }

    public static void build(WorldGenLevel level, VolcanoSite site, BlockPos column, RandomSource random) {
        // The terrain already levels a shelf here (VolcanoSite), so the deck sits flush on it.
        int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ());
        BlockPos origin = new BlockPos(column.getX(), ground, column.getZ());
        double dx = site.cx - origin.getX(), dz = site.cz - origin.getZ();
        Direction toCrater = facing(dx, dz);
        var f = new JupiterWreckFeature.Frame(level, origin, toCrater);

        BlockState deck = GCBlocks.STEEL_DECORATION.block().defaultBlockState();
        BlockState plinth = GCBlocks.DARK_DECORATION.block().defaultBlockState();
        BlockState wall = GCBlocks.TIN_DECORATION.block().defaultBlockState();
        BlockState trim = GCBlocks.DARK_DECORATION.detailedBlock().defaultBlockState();
        BlockState glass = GCBlocks.VACUUM_GLASS.defaultBlockState();
        BlockState roof = GCBlocks.STEEL_DECORATION.slab().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState air = Blocks.AIR.defaultBlockState();

        buildDeck(level, f, deck, plinth, air);

        buildHabitat(f, wall, trim, glass, roof, air, random);

        f.set(4, 0, -2, GCBlocks.FUMAROLE.defaultBlockState());
        f.set(4, 1, -2, GCBlocks.GEOTHERMAL_GENERATOR.defaultBlockState());

        buildMast(f);

        buildBombCrater(f, air);

        buildLavaTongue(f, air);
    }

    private static Direction facing(double dx, double dz) {
        return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
    }

    private static void buildDeck(WorldGenLevel level, JupiterWreckFeature.Frame f, BlockState deck, BlockState plinth, BlockState air) {
        for (int u = -9; u <= 9; u++) {
            for (int v = -7; v <= 7; v++) {
                for (int y = 1; y <= 7; y++) f.set(u, y, v, air);
                f.set(u, 0, v, deckBlock(u, v, deck));
                fillPlinth(level, f.at(u, -1, v).mutable(), plinth);
            }
        }
    }

    private static BlockState deckBlock(int u, int v, BlockState deck) {
        return (u + v) % 4 == 0 && (Math.abs(u) == 9 || Math.abs(v) == 7) ? Blocks.YELLOW_CONCRETE.defaultBlockState() : deck;
    }

    private static void fillPlinth(WorldGenLevel level, BlockPos.MutableBlockPos below, BlockState plinth) {
        for (int i = 0; i < 24 && !level.getBlockState(below).isSolid(); i++) {
            level.setBlock(below, plinth, 2);
            below.move(0, -1, 0);
        }
    }

    private static void buildHabitat(JupiterWreckFeature.Frame f, BlockState wall, BlockState trim, BlockState glass, BlockState roof, BlockState air, RandomSource random) {
        for (int u = -7; u <= 1; u++) {
            for (int v = -4; v <= 4; v++) {
                buildHabitatColumn(f, u, v, wall, trim, glass, roof);
            }
        }
        f.set(1, 1, 0, air);
        f.set(1, 2, 0, air);
        f.set(-3, 4, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        f.chest(-6, 1, -3, Direction.EAST, GCLootTables.VENUS_VOLCANO_OUTPOST, random);
        f.chest(-6, 1, 3, Direction.EAST, GCLootTables.VENUS_VOLCANO_OUTPOST, random);
        f.set(-6, 1, 0, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        f.set(-2, 1, -3, Blocks.BARREL.defaultBlockState());
    }

    private static void buildHabitatColumn(JupiterWreckFeature.Frame f, int u, int v, BlockState wall, BlockState trim, BlockState glass, BlockState roof) {
        boolean edgeU = u == -7 || u == 1, edgeV = Math.abs(v) == 4;
        for (int y = 1; y <= 4; y++) {
            if (!edgeU && !edgeV) continue;
            f.set(u, y, v, habitatWallBlock(u, v, y, edgeU, edgeV, wall, trim, glass));
        }
        f.set(u, 5, v, edgeU || edgeV ? trim : roof);
    }

    private static BlockState habitatWallBlock(int u, int v, int y, boolean edgeU, boolean edgeV, BlockState wall, BlockState trim, BlockState glass) {
        boolean corner = edgeU && edgeV;
        boolean window = isWindow(u, v, y, corner, edgeV);
        return corner || y == 4 ? trim : window ? glass : wall;
    }

    private static boolean isWindow(int u, int v, int y, boolean corner, boolean edgeV) {
        return !corner && (y == 2 || y == 3) && (edgeV ? Math.floorMod(u, 2) == 1 : Math.abs(v) == 2);
    }

    private static void buildMast(JupiterWreckFeature.Frame f) {
        BlockState mast = GCBlocks.STEEL_DECORATION.wall().defaultBlockState();
        for (int y = 1; y <= 4; y++) f.set(6, y, 5, mast);
        f.set(6, 5, 5, Blocks.LIGHTNING_ROD.defaultBlockState());
        for (int u = 7; u <= 9; u++) f.set(u, 1, 3, mast);
    }

    private static void buildBombCrater(JupiterWreckFeature.Frame f, BlockState air) {
        for (int u = 3; u <= 7; u++) {
            for (int v = 1; v <= 5; v++) {
                for (int y = -2; y <= 1; y++) {
                    if (inBombCrater(u, v, y)) f.set(u, y, v, air);
                }
            }
        }
        f.set(5, -2, 3, GCBlocks.LAVA_BOMB_CORE.defaultBlockState());
    }

    private static boolean inBombCrater(int u, int v, int y) {
        double d = Math.sqrt((u - 5) * (u - 5) + (v - 3) * (v - 3) + (y + 0.5) * (y + 0.5) * 1.6);
        return d < 2.4 && !(u == 6 && v == 5);
    }

    private static void buildLavaTongue(JupiterWreckFeature.Frame f, BlockState air) {
        BlockState fresh = GCBlocks.FRESH_VOLCANIC_ROCK.defaultBlockState();
        for (int u = -11; u <= -4; u++) {
            int half = u < -7 ? 2 : 1;
            for (int v = -3 - half; v <= -3 + half; v++) {
                int height = (u < -7 ? 2 : 1) + (v == -3 ? 1 : 0);
                for (int y = 1; y <= height; y++) f.set(u, y, v, fresh);
            }
        }
        f.set(-9, 2, -3, Blocks.MAGMA_BLOCK.defaultBlockState());
        f.set(-7, 5, -3, air);
        f.set(-6, 5, -3, air);
    }
}

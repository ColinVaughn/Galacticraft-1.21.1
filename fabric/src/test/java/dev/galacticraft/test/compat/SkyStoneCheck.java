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

package dev.galacticraft.test.compat;

import dev.galacticraft.mod.compat.CompatBlocks;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.meteor.MeteoroidClass;
import dev.galacticraft.mod.world.dimension.meteor.MeteoroidPalette;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** Uses vanilla classes only. */
public final class SkyStoneCheck {
    private static final int CHUNKS = 12;

    private SkyStoneCheck() {}

    public static void check(MinecraftServer server) {
        Block skyStone = CompatBlocks.skyStone();
        require(skyStone != null, "ae2:sky_stone_block is not registered");
        if (skyStone == null) return;

        RandomSource random = RandomSource.create(1);
        int deposits = 0;
        for (int i = 0; i < 2000; i++) if (MeteoroidPalette.depositState(MeteoroidClass.STONY, random).is(skyStone)) deposits++;
        LOGGER.info("AE2: {} of 2000 stony crater deposits were sky stone", deposits);
        require(deposits > 0, "Stony craters never leave sky stone");

        ServerLevel asteroids = server.getLevel(GCDimensions.ASTEROID);
        require(asteroids != null, "The asteroid belt is not loaded");
        if (asteroids == null) return;
        int sky = 0, rock = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int cx = 0; cx < CHUNKS; cx++) for (int cz = 0; cz < CHUNKS; cz++) {
            LevelChunk chunk = asteroids.getChunk(cx + 40, cz + 40);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = asteroids.getMinBuildHeight(); y < asteroids.getMaxBuildHeight(); y++) {
                var state = chunk.getBlockState(pos.set(x, y, z));
                if (state.is(skyStone)) sky++;
                else if (state.is(GCBlocks.ASTEROID_ROCK) || state.is(GCBlocks.ASTEROID_ROCK_1) || state.is(GCBlocks.ASTEROID_ROCK_2)) rock++;
            }
        }
        LOGGER.info("AE2: {} chunks of asteroid belt hold {} sky stone among {} asteroid rock", CHUNKS * CHUNKS, sky, rock);
        require(rock > 0, "No asteroids generated in the sample (control)");
        require(sky > 0, "Asteroids carry no sky stone");
    }
}

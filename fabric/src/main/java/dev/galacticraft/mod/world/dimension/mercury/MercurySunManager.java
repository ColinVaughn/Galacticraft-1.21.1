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

package dev.galacticraft.mod.world.dimension.mercury;

import dev.galacticraft.mod.content.GCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class MercurySunManager {
    static final int RANGE = 40;
    static final int SAMPLES_PER_PLAYER = 3;
    static final int BOILING_CELSIUS = 100;

    private MercurySunManager() {
    }

    public static void tick(ServerLevel level) {
        if (!MercurySun.isMercury(level)) return;
        double sun = MercurySun.sunHeight(level);
        if (sun <= 0.0) return;
        int sunlit = MercurySun.sunlitCelsius(sun);
        RandomSource random = level.random;
        for (ServerPlayer player : level.players()) {
            for (int i = 0; i < SAMPLES_PER_PLAYER; i++) {
                int x = player.getBlockX() + random.nextInt(RANGE * 2 + 1) - RANGE;
                int z = player.getBlockZ() + random.nextInt(RANGE * 2 + 1) - RANGE;
                BlockPos column = new BlockPos(x, 0, z);
                if (!level.isLoaded(column)) continue;
                BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
                expose(level, top, sunlit, random);
            }
        }
    }

    static void expose(ServerLevel level, BlockPos top, int sunlit, RandomSource random) {
        BlockState state = level.getBlockState(top);
        if (level.getBiome(top).is(dev.galacticraft.mod.world.biome.GCBiomes.Mercury.MERCURY_COLD_TRAP)) return;
        if (level.isBreathable(top.above())) return;

        if (state.getFluidState().is(FluidTags.WATER) && sunlit >= BOILING_CELSIUS) {
            level.setBlockAndUpdate(top, Blocks.AIR.defaultBlockState());
            level.sendParticles(ParticleTypes.CLOUD, top.getX() + 0.5, top.getY() + 0.8, top.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.03);
            level.playSound(null, top, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.4F);
            return;
        }
        if ((state.is(BlockTags.ICE) || state.is(BlockTags.SNOW) || state.is(GCBlocks.POLAR_ICE)) && sunlit > 0) {
            if (random.nextInt(4) != 0) return;
            level.setBlockAndUpdate(top, Blocks.AIR.defaultBlockState());
            level.sendParticles(ParticleTypes.CLOUD, top.getX() + 0.5, top.getY() + 0.8, top.getZ() + 0.5, 4, 0.3, 0.1, 0.3, 0.02);
            return;
        }
        if (sunlit >= MercurySun.SEARING_CELSIUS && state.ignitedByLava()) {
            BlockPos above = top.above();
            if (level.getBlockState(above).isAir() && random.nextInt(6) == 0) {
                level.setBlockAndUpdate(above, BaseFireBlock.getState(level, above));
            } else {
                level.sendParticles(ParticleTypes.SMOKE, top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5, 3, 0.3, 0.05, 0.3, 0.01);
            }
        }
    }
}

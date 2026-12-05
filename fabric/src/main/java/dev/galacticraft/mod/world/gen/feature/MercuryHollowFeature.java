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
import dev.galacticraft.mod.world.gen.volcano.VolcanoMath;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MercuryHollowFeature extends Feature<NoneFeatureConfiguration> {
    public MercuryHollowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        double radius = 3.0 + random.nextDouble() * 3.5;
        double stretch = 0.7 + random.nextDouble() * 0.6;
        long seed = random.nextLong();
        BlockState deposit = GCBlocks.HOLLOW_DEPOSIT.defaultBlockState();
        int reach = (int) Math.ceil(radius * 1.4) + 1;
        int level0 = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ()) - 1;
        boolean placed = false;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double angle = Math.atan2(dz, dx);
                double edge = radius * (1.0 + 0.25 * VolcanoMath.valueNoise(seed, Math.cos(angle) * 1.8 + 4.0, Math.sin(angle) * 1.8 + 4.0));
                double d = Math.hypot(dx, dz * stretch) / edge;
                int x = origin.getX() + dx, z = origin.getZ() + dz;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                BlockPos ground = new BlockPos(x, top, z);
                if (!level.getBlockState(ground).isSolid() || Math.abs(top - level0) > 2) continue;
                if (d < 1.0) {
                    int depth = d < 0.6 ? 2 : 1;
                    for (int i = 0; i < depth; i++) level.setBlock(ground.below(i), Blocks.AIR.defaultBlockState(), 2);
                    level.setBlock(ground.below(depth), deposit, 2);
                    placed = true;
                } else if (d < 1.35 && random.nextFloat() < 0.3F) {
                    level.setBlock(ground, deposit, 2);
                }
            }
        }
        return placed;
    }
}

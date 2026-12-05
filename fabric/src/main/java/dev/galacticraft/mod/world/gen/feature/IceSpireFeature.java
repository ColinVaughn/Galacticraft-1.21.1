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

package dev.galacticraft.mod.world.gen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class IceSpireFeature extends Feature<BlockStateConfiguration> {
    private final TagKey<Block> ground;

    public IceSpireFeature(TagKey<Block> ground) {
        super(BlockStateConfiguration.CODEC);
        this.ground = ground;
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        WorldGenLevel level = context.level();
        var random = context.random();
        BlockPos pos = context.origin();
        while (level.isEmptyBlock(pos) && pos.getY() > level.getMinBuildHeight() + 2) pos = pos.below();
        BlockState below = level.getBlockState(pos);
        if (!below.is(this.ground) && !below.is(BlockTags.ICE)) return false;

        int height = 5 + random.nextInt(6);
        if (random.nextInt(10) == 0) height += 8 + random.nextInt(9);
        float base = Math.min(3.2F, height / 4.0F + random.nextFloat() * 0.6F);
        float leanX = (random.nextFloat() - 0.5F) * 0.3F, leanZ = (random.nextFloat() - 0.5F) * 0.3F;
        BlockState ice = context.config().state;
        int reach = Mth.ceil(base) + 1;

        for (int y = -2; y <= height; y++) {
            float t = Math.max(0, y) / (float) height;
            float radius = base * (float) Math.pow(1 - t, 0.85) + 0.4F;
            float cx = leanX * Math.max(0, y), cz = leanZ * Math.max(0, y);
            placeLayer(level, random, pos, ice, y, radius, cx, cz, reach);
        }
        return true;
    }

    private void placeLayer(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState ice, int y, float radius, float cx, float cz, int reach) {
        for (int dx = -reach - 2; dx <= reach + 2; dx++) {
            for (int dz = -reach - 2; dz <= reach + 2; dz++) {
                float distance = Mth.sqrt((dx - cx) * (dx - cx) + (dz - cz) * (dz - cz));
                if (distance > radius) continue;
                if (distance > radius - 0.7F && y > 0 && random.nextInt(3) == 0) continue;
                BlockPos at = pos.offset(dx, y + 1, dz);
                BlockState existing = level.getBlockState(at);
                if (canReplace(existing, y)) {
                    this.setBlock(level, at, ice);
                }
            }
        }
    }

    private boolean canReplace(BlockState existing, int y) {
        return y < 0 ? existing.is(this.ground) || existing.is(BlockTags.ICE) : existing.isAir();
    }
}

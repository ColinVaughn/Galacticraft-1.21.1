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

package dev.galacticraft.mod.gametest;

import dev.galacticraft.mod.world.dimension.ZeroGravity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class ZeroGravityTestSuite implements GalacticraftGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void onlyVacuumCountsAsOpenSpace(GameTestHelper context) {
        var level = context.getLevel();
        BlockPos middle = context.absolutePos(new BlockPos(1, 2, 1));
        AABB box = new AABB(middle).deflate(0.2);
        context.assertTrue(ZeroGravity.hasHandhold(level, box), "breathable air counts as open space");
        level.setBreathable(middle, false);
        try {
            context.assertFalse(ZeroGravity.hasHandhold(level, box), "vacuum gives something to hold");
            level.setBlockAndUpdate(middle, Blocks.GLASS_PANE.defaultBlockState());
            context.assertTrue(ZeroGravity.hasHandhold(level, box), "a block within reach gives nothing to hold");
        } finally {
            level.removeBlock(middle, false);
            level.setBreathable(middle, true);
        }
        context.succeed();
    }
}

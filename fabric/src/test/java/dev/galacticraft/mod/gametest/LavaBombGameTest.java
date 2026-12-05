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

package dev.galacticraft.mod.gametest;

import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.venus.LavaBombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class LavaBombGameTest implements GalacticraftGameTest {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    public void bombsBreakWeakBlocksButNotStone(GameTestHelper context) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 4; z++) {
                context.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        BlockPos glass = new BlockPos(2, 2, 2);
        context.setBlock(glass, Blocks.GLASS);
        LavaBombEntity bomb = context.spawn(GCEntityTypes.LAVA_BOMB, new Vec3(2.5, 9.0, 2.5));
        bomb.setDeltaMovement(0.0, -0.4, 0.0);
        context.succeedWhen(() -> {
            context.assertTrue(bomb.isRemoved(), "bomb has not landed yet");
            context.assertTrue(!context.getBlockState(glass).is(Blocks.GLASS), "the blast broke the glass it hit");
            for (int x = 0; x <= 4; x++) {
                for (int z = 0; z <= 4; z++) {
                    context.assertBlockPresent(Blocks.STONE, new BlockPos(x, 1, z));
                }
            }
        });
    }
}

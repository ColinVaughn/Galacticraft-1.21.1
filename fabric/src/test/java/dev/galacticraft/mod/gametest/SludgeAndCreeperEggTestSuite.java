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

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.block.environment.BacterialSludgeBlock;
import dev.galacticraft.mod.content.entity.EvolvedCreeperEntity;
import dev.galacticraft.mod.content.entity.mars.SludgelingEntity;
import dev.galacticraft.mod.content.item.GCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class SludgeAndCreeperEggTestSuite implements GalacticraftGameTest {
    private static final BlockPos POOL = new BlockPos(3, 2, 3);
    private static final BlockPos EGG = new BlockPos(3, 2, 3);

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 80)
    public void wadingStirsUpAtMostThreeSludgelings(GameTestHelper context) {
        floor(context);
        context.setBlock(POOL, GCBlocks.BACTERIAL_SLUDGE);
        context.spawn(EntityType.PIG, POOL);

        runAt(context, 40, () -> {
            int count = sludgelings(context).size();
            if (count != BacterialSludgeBlock.MAX_NEARBY) {
                context.fail("A pig wading in sludge for two seconds should stir up exactly "
                        + BacterialSludgeBlock.MAX_NEARBY + " Sludgelings, found " + count);
            } else {
                context.succeed();
            }
        });
    }

    // Mock players never tick, so this drives the contact directly.
    @GameTest(template = EMPTY_STRUCTURE)
    public void sludgelingsAndFlyersStirNothing(GameTestHelper context) {
        floor(context);
        context.setBlock(POOL, GCBlocks.BACTERIAL_SLUDGE);
        BlockPos pos = context.absolutePos(POOL);
        SludgelingEntity resident = context.spawn(GCEntityTypes.SLUDGELING, POOL);
        resident.setNoAi(true);
        ServerPlayer player = makeSurvivalServerPlayer(context);
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;

        context.getBlockState(POOL).entityInside(context.getLevel(), pos, resident);
        context.getBlockState(POOL).entityInside(context.getLevel(), pos, player);
        if (sludgelings(context).size() != 1) {
            context.fail("A Sludgeling or a flying player stirred up more Sludgelings");
            return;
        }
        player.getAbilities().flying = false;
        context.getBlockState(POOL).entityInside(context.getLevel(), pos, player);
        if (sludgelings(context).size() != 2) {
            context.fail("A player walking in sludge stirred up nothing (control)");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void onlyTheStickyPickaxeMinesACreeperEgg(GameTestHelper context) {
        context.setBlock(EGG, GCBlocks.CREEPER_EGG);
        ServerPlayer player = makeSurvivalServerPlayer(context);
        BlockPos pos = context.absolutePos(EGG);

        for (ItemStack tool : new ItemStack[]{ItemStack.EMPTY, new ItemStack(GCItems.DESH_PICKAXE)}) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tool);
            if (context.getBlockState(EGG).getDestroyProgress(player, context.getLevel(), pos) > 0.0F) {
                context.fail("A creeper egg can be mined with " + (tool.isEmpty() ? "bare hands" : tool));
                return;
            }
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(GCItems.STICKY_DESH_PICKAXE));
        if (context.getBlockState(EGG).getDestroyProgress(player, context.getLevel(), pos) <= 0.0F) {
            context.fail("The Sticky Desh Pickaxe cannot mine a creeper egg");
            return;
        }
        player.gameMode.destroyBlock(pos);
        List<ItemEntity> drops = context.getLevel().getEntitiesOfClass(ItemEntity.class, bounds(context),
                e -> e.getItem().is(GCBlocks.CREEPER_EGG.asItem()));
        if (drops.isEmpty()) {
            context.fail("Mining a creeper egg with the Sticky Desh Pickaxe dropped nothing");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 60)
    public void explodedEggHatchesABabyCreeperAndDropsNothing(GameTestHelper context) {
        floor(context);
        context.setBlock(EGG, GCBlocks.CREEPER_EGG);
        BlockPos pos = context.absolutePos(EGG);
        context.getLevel().explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4.0F, Level.ExplosionInteraction.TNT);

        runAt(context, 2, () -> {
            if (!context.getBlockState(EGG).isAir()) {
                context.fail("A TNT-sized blast left the creeper egg standing");
                return;
            }
            List<EvolvedCreeperEntity> creepers = context.getLevel().getEntitiesOfClass(EvolvedCreeperEntity.class, bounds(context));
            boolean dropped = !context.getLevel().getEntitiesOfClass(ItemEntity.class, bounds(context),
                    e -> e.getItem().is(GCBlocks.CREEPER_EGG.asItem())).isEmpty();
            if (creepers.size() != 1 || !creepers.getFirst().isBaby()) {
                context.fail("An exploded creeper egg should hatch one baby Evolved Creeper, found " + creepers.size());
            } else if (dropped) {
                context.fail("An exploded creeper egg dropped itself");
            } else {
                context.succeed();
            }
        });
    }

    private static void floor(GameTestHelper context) {
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) context.setBlock(x, 1, z, Blocks.STONE);
    }

    private static List<SludgelingEntity> sludgelings(GameTestHelper context) {
        return context.getLevel().getEntitiesOfClass(SludgelingEntity.class, bounds(context));
    }

    private static AABB bounds(GameTestHelper context) {
        return new AABB(context.absolutePos(BlockPos.ZERO)).expandTowards(8, 12, 8).inflate(4);
    }
}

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
import dev.galacticraft.mod.content.block.entity.TreasureChestBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

/** Each test also unlocks the chest as a control, proving the setup could have reached the loot. */
public final class TreasureChestLockTestSuite implements GalacticraftGameTest {
    private static final BlockPos CHEST = new BlockPos(1, 2, 1);
    private static final BlockPos HOPPER = new BlockPos(1, 1, 1);

    @GameTest(template = EMPTY_STRUCTURE)
    public void lockedChestOffersNoContainer(GameTestHelper context) {
        TreasureChestBlockEntity chest = placeChest(context);
        BlockPos pos = context.absolutePos(CHEST);

        if (HopperBlockEntity.getContainerAt(context.getLevel(), pos) != null) {
            context.fail("A hopper can see into a locked treasure chest");
            return;
        }
        if (holdsDiamond(ItemStorage.SIDED.find(context.getLevel(), pos, Direction.DOWN))) {
            context.fail("Fabric's item API exposes a locked treasure chest's loot");
            return;
        }

        chest.unlock();
        if (HopperBlockEntity.getContainerAt(context.getLevel(), pos) == null) {
            context.fail("An unlocked treasure chest offers no container (control)");
        } else if (!holdsDiamond(ItemStorage.SIDED.find(context.getLevel(), pos, Direction.DOWN))) {
            context.fail("Fabric's item API cannot see an unlocked treasure chest's loot (control)");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120)
    public void hopperCannotDrainLockedChest(GameTestHelper context) {
        context.setBlock(HOPPER, Blocks.HOPPER);
        TreasureChestBlockEntity chest = placeChest(context);

        runAt(context, 40, () -> {
            if (!(context.getBlockEntity(HOPPER) instanceof HopperBlockEntity hopper) || !hopper.isEmpty()) {
                context.fail("A hopper pulled loot out of a locked treasure chest");
                return;
            }
            chest.unlock();
            runAt(context, 40, () -> {
                if (context.getBlockEntity(HOPPER) instanceof HopperBlockEntity hopper2 && hopper2.countItem(Items.DIAMOND) > 0) {
                    context.succeed();
                } else {
                    context.fail("A hopper never pulled from the unlocked treasure chest (control)");
                }
            });
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void survivalBreakIsRefusedWhileLocked(GameTestHelper context) {
        TreasureChestBlockEntity chest = placeChest(context);
        ServerPlayer player = makeSurvivalServerPlayer(context);
        BlockPos pos = context.absolutePos(CHEST);

        if (player.gameMode.destroyBlock(pos) || !context.getBlockState(CHEST).is(GCBlocks.TREASURE_CHEST_TIER_1)) {
            context.fail("A survival player (or a block breaker's fake player) broke a locked treasure chest");
            return;
        }
        chest.unlock();
        if (!player.gameMode.destroyBlock(pos) || context.getBlockState(CHEST).is(GCBlocks.TREASURE_CHEST_TIER_1)) {
            context.fail("An unlocked treasure chest could not be broken (control)");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void positionBoundBlocksRefuseRelocation(GameTestHelper context) {
        TagKey<Block> relocation = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "relocation_not_supported"));
        TagKey<Block> annihilation = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("ae2", "blacklisted/annihilation_plane"));
        for (Block block : new Block[]{GCBlocks.TREASURE_CHEST_TIER_1, GCBlocks.BOSS_SPAWNER, GCBlocks.SOLAR_PANEL_PART,
                GCBlocks.CRYOGENIC_CHAMBER_PART, GCBlocks.ASTRO_MINER_BASE}) {
            if (!block.defaultBlockState().is(relocation)) {
                context.fail(block + " is missing from c:relocation_not_supported");
                return;
            }
        }
        if (!GCBlocks.TREASURE_CHEST_TIER_3.defaultBlockState().is(annihilation)) {
            context.fail("Treasure chests are missing from AE2's annihilation plane blacklist");
        } else if (GCBlocks.MOON_ROCK.defaultBlockState().is(relocation)) {
            context.fail("Ordinary blocks are tagged as unmovable (control)");
        } else {
            context.succeed();
        }
    }

    private static TreasureChestBlockEntity placeChest(GameTestHelper context) {
        context.setBlock(CHEST, GCBlocks.TREASURE_CHEST_TIER_1);
        TreasureChestBlockEntity chest = (TreasureChestBlockEntity) context.getBlockEntity(CHEST);
        chest.setItem(0, new ItemStack(Items.DIAMOND, 3));
        return chest;
    }

    private static boolean holdsDiamond(Storage<ItemVariant> storage) {
        if (storage == null) return false;
        for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
            if (view.getResource().isOf(Items.DIAMOND)) return true;
        }
        return false;
    }
}

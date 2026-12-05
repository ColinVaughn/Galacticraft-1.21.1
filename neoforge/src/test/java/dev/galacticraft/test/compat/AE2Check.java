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

package dev.galacticraft.test.compat;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.util.AEColor;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;
import com.mojang.datafixers.util.Pair;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.block.entity.ParachestBlockEntity;
import dev.galacticraft.mod.content.block.entity.TreasureChestBlockEntity;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** Venus (no meteorites) and moon rock (mined by the planes) are the controls. */
public final class AE2Check {
    private static final BlockPos CELL = new BlockPos(4000, 200, 4000);
    private static final BlockPos BUS = CELL.east();
    private static final BlockPos PARACHEST = BUS.east();
    private static final BlockPos ROCK = BUS.above();
    private static final BlockPos LOCKED_BELOW = BUS.below();
    private static final BlockPos LOCKED_NORTH = BUS.north();
    private static final ResourceKey<Structure> METEORITE = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("ae2", "meteorite"));

    private AE2Check() {}

    public static void check(MinecraftServer server) {
        SkyStoneCheck.check(server);
        meteorites(server);
        buildNetwork(server);
        // A plane sleeps until its neighbor changes, so feed it the blocks once the grid is up.
        Checks.later(server, 40, s -> {
            ServerLevel level = s.overworld();
            level.setBlockAndUpdate(ROCK, GCBlocks.MOON_ROCK.defaultBlockState());
            placeLockedChest(level, LOCKED_BELOW);
        });
        Checks.later(server, 140, AE2Check::inspect);
    }

    private static void meteorites(MinecraftServer server) {
        Holder<Structure> meteorite = server.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(METEORITE);
        ServerLevel venus = server.getLevel(GCDimensions.VENUS);
        if (venus != null) {
            require(venus.getChunkSource().getGeneratorState().getPlacementsForStructure(meteorite).isEmpty(),
                    "AE2 meteorites are placed on Venus, which is not tagged for them (control)");
        }
        for (ResourceKey<net.minecraft.world.level.Level> key : java.util.List.of(GCDimensions.MOON, GCDimensions.MARS, GCDimensions.MERCURY)) {
            ServerLevel level = server.getLevel(key);
            require(level != null, key.location() + " is not loaded");
            if (level == null) continue;
            require(!level.getChunkSource().getGeneratorState().getPlacementsForStructure(meteorite).isEmpty(),
                    "AE2 meteorites are never placed in " + key.location());
        }

        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        if (moon == null) return;
        Pair<BlockPos, Holder<Structure>> found = moon.getChunkSource().getGenerator()
                .findNearestMapStructure(moon, HolderSet.direct(meteorite), BlockPos.ZERO, 24, false);
        require(found != null, "No AE2 meteorite within 24 regions of the Moon's origin");
        if (found == null) return;
        ChunkPos center = new ChunkPos(found.getFirst());
        StructureStart start = moon.structureManager().getStartForStructure(
                net.minecraft.core.SectionPos.bottomOf(moon.getChunk(center.x, center.z)), meteorite.value(), moon.getChunk(center.x, center.z));
        require(start != null && start.isValid(), "The located Moon meteorite has no structure start");

        Block skyStone = AEBlocks.SKY_STONE_BLOCK.block();
        int sky = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) {
            LevelChunk chunk = moon.getChunk(center.x + cx, center.z + cz);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = moon.getMinBuildHeight(); y < moon.getMaxBuildHeight(); y++) {
                if (chunk.getBlockState(pos.set(x, y, z)).is(skyStone)) sky++;
            }
        }
        LOGGER.info("AE2: Moon meteorite at {} carries {} sky stone", found.getFirst(), sky);
        require(sky > 20, "The Moon meteorite generated without its sky stone body");
    }

    private static void buildNetwork(MinecraftServer server) {
        ServerLevel level = server.overworld();
        level.setChunkForced(CELL.getX() >> 4, CELL.getZ() >> 4, true);

        level.setBlockAndUpdate(PARACHEST, GCBlocks.PARACHEST.defaultBlockState());
        ParachestBlockEntity parachest = (ParachestBlockEntity) level.getBlockEntity(PARACHEST);
        NonNullList<ItemStack> cargo = NonNullList.withSize(12, ItemStack.EMPTY);
        cargo.set(0, new ItemStack(Items.DIAMOND, 3));
        parachest.setItems(cargo);
        parachest.setFuel(81000);
        parachest.setChanged();

        level.setBlockAndUpdate(ROCK, GCBlocks.MOON_ROCK.defaultBlockState());
        placeLockedChest(level, LOCKED_BELOW);
        placeLockedChest(level, LOCKED_NORTH);

        level.setBlockAndUpdate(CELL, AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        PartHelper.setPart(level, BUS, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        PartHelper.setPart(level, BUS, Direction.EAST, null, AEParts.STORAGE_BUS.asItem());
        PartHelper.setPart(level, BUS, Direction.NORTH, null, AEParts.STORAGE_BUS.asItem());
        PartHelper.setPart(level, BUS, Direction.UP, null, AEParts.ANNIHILATION_PLANE.asItem());
        PartHelper.setPart(level, BUS, Direction.DOWN, null, AEParts.ANNIHILATION_PLANE.asItem());
    }

    private static void inspect(MinecraftServer server) {
        ServerLevel level = server.overworld();
        IInWorldGridNodeHost host = GridHelper.getNodeHost(level, BUS);
        IGridNode node = host == null ? null : host.getGridNode(null);
        require(node != null && node.isActive(), "The ME network on the cable bus never powered up");
        if (node == null) return;
        KeyCounter stored = node.getGrid().getStorageService().getCachedInventory();
        LOGGER.info("AE2: network holds {} keys; moon rock now {}", stored.size(), level.getBlockState(ROCK));

        require(stored.get(AEItemKey.of(Items.DIAMOND)) == 3, "The storage bus does not show the parachest's cargo");
        require(stored.get(AEFluidKey.of(GCFluids.FUEL)) > 0, "The storage bus does not show the parachest's fuel tank");
        require(level.getBlockState(ROCK).isAir(), "The annihilation plane never mined the moon rock (control)");
        require(level.getBlockState(LOCKED_BELOW).is(GCBlocks.TREASURE_CHEST_TIER_1), "An annihilation plane broke a locked treasure chest");
        require(stored.get(AEItemKey.of(Items.EMERALD)) == 0, "AE2 reached a locked treasure chest's loot");
        level.setChunkForced(CELL.getX() >> 4, CELL.getZ() >> 4, false);
    }

    private static void placeLockedChest(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, GCBlocks.TREASURE_CHEST_TIER_1.defaultBlockState());
        TreasureChestBlockEntity chest = (TreasureChestBlockEntity) level.getBlockEntity(pos);
        chest.setItem(0, new ItemStack(Items.EMERALD, 5));
    }
}

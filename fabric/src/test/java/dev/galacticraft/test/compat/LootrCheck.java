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

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** Uses only vanilla classes, so it runs on both loaders. */
public final class LootrCheck {
    private static final BlockPos ORIGIN = new BlockPos(3000, 64, 3000);
    private static final java.util.List<BoundingBox> BOXES = new java.util.ArrayList<>();

    private LootrCheck() {}

    public static void check(MinecraftServer server) {
        TagKey<Block> blacklist = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("lootr", "convert/blacklist"));
        require(GCBlocks.TREASURE_CHEST_TIER_1.defaultBlockState().is(blacklist), "Treasure chests are not on Lootr's blacklist");

        Checks.later(server, 1, LootrCheck::place);
    }

    /** Generated as real worldgen so Lootr converts their chests. */
    private static void place(MinecraftServer server) {
        // Chest rooms are random, so take several dungeons, plus ruins, whose chest always appears.
        for (BlockPos origin : List.of(ORIGIN, ORIGIN.offset(2000, 0, 0), ORIGIN.offset(0, 0, 2000))) generate(server, "moon_boss", origin);
        generate(server, "moon_ruins", ORIGIN);
        // Lootr swaps containers as it sees them, so give it a few ticks.
        Checks.later(server, 200, LootrCheck::inspect);
    }

    private static void generate(MinecraftServer server, String name, BlockPos near) {
        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        Registry<Structure> registry = moon.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Holder<Structure> structure = registry.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("galacticraft", name)));
        var found = moon.getChunkSource().getGenerator().findNearestMapStructure(moon, HolderSet.direct(structure), near, 64, false);
        require(found != null, "No natural " + name + " near " + near);
        if (found == null) return;
        ChunkPos startChunk = new ChunkPos(found.getFirst());
        StructureStart start = moon.structureManager().getStartForStructure(SectionPos.bottomOf(moon.getChunk(startChunk.x, startChunk.z)),
                structure.value(), moon.getChunk(startChunk.x, startChunk.z, ChunkStatus.STRUCTURE_STARTS));
        require(start != null && start.isValid(), "No structure start for " + name + " at " + found.getFirst());
        if (start == null || !start.isValid()) return;
        BoundingBox box = start.getBoundingBox();
        BOXES.add(box);
        ChunkPos.rangeClosed(new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
                new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ())))
                // Lootr converts containers in ticking chunks, as it would around a player exploring.
                .forEach(chunk -> moon.setChunkForced(chunk.x, chunk.z, true));
        LOGGER.info("Lootr: generated a natural {} spanning {}", name, box);
    }

    private static void inspect(MinecraftServer server) {
        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        Map<String, Integer> containers = new TreeMap<>();
        int unconverted = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (BoundingBox box : BOXES) for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    pos.set(x, y, z);
                    var state = moon.getBlockState(pos);
                    if (!state.hasBlockEntity()) continue;
                    String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                    if (!id.contains("chest")) continue;
                    containers.merge(id, 1, Integer::sum);
                    if (id.equals("minecraft:chest") && moon.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest
                            && chest.getLootTable() != null) unconverted++;
                }
            }
        }
        LOGGER.info("Lootr: chests in the dungeon {}, still-vanilla loot chests {}", containers, unconverted);
        int lootr = containers.entrySet().stream().filter(e -> e.getKey().startsWith("lootr:")).mapToInt(Map.Entry::getValue).sum();
        int treasure = containers.getOrDefault("galacticraft:treasure_chest_tier_1", 0);
        require(lootr > 0, "No dungeon chest became a Lootr chest");
        require(unconverted == 0, unconverted + " loot chests were left as vanilla chests");
        require(treasure > 0, "The treasure chest was converted or is missing");
    }
}

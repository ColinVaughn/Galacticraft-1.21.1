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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.biome.GCBiomes;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PlanetIceClientTest implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("PlanetIceClientTest");
    private static final List<Block> SHOWCASE = List.of(Blocks.PACKED_ICE, GCBlocks.MARS_WATER_ICE, GCBlocks.MARS_LAYERED_ICE,
            GCBlocks.MARS_DRY_ICE, GCBlocks.MARS_FROZEN_BRINE, GCBlocks.MOON_ICY_REGOLITH);
    private record Site(String name, ResourceKey<Level> dimension, ResourceKey<Biome> biome, List<Block> expected) { }
    private static final List<Site> SITES = List.of(
            new Site("mars-polar", GCDimensions.MARS, GCBiomes.Mars.MARS_POLAR, List.of(GCBlocks.MARS_WATER_ICE, GCBlocks.MARS_LAYERED_ICE)),
            new Site("mars-frost", GCDimensions.MARS, GCBiomes.Mars.MARS_POLAR, List.of(GCBlocks.MARS_DRY_ICE)),
            new Site("moon-comet-tundra", GCDimensions.MOON, GCBiomes.Moon.COMET_TUNDRA, List.of(GCBlocks.MOON_ICY_REGOLITH)));

    private int stage, ticks, site;
    private volatile BlockPos target, focus;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("galacticraft.planet-ice.client-test")) return;
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client.getOverlay() != null) return;
        if (stage == 0) {
            if (client.screen == null) return;
            stage = 1;
            client.options.renderDistance().set(8);
            client.options.pauseOnLostFocus = false;
            client.createWorldOpenFlows().createFreshLevel("planet-ice-" + System.currentTimeMillis(),
                    new LevelSettings("Planet Ice Check", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(91, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions(), client.screen);
            return;
        }
        if (client.player == null || client.level == null || client.getSingleplayerServer() == null || client.screen != null) return;
        var server = client.getSingleplayerServer();
        ticks++;
        if (stage == 1) {
            stage = 2;
            ticks = 0;
            client.options.hideGui = true;
            client.options.setCameraType(CameraType.FIRST_PERSON);
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var level = player.serverLevel();
                level.setDayTime(6000);
                level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                for (int i = 0; i < SHOWCASE.size(); i++) level.setBlockAndUpdate(new BlockPos(i * 2, -60, 3), SHOWCASE.get(i).defaultBlockState());
                player.teleportTo(level, 5.5, -59, -1.5, 0, 28);
            });
            return;
        }
        if (stage == 2) {
            if (ticks == 40) capture(client, "planet-ice-showcase.png");
            if (ticks == 45) {
                stage = 3;
                ticks = 0;
                visit(client, SITES.get(site));
            }
            return;
        }
        if (stage == 3) {
            Site here = SITES.get(site);
            if (target == null || !client.level.dimension().equals(here.dimension())) {
                if (ticks > 2400) throw new AssertionError("Never arrived at " + here.name());
                return;
            }
            if (ticks < 80) return;
            if (ticks == 80) capture(client, "planet-ice-" + here.name() + ".png");
            if (ticks == 82) server.execute(() -> {
                ServerLevel level = server.getLevel(here.dimension());
                this.focus = scan(level, here);
                double x = focus.getX() - 7.5, y = focus.getY() + 3.5, z = focus.getZ() - 7.5;
                double dx = focus.getX() + 0.5 - x, dy = focus.getY() - 2 - (y + 1.6), dz = focus.getZ() + 0.5 - z;
                float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90);
                float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                server.getPlayerList().getPlayers().getFirst().teleportTo(level, x, y, z, yaw, pitch);
            });
            if (ticks == 140) capture(client, "planet-ice-" + here.name() + "-feature.png");
            if (ticks == 150) {
                if (++site < SITES.size()) {
                    ticks = 0;
                    target = null;
                    visit(client, SITES.get(site));
                } else {
                    LOGGER.info("PLANET ICE CLIENT CHECK PASSED");
                    stage = 4;
                }
            }
            return;
        }
        if (stage == 4 && ticks > 20) client.stop();
    }

    private void visit(Minecraft client, Site site) {
        var server = client.getSingleplayerServer();
        server.execute(() -> {
            ServerLevel level = server.getLevel(site.dimension());
            var found = level.findClosestBiome3d(biome -> biome.is(site.biome()), BlockPos.ZERO.atY(80), 6400, 32, 64);
            if (found == null) throw new AssertionError("No " + site.biome().location() + " near spawn");
            BlockPos at = found.getFirst();
            level.getChunk(at.getX() >> 4, at.getZ() >> 4);
            level.setDayTime(6000);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
            this.target = new BlockPos(at.getX(), y, at.getZ());
            LOGGER.info("{}: {} at {}", site.name(), site.biome().location(), this.target);
            server.getPlayerList().getPlayers().getFirst().teleportTo(level, at.getX() + 0.5, y + 2.6, at.getZ() + 0.5, 30, 22);
        });
    }

    private static BlockPos scan(ServerLevel level, Site site) {
        Block signature = site.expected().getFirst();
        BlockPos best = null;
        int bestScore = Integer.MIN_VALUE;
        Map<Block, Integer> counts = new HashMap<>();
        int spires = 0;
        BlockPos center = BlockPos.containing(level.getServer().getPlayerList().getPlayers().getFirst().position());
        for (int x = -48; x <= 48; x++) {
            for (int z = -48; z <= 48; z++) {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, center.getX() + x, center.getZ() + z);
                for (int y = top - 6; y < top; y++) {
                    counts.merge(level.getBlockState(new BlockPos(center.getX() + x, y, center.getZ() + z)).getBlock(), 1, Integer::sum);
                }
                BlockPos column = new BlockPos(center.getX() + x, top - 1, center.getZ() + z);
                if (level.getBlockState(column).is(GCBlocks.MARS_WATER_ICE)
                        && level.getBlockState(column.offset(3, -4, 0)).isAir()) spires++;
                if (level.getBlockState(column).is(signature)) {
                    int rise = top - level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX() + 4, column.getZ() + 4);
                    int score = rise * 64 - Math.abs(x) - Math.abs(z);
                    if (score > bestScore) {
                        bestScore = score;
                        best = column;
                    }
                }
            }
        }
        LOGGER.info("{} surface blocks: {}", site.name(), counts.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue()).limit(12).map(e -> e.getKey().getName().getString() + "=" + e.getValue()).toList());
        if (site.dimension() == GCDimensions.MARS) LOGGER.info("mars spire columns: {}", spires);
        for (Block vanilla : List.of(Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.ICE)) {
            if (counts.getOrDefault(vanilla, 0) > 0) throw new AssertionError(site.name() + " still generates " + vanilla + " x" + counts.get(vanilla));
        }
        for (Block expected : site.expected()) {
            if (counts.getOrDefault(expected, 0) == 0) throw new AssertionError(site.name() + " has no " + expected);
        }
        return best;
    }

    private static void capture(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), message -> LOGGER.info("{}", message.getString()));
    }
}

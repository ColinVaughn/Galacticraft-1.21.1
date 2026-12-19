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
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.block.special.SlimelingEggBlock;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class SlimelingShowcaseClientTest implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("SlimelingShowcaseClientTest");
    private static final int GROUND = -60;
    // Camera spots: x, y, z, yaw, pitch.
    private static final List<double[]> SHOTS = List.of(
            new double[]{3.5, GROUND + 1.4, -2.2, 0, 24},
            new double[]{-1.2, GROUND + 0.9, 2.2, -90, 16},
            new double[]{10.5, GROUND + 1.6, 0.2, 40, 30},
            new double[]{2.5, GROUND + 0.8, -0.4, 0, 18},
            new double[]{2.5, GROUND + 1.3, 2.4, 0, 32},
            new double[]{7.0, GROUND + 0.7, 0.9, 0, 22});

    private int stage, ticks;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("galacticraft.slimeling.client-test")) return;
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client.getOverlay() != null) return;
        if (stage == 0) {
            if (client.screen == null) return;
            stage = 1;
            client.options.renderDistance().set(6);
            client.options.pauseOnLostFocus = false;
            client.createWorldOpenFlows().createFreshLevel("slimeling-" + System.currentTimeMillis(),
                    new LevelSettings("Slimeling Check", GameType.CREATIVE, false, Difficulty.NORMAL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(7, false, false),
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
            server.execute(() -> build(server.getPlayerList().getPlayers().getFirst().serverLevel()));
            return;
        }
        if (stage == 2) {
            int shot = ticks / 60;
            if (shot >= SHOTS.size()) {
                LOGGER.info("SLIMELING CLIENT CHECK PASSED");
                stage = 3;
                ticks = 0;
                return;
            }
            if (ticks % 60 == 1) {
                double[] s = SHOTS.get(shot);
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                    player.teleportTo(player.serverLevel(), s[0], s[1], s[2], (float) s[3], (float) s[4]);
                });
            }
            if (ticks % 60 == 50) capture(client, "slimeling-" + shot + ".png");
            return;
        }
        if (stage == 3 && ticks > 20) client.stop();
    }

    private static void build(ServerLevel level) {
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
        List<Block> eggs = List.of(GCBlocks.RED_SLIMELING_EGG, GCBlocks.BLUE_SLIMELING_EGG, GCBlocks.YELLOW_SLIMELING_EGG);
        for (int i = 0; i < eggs.size(); i++) {
            level.setBlockAndUpdate(new BlockPos(i * 2, GROUND, 4), eggs.get(i).defaultBlockState());
            level.setBlockAndUpdate(new BlockPos(i * 2, GROUND, 6), eggs.get(i).defaultBlockState().setValue(SlimelingEggBlock.CRACKED, true));
        }
        level.setBlockAndUpdate(new BlockPos(7, GROUND, 5), GCBlocks.CREEPER_EGG.defaultBlockState());
        for (int x = 9; x <= 11; x++) for (int z = 3; z <= 5; z++) level.setBlockAndUpdate(new BlockPos(x, GROUND - 1, z), GCBlocks.BACTERIAL_SLUDGE.defaultBlockState());

        int[] colors = {SlimelingEntity.RED, SlimelingEntity.BLUE, SlimelingEntity.YELLOW};
        for (int i = 0; i < colors.length; i++) {
            SlimelingEntity slimeling = GCEntityTypes.SLIMELING.create(level);
            slimeling.setColor(colors[i]);
            place(level, slimeling, i * 2 + 0.5, 1.5, 200);
        }
        place(level, GCEntityTypes.SLUDGELING.create(level), 7.5, 2.5, 160);
        place(level, GCEntityTypes.SLUDGELING.create(level), 8.6, 1.4, 230);
    }

    private static void place(ServerLevel level, Mob mob, double x, double z, float yaw) {
        mob.moveTo(x, GROUND, z, yaw, 0);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }

    private static void capture(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), message -> LOGGER.info("{}", message.getString()));
    }
}

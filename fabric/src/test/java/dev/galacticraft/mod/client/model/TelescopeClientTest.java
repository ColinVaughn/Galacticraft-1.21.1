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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.SpaceflightTransition;
import dev.galacticraft.mod.client.render.dimension.SurfaceCelestialRenderer;
import dev.galacticraft.mod.client.telescope.TelescopeView;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.TelescopeObservations;
import dev.galacticraft.mod.util.DimensionTime;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Run with {@code gradlew :fabric:runClient -PtelescopeClientTest -Prei=false -Pastrocraft=false}. */
public final class TelescopeClientTest implements ClientModInitializer {
    private final List<String> failures = java.util.Collections.synchronizedList(new ArrayList<>());
    private int stage, ticks, timeout;
    private volatile BlockPos telescope;
    private ResourceLocation earthTarget;
    private boolean sunKicked;

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("galacticraft.telescope.client-test")) ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (++timeout > 14000) {
            throw new AssertionError("Telescope check timed out in stage " + stage + " (screen " + client.screen
                    + ", dimension " + (client.level == null ? null : client.level.dimension().location())
                    + ", transition " + SpaceflightTransition.isActive() + ")");
        }
        if (stage >= 2 && client.screen instanceof PauseScreen) client.setScreen(null);
        if (client.getOverlay() != null || SpaceflightTransition.isActive()) return;
        if (stage == 0) {
            if (client.screen == null) return;
            stage = 1;
            org.lwjgl.glfw.GLFW.glfwHideWindow(client.getWindow().getWindow());
            org.lwjgl.glfw.GLFW.glfwSetWindowSize(client.getWindow().getWindow(), 1280, 720);
            client.options.renderDistance().set(10);
            client.options.pauseOnLostFocus = false;
            client.options.tutorialStep = TutorialSteps.NONE;
            client.createWorldOpenFlows().createFreshLevel("telescope-" + System.currentTimeMillis(),
                    new LevelSettings("Telescope Check", GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(73, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions(), client.screen);
            return;
        }
        if (client.player == null || client.level == null || client.getSingleplayerServer() == null) return;
        if (client.screen != null) return;
        ticks++;
        switch (stage) {
            case 1 -> {
                setUp(client, Level.OVERWORLD, 6000L);
                stage = 2;
                ticks = 0;
            }
            case 2 -> {
                if (!arrived(client, Level.OVERWORLD)) return;
                client.options.hideGui = true;
                client.options.setCameraType(CameraType.FIRST_PERSON);
                Vec3 eye = Vec3.atCenterOf(telescope).add(2.0, 1.0, -1.9);
                if (client.player.getEyePosition().distanceTo(eye) > 0.5) {
                    if (ticks % 20 == 1) teleport(client, eye);
                    return;
                }
                look(client, client.player.getEyePosition(), Vec3.atCenterOf(telescope).add(0, 0.15, 0));
                if (ticks < 120) return;
                shot(client, "block");
                client.options.hideGui = false;
                stage = 20;
                ticks = 0;
                setDay(client);
            }
            case 20 -> {
                if (ticks == 20) open(client);
                if (ticks == 70) shot(client, "earth-day");
                if (ticks < 75) return;
                TelescopeView.stop(null);
                stage = 3;
                ticks = 0;
                setNight(client, Level.OVERWORLD);
            }
            case 3 -> {
                if (ticks == 20) open(client);
                if (ticks < 30 || !TelescopeView.isActive()) return;
                var sky = SurfaceCelestialRenderer.sightings(client.level, 1.0F);
                SurfaceCelestialRenderer.Sighting best = null;
                for (var sighting : sky) {
                    if (sighting.sun() || sighting.name().equals("moon")) continue;
                    if (!TelescopeObservations.observable(sighting.body().location())) continue;
                    if (best == null || sighting.direction().y > best.direction().y) best = sighting;
                }
                if (best == null || best.direction().y < 0.05) {
                    failures.add("no planet above the Overworld horizon at midnight");
                    stage = 5;
                    ticks = 0;
                    return;
                }
                earthTarget = best.body().location();
                aimAt(client, best.direction());
                if (ticks < 60) {
                    TelescopeView.scroll(Math.log(2.0 / TelescopeView.zoom()) / Math.log(1.25));
                    return;
                }
                if (ticks == 60) {
                    shot(client, "earth-wide");
                    return;
                }
                TelescopeView.scroll(Math.log(250.0 / TelescopeView.zoom()) / Math.log(1.25));
                KeyMapping.click(client.options.keyAttack.getDefaultKey());
                Constant.LOGGER.info("TELESCOPE locking onto {} from Earth", earthTarget);
                stage = 4;
                ticks = 0;
            }
            case 4 -> {
                if (ticks == 50) shot(client, "earth-" + earthTarget.getPath());
                if (TelescopeView.observed().contains(earthTarget)) {
                    Constant.LOGGER.info("TELESCOPE observed {} after {} ticks", earthTarget, ticks);
                    if (ticks < 50) return;
                    stage = 5;
                    ticks = 0;
                } else if (ticks > 260) {
                    failures.add("observing " + earthTarget + " from Earth never reached the log (target " + TelescopeView.target() + ", zoom " + TelescopeView.zoom() + ")");
                    stage = 5;
                    ticks = 0;
                }
            }
            case 5 -> {
                TelescopeView.stop(null);
                setUp(client, GCDimensions.MOON, 0L);
                stage = 6;
                ticks = 0;
            }
            case 6 -> {
                if (!arrived(client, GCDimensions.MOON)) {
                    // A cross-dimension teleport on an overloaded integrated server sometimes never lands; send it again.
                    if (ticks % 400 == 0) setUp(client, GCDimensions.MOON, 0L);
                    return;
                }
                if (ticks == 60) open(client);
                if (ticks < 70 || !TelescopeView.isActive()) return;
                var earth = TelescopeView.find(SurfaceCelestialRenderer.sightings(client.level, 1.0F), Constant.id("earth"));
                if (earth == null) {
                    failures.add("Earth is not in the lunar sky");
                    stage = 8;
                    ticks = 0;
                    return;
                }
                aimAt(client, earth.direction());
                TelescopeView.scroll(Math.log(12.0 / TelescopeView.zoom()) / Math.log(1.25));
                KeyMapping.click(client.options.keyAttack.getDefaultKey());
                stage = 7;
                ticks = 0;
            }
            case 7 -> {
                if (ticks == 50) shot(client, "moon-earth");
                if (TelescopeView.observed().contains(Constant.id("earth"))) {
                    if (ticks < 50) return;
                    stage = 8;
                    ticks = 0;
                } else if (ticks > 260) {
                    failures.add("observing Earth from the Moon never reached the log");
                    stage = 8;
                    ticks = 0;
                }
            }
            case 8 -> {
                if (ticks == 1) TelescopeView.stop(null);
                if (ticks == 2) open(client);
                if (ticks < 12 || !TelescopeView.isActive()) return;
                for (var sighting : SurfaceCelestialRenderer.sightings(client.level, 1.0F)) {
                    if (sighting.sun()) aimAt(client, sighting.direction());
                }
                TelescopeView.scroll(Math.log(8.0 / TelescopeView.zoom()) / Math.log(1.25));
                stage = 9;
                ticks = 0;
            }
            case 9 -> {
                if (ticks == 6) shot(client, "sun-glare");
                if (!TelescopeView.isActive()) sunKicked = true;
                if (ticks < 60) return;
                if (!sunKicked) failures.add("looking at the Sun through the telescope did nothing");
                if (!failures.isEmpty()) throw new AssertionError("Telescope check failed: " + String.join("; ", failures));
                Constant.LOGGER.info("TELESCOPE CLIENT CHECK PASSED");
                client.stop();
                stage = 10;
            }
            default -> { }
        }
    }

    private void setUp(Minecraft client, ResourceKey<Level> dimension, long vanillaTime) {
        client.getSingleplayerServer().execute(() -> {
            ServerLevel level = client.getSingleplayerServer().getLevel(dimension);
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
            level.setDayTime(DimensionTime.sameTimeOfDay(vanillaTime, DimensionTime.dayLength(level)));
            int x = 8, z = 8;
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos at = new BlockPos(x, y, z);
            level.setBlockAndUpdate(at, GCBlocks.TELESCOPE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
            this.telescope = at;
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.getAbilities().invulnerable = true;
            player.onUpdateAbilities();
            player.teleportTo(level, x + 0.5, y, z + 1.6, 180.0F, 0.0F);
        });
    }

    private void setDay(Minecraft client) {
        client.getSingleplayerServer().execute(() -> {
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.teleportTo(player.serverLevel(), telescope.getX() + 0.5, telescope.getY(), telescope.getZ() + 1.6, 180.0F, 0.0F);
        });
    }

    private void setNight(Minecraft client, ResourceKey<Level> dimension) {
        client.getSingleplayerServer().execute(() -> {
            ServerLevel level = client.getSingleplayerServer().getLevel(dimension);
            level.setDayTime(DimensionTime.sameTimeOfDay(18000L, DimensionTime.dayLength(level)));
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.teleportTo(level, telescope.getX() + 0.5, telescope.getY(), telescope.getZ() + 1.6, 180.0F, 0.0F);
        });
    }

    private void open(Minecraft client) {
        client.getSingleplayerServer().execute(() -> {
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            var level = player.serverLevel();
            var state = level.getBlockState(telescope);
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(telescope), Direction.UP, telescope, false);
            var result = state.useWithoutItem(level, player, hit);
            Constant.LOGGER.info("TELESCOPE use at {} -> {}", telescope, result);
        });
    }

    private boolean arrived(Minecraft client, ResourceKey<Level> dimension) {
        return client.level.dimension().equals(dimension) && telescope != null
                && client.player.position().distanceTo(Vec3.atCenterOf(telescope)) < 6.0;
    }

    private void teleport(Minecraft client, Vec3 eye) {
        client.getSingleplayerServer().execute(() -> {
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.getAbilities().flying = true;
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.teleportTo(player.serverLevel(), eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        });
    }

    private static void look(Minecraft client, Vec3 eye, Vec3 target) {
        Vec3 d = target.subtract(eye);
        aimAt(client, d.normalize());
    }

    private static void aimAt(Minecraft client, Vec3 dir) {
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) -Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, dir.y))));
        client.player.setYRot(yaw);
        client.player.setXRot(pitch);
        client.player.yRotO = yaw;
        client.player.xRotO = pitch;
    }

    private static void shot(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, "telescope-" + name + ".png", client.getMainRenderTarget(), ignored -> {});
        Constant.LOGGER.info("TELESCOPE SHOT {}", name);
    }
}

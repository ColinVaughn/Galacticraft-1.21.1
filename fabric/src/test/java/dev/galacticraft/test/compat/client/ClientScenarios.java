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

package dev.galacticraft.test.compat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs the scenario named by {@code galacticraft.compat.client-test} in a fresh world and logs
 * "COMPAT CLIENT CHECK PASSED/FAILED: name" before the client stops.
 */
public final class ClientScenarios {
    public static final Logger LOGGER = LoggerFactory.getLogger("CompatClientTest");
    /** Set by a runner when a player's chat reaches the server; the map check needs none to. */
    public static volatile String leakedChat;

    private static ClientScenario scenario;
    private static boolean created, finished;
    private static int ticks;
    private static final List<String> FAILURES = new ArrayList<>();

    private ClientScenarios() {}

    public static ClientScenario create(String name) {
        return switch (name) {
            case "jade" -> new JadeScenario();
            case "map" -> new MapScenario();
            case "dynamiclights" -> new DynamicLightsScenario();
            case "kinetic" -> new KineticGeneratorScenario();
            case "station" -> new StationScenario();
            case "marslanding" -> new MarsLandingScenario();
            case "oxygenhud" -> new OxygenHudScenario();
            case "oldjar" -> new OldJarScenario();
            case "mercurysun" -> new MercurySunScenario();
            default -> throw new IllegalArgumentException("No compat client check named " + name);
        };
    }

    public static void require(boolean valid, String message) {
        if (!valid) FAILURES.add(message);
    }

    public static void tick(Minecraft client, String name) {
        if (finished || client.getOverlay() != null) return;
        if (scenario == null) scenario = create(name);
        if (!created && client.screen != null) {
            if (!scenario.readyForWorld(client)) return;
            created = true;
            client.options.pauseOnLostFocus = false;
            client.createWorldOpenFlows().createFreshLevel("compat-" + name + "-" + System.currentTimeMillis(),
                    new LevelSettings("Compat " + name, scenario.gameType(), false, Difficulty.PEACEFUL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(17, false, false),
                    registry -> registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(scenario.preset())
                            .value().createWorldDimensions(), client.screen);
            return;
        }
        if (ticks > 0 && client.screen instanceof DisconnectedScreen) {
            // A packet the client failed to handle kicks it to this screen, where nothing ticks again.
            FAILURES.add("the client was disconnected: " + client.screen.getNarrationMessage().getString());
            finished = true;
            LOGGER.error("COMPAT CLIENT CHECK FAILED: {} {}", name, FAILURES);
            client.stop();
            return;
        }
        if (client.level == null || client.player == null || client.getSingleplayerServer() == null) return;
        if (client.screen != null && !scenario.ticksOver(client.screen)) return;
        boolean done;
        try {
            done = scenario.tick(client, ++ticks);
        } catch (Throwable t) {
            LOGGER.error("Compat client check threw", t);
            FAILURES.add(t.toString());
            done = true;
        }
        if (!done) return;
        finished = true;
        if (FAILURES.isEmpty()) LOGGER.info("COMPAT CLIENT CHECK PASSED: {}", name);
        else LOGGER.error("COMPAT CLIENT CHECK FAILED: {} {}", name, FAILURES);
        client.stop();
    }
}

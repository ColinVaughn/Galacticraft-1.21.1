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
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.List;

import static dev.galacticraft.test.compat.client.ClientScenarios.LOGGER;
import static dev.galacticraft.test.compat.client.ClientScenarios.require;

/** Galacticraft's generators run on Distant Horizons' worker threads here; errors land in the log. */
final class DistantHorizonsScenario implements ClientScenario {
    private static final int STAY_TICKS = 900;
    private static final List<String> PLANETS = List.of("moon", "mars", "venus", "mercury", "asteroid", "jupiter");

    @Override
    public GameType gameType() {
        return GameType.SPECTATOR;
    }

    @Override
    public ResourceKey<WorldPreset> preset() {
        return WorldPresets.NORMAL;
    }

    @Override
    public boolean tick(Minecraft client, int ticks) {
        int index = ticks / STAY_TICKS;
        int phase = ticks % STAY_TICKS;
        if (index >= PLANETS.size()) return true;
        String planet = PLANETS.get(index);
        if (phase == 1) {
            var server = client.getSingleplayerServer();
            server.execute(() -> {
                var level = server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("galacticraft", planet)));
                require(level != null, "no level for " + planet);
                if (level == null) return;
                server.getPlayerList().getPlayers().getFirst().teleportTo(level, 0.5, 200, 0.5, 45, 25);
                LOGGER.info("DISTANT HORIZONS: arrived at {}", planet);
            });
        }
        if (phase == STAY_TICKS - 5) {
            Screenshot.grab(client.gameDirectory, "dh-" + planet + ".png", client.getMainRenderTarget(), message -> {});
        }
        return false;
    }
}

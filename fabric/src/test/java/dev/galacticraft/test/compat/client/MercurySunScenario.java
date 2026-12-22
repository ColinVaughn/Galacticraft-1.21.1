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

import dev.galacticraft.mod.util.DimensionTime;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.level.GameRules;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Needs a normal world: the dark box below the horizon, once drawn with the Sun's shader, is hidden in a flat one. */
public final class MercurySunScenario implements ClientScenario {
    // The corona at full opacity, which only appears when it is drawn without blending.
    private static final int R = 255, G = 168, B = 71;
    // Yaw and pitch offsets from the Sun, and eye height. The horizon is at 63.
    private static final float[][] LOOKS = {{0, 0, 40}, {0, 20, 40}, {90, 20, 40}, {180, 20, 40}, {270, 20, 40}, {0, 20, 180}};
    private int stage, wait, look;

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
        switch (stage) {
            case 0 -> {
                client.options.hideGui = true;
                client.getSingleplayerServer().execute(() -> {
                    var server = client.getSingleplayerServer();
                    var level = server.getLevel(GCDimensions.MERCURY);
                    level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                    level.setDayTime(DimensionTime.sameTimeOfDay(6000, DimensionTime.dayLength(level)));
                    server.getPlayerList().getPlayers().getFirst().teleportTo(level, 0, LOOKS[0][2], 0, 0, -90);
                });
                stage = 1;
            }
            case 1 -> {
                if (!client.level.dimension().equals(GCDimensions.MERCURY)) {
                    ClientScenarios.require(++wait < 600, "never arrived on Mercury");
                    return wait >= 600;
                }
                double angle = client.level.getTimeOfDay(1) * Math.PI * 2;
                float yaw = Math.sin(angle) > 0 ? -90 : 90;
                float pitch = (float) -Math.toDegrees(Math.asin(Math.cos(angle)));
                client.player.setYRot(yaw + LOOKS[look][0]);
                client.player.setXRot(Math.min(90, pitch + LOOKS[look][1]));
                if (++wait < 60) return false;
                int slab = 0;
                try (var image = Screenshot.takeScreenshot(client.getMainRenderTarget())) {
                    for (int x = 0; x < image.getWidth(); x += 2) {
                        for (int y = 0; y < image.getHeight(); y += 2) {
                            int pixel = image.getPixelRGBA(x, y);
                            if (Math.abs((pixel & 255) - R) <= 3 && Math.abs((pixel >>> 8 & 255) - G) <= 3
                                    && Math.abs((pixel >>> 16 & 255) - B) <= 3) slab++;
                        }
                    }
                }
                Screenshot.grab(client.gameDirectory, "mercury-sun-" + look + ".png", client.getMainRenderTarget(), ignored -> {});
                ClientScenarios.LOGGER.info("Mercury sun view {} (eye y {}): {} opaque corona pixels", look, client.player.getEyeY(), slab);
                ClientScenarios.require(slab < 40, "view " + look + " has " + slab + " opaque corona pixels behind the Sun");
                wait = 0;
                if (++look >= LOOKS.length) return true;
                if (LOOKS[look][2] != LOOKS[look - 1][2]) {
                    double y = LOOKS[look][2];
                    client.getSingleplayerServer().execute(() -> {
                        var player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                        player.teleportTo(player.serverLevel(), 0, y, 0, 0, -90);
                    });
                }
                return false;
            }
            default -> { }
        }
        return false;
    }
}

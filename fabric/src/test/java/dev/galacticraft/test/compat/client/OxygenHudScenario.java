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
package dev.galacticraft.test.compat.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.platform.Platform;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.api.config.HudPosition;
import dev.galacticraft.mod.api.config.HudPosition.Corner;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.gui.overlay.JupiterPressureOverlay;
import dev.galacticraft.mod.client.gui.overlay.OxygenOverlay;
import dev.galacticraft.mod.client.gui.screen.ingame.OxygenHudScreen;
import dev.galacticraft.mod.config.ConfigImpl;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.network.s2c.JupiterPressurePayload;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.GameType;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;

public final class OxygenHudScenario implements ClientScenario {
    private final ConfigImpl config = (ConfigImpl) Galacticraft.CONFIG;

    @Override
    public GameType gameType() {
        return GameType.SURVIVAL;
    }

    @Override
    public boolean ticksOver(Screen screen) {
        return true;
    }

    @Override
    public boolean tick(Minecraft client, int ticks) {
        switch (ticks) {
            case 1 -> {
                this.config.setOxygenHudPosition(ConfigImpl.DEFAULT_OXYGEN_HUD_POSITION);
                var server = client.getSingleplayerServer();
                server.execute(() -> {
                    var gear = server.getPlayerList().getPlayers().getFirst().galacticraft$getGearInv();
                    gear.setItem(GCAccessorySlots.OXYGEN_MASK_SLOT, GCItems.OXYGEN_MASK.getDefaultInstance());
                    gear.setItem(GCAccessorySlots.OXYGEN_GEAR_SLOT, GCItems.OXYGEN_GEAR.getDefaultInstance());
                });
            }
            case 60 -> {
                screenshot(client, "default");
                var key = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_F9);
                GCKeyBinds.MOVE_OXYGEN_HUD.setKey(key);
                KeyMapping.resetMapping();
                KeyMapping.click(key);
            }
            case 70 -> {
                var screen = editor(client);
                int width = OxygenOverlay.width(client.player);
                double x = screen.width - 4 - width / 2.0, y = 4 + OxygenOverlay.HEIGHT / 2.0;
                screen.mouseClicked(x, y, 0);
                screen.mouseDragged(width / 2.0 + 10, screen.height - 20 - OxygenOverlay.HEIGHT / 2.0, 0, 0, 0);
                screen.mouseReleased(width / 2.0 + 10, screen.height - 20 - OxygenOverlay.HEIGHT / 2.0, 0);
                screen.mouseDragged(0, 0, 0, 0, 0);
                expect(new HudPosition(Corner.BOTTOM_LEFT, 10, 20), "after dragging");
                screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
                screen.keyPressed(GLFW.GLFW_KEY_UP, 0, 0);
                expect(new HudPosition(Corner.BOTTOM_LEFT, 11, 21), "after the arrow keys");
            }
            case 80 -> {
                screenshot(client, "editor");
                editor(client).keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0);
                ClientScenarios.require(client.screen == null, "Escape did not close the editor");
                try {
                    String saved = Files.readString(client.gameDirectory.toPath().resolve("config/galacticraft.json"));
                    ClientScenarios.require(saved.contains("\"oxygen_hud_corner\": \"BOTTOM_LEFT\"") && saved.contains("\"oxygen_hud_x\": 11"),
                            "the position was not saved");
                } catch (IOException e) {
                    ClientScenarios.require(false, "cannot read the config: " + e);
                }
            }
            case 90 -> {
                screenshot(client, "moved");
                client.setScreen(new OxygenHudScreen());
                var screen = editor(client);
                screen.mouseClicked(screen.width / 2.0 - 40, screen.height / 2.0 + 20, 0);
                expect(ConfigImpl.DEFAULT_OXYGEN_HUD_POSITION, "after Reset");
                screen.mouseClicked(screen.width / 2.0 + 40, screen.height / 2.0 + 20, 0);
                ClientScenarios.require(client.screen == null, "Done did not close the editor");
            }
            case 95 -> {
                if (Platform.isModLoaded("cloth_config") || Platform.isModLoaded("cloth-config")) {
                    client.setScreen(ConfigImpl.ConfigScreen.INSTANCE.create(null));
                }
            }
            case 105 -> {
                screenshot(client, "config");
                client.setScreen(null);
                var server = client.getSingleplayerServer();
                server.execute(() -> server.getPlayerList().getPlayers().getFirst()
                        .teleportTo(server.getLevel(GCDimensions.JUPITER), 0, 200, 0, 0, 0));
            }
            case 200 -> {
                JupiterPressureOverlay.accept(new JupiterPressurePayload(2.5F, 4, 0.5F, 0));
                this.config.setOxygenHudPosition(new HudPosition(Corner.BOTTOM_LEFT, 10, 20));
            }
            case 205 -> {
                screenshot(client, "jupiter-bottom-left");
                this.config.setOxygenHudPosition(ConfigImpl.DEFAULT_OXYGEN_HUD_POSITION);
            }
            case 210 -> screenshot(client, "jupiter-default");
            default -> {
                return ticks > 210;
            }
        }
        return false;
    }

    private static OxygenHudScreen editor(Minecraft client) {
        if (client.screen instanceof OxygenHudScreen screen) return screen;
        throw new AssertionError("the editor is not open: " + client.screen);
    }

    private void expect(HudPosition expected, String when) {
        ClientScenarios.require(expected.equals(this.config.oxygenHudPosition()), when + ": " + this.config.oxygenHudPosition());
    }

    private static void screenshot(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, "oxygen-hud-" + name + ".png", client.getMainRenderTarget(), ignored -> {});
    }
}

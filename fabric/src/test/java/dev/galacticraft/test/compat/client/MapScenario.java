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

import dev.architectury.platform.Platform;
import dev.galacticraft.mod.compat.map.JourneyMapWaypoints;
import dev.galacticraft.mod.compat.map.LandingSites;
import dev.galacticraft.mod.content.GCEntityTypes;
import net.minecraft.client.Minecraft;

import static dev.galacticraft.test.compat.client.ClientScenarios.LOGGER;
import static dev.galacticraft.test.compat.client.ClientScenarios.require;

/** Xaero's waypoint line must never reach the server as chat. */
final class MapScenario implements ClientScenario {
    private boolean landed;
    private int before = -1;

    @SuppressWarnings("unchecked")
    private static java.util.List<String> chatLines(Minecraft client) {
        try {
            var field = net.minecraft.client.gui.components.ChatComponent.class.getDeclaredField("allMessages");
            field.setAccessible(true);
            return ((java.util.List<net.minecraft.client.GuiMessage>) field.get(client.gui.getChat())).stream()
                    .map(message -> message.content().getString()).toList();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean tick(Minecraft client, int ticks) {
        boolean journeyMap = Platform.isModLoaded("journeymap");
        if (ticks == 100) {
            if (journeyMap) this.before = JourneyMapWaypoints.count();
            var server = client.getSingleplayerServer();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var lander = GCEntityTypes.LANDER.create(player.serverLevel());
                lander.moveTo(player.getX(), player.getY(), player.getZ());
                player.serverLevel().addFreshEntity(lander);
                player.startRiding(lander, true);
                LandingSites.notifyCrew(lander);
                this.landed = true;
            });
        }
        if (ticks == 160) {
            require(this.landed, "The lander never notified its crew");
            require(ClientScenarios.leakedChat == null, "Chat reached the server: " + ClientScenarios.leakedChat);
            if (journeyMap) {
                int after = JourneyMapWaypoints.count();
                String latest = JourneyMapWaypoints.describeLatest();
                LOGGER.info("Map: JourneyMap waypoints {} -> {}, latest '{}'", this.before, after, latest);
                // The test notifies once and the lander's own touchdown may notify again.
                require(after > this.before, "JourneyMap got no waypoint");
                require(latest.equals("Landing Site (Earth) in group Earth"), "JourneyMap waypoint is '" + latest + "'");
            }
            if (Platform.isModLoaded("xaerominimap") || Platform.isModLoaded("xaerominimapfair")) {
                String offer = chatLines(client).stream().filter(line -> line.contains("shared a waypoint")).findFirst().orElse(null);
                LOGGER.info("Map: Xaero's offer in chat: {}", offer);
                require(offer != null && offer.contains("Landing Site (Earth)"), "Xaero did not offer the landing site");
                require(chatLines(client).stream().noneMatch(line -> line.contains("xaero-waypoint:")), "Xaero's raw line was shown");
            }
            client.player.stopRiding();
        }
        return ticks >= 180;
    }
}

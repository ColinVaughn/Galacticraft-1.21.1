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

package dev.galacticraft.mod.compat.map;

import dev.architectury.platform.Platform;
import dev.galacticraft.api.accessor.LevelBodyAccessor;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Xaero's Minimap has no API, but it turns a chat line in its waypoint-sharing format into an "add waypoint"
 * offer; the line is injected locally, only when Xaero is installed.
 */
public final class MapWaypoints {
    private MapWaypoints() {}

    public static boolean hasMapMod() {
        return Platform.isModLoaded("journeymap") || hasXaero();
    }

    private static boolean hasXaero() {
        return Platform.isModLoaded("xaerominimap") || Platform.isModLoaded("xaerominimapfair");
    }

    public static void addLandingSite(BlockPos pos) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        ResourceKey<Level> dimension = client.level.dimension();
        String planet = planetName(client.level);
        String name = Component.translatable(Translations.Compat.LANDING_SITE, planet).getString();
        if (Platform.isModLoaded("journeymap")) JourneyMapWaypoints.add(name, planet, pos, dimension);
        if (hasXaero()) {
            client.getConnection().handleSystemChat(new ClientboundSystemChatPacket(
                    Component.literal("<Galacticraft> " + xaeroShareLine(name, pos, dimension)), false));
        }
    }

    /** Map mods label dimensions by their raw id ("moon"), so waypoints carry the planet's own name. */
    public static String planetName(Level level) {
        Holder<CelestialBody<?, ?>> body = ((LevelBodyAccessor) level).galacticraft$getCelestialBody();
        if (body != null) return body.value().name().getString();
        String path = level.dimension().location().getPath().replace('_', ' ');
        return path.isEmpty() ? path : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    /** Xaero's share format: name:initials:x:y:z:color:rotate:yaw:destination, with the destination named like Xaero's waypoint folders. */
    public static String xaeroShareLine(String name, BlockPos pos, ResourceKey<Level> dimension) {
        String safeName = name.replace(":", "^col^");
        String initial = safeName.isEmpty() ? "L" : safeName.substring(0, 1).toUpperCase();
        String folder = dimension == Level.OVERWORLD ? "overworld" : dimension == Level.NETHER ? "the_nether"
                : dimension == Level.END ? "the_end" : "dim%" + dimension.location().getNamespace() + "$" + dimension.location().getPath();
        return "xaero-waypoint:" + safeName + ":" + initial + ":" + pos.getX() + ":" + pos.getY() + ":" + pos.getZ()
                + ":6:false:0:Internal-" + folder + "-waypoints";
    }
}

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

import dev.galacticraft.mod.Constant;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.JourneyMapPlugin;
import journeymap.api.v2.common.waypoint.Waypoint;
import journeymap.api.v2.common.waypoint.WaypointFactory;
import journeymap.api.v2.common.waypoint.WaypointGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapWaypoints implements IClientPlugin {
    private static @Nullable IClientAPI api;

    @Override
    public void initialize(IClientAPI clientApi) {
        api = clientApi;
    }

    @Override
    public String getModId() {
        return Constant.MOD_ID;
    }

    static void add(String name, String planet, BlockPos pos, ResourceKey<Level> dimension) {
        if (api == null) return;
        WaypointGroup group = api.getWaypointGroupByName(Constant.MOD_ID, planet);
        if (group == null) {
            group = WaypointFactory.createWaypointGroup(Constant.MOD_ID, planet);
            api.addWaypointGroup(group);
        }
        Waypoint waypoint = WaypointFactory.createClientWaypoint(Constant.MOD_ID, pos, name, dimension, true);
        group.addWaypoint(waypoint);
        api.addWaypoint(Constant.MOD_ID, waypoint);
    }

    public static String describeLatest() {
        if (api == null) return "<no api>";
        var waypoints = api.getWaypoints(Constant.MOD_ID);
        if (waypoints.isEmpty()) return "<none>";
        Waypoint latest = waypoints.get(waypoints.size() - 1);
        WaypointGroup group = api.getWaypointGroup(latest.getGroupId());
        return latest.getName() + " in group " + (group == null ? "<none>" : group.getName());
    }

    public static int count() {
        return api == null ? -1 : api.getWaypoints(Constant.MOD_ID).size();
    }
}

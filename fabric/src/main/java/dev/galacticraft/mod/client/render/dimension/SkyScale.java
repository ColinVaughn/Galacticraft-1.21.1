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

package dev.galacticraft.mod.client.render.dimension;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Surface-sky sizes: the flight map is squeezed (planets would look hundreds of times too large), so bodies keep its
 * directions but take apparent size from real radii and distances.
 */
public final class SkyScale {
    public static final double AU_KM = 149_597_870.7;
    /** Size multiplier for the Sun and planet/moon pairs. */
    public static final double DRAMATIC = 6.0;
    public static final double MIN_DIAMETER_DEGREES = 0.12;

    /** A null {@code parent} means the Sun. */
    public record Body(double radiusKm, @Nullable String parent, double orbitKm) {
    }

    static final String SUN = "sol";
    private static final Map<String, Body> BODIES = Map.ofEntries(
            Map.entry(SUN, new Body(696_000.0, null, 0.0)),
            Map.entry("mercury", new Body(2_439.7, null, 0.387 * AU_KM)),
            Map.entry("venus", new Body(6_051.8, null, 0.723 * AU_KM)),
            Map.entry("earth", new Body(6_371.0, null, 1.0 * AU_KM)),
            Map.entry("moon", new Body(1_737.4, "earth", 384_400.0)),
            Map.entry("mars", new Body(3_389.5, null, 1.524 * AU_KM)),
            Map.entry("asteroid", new Body(470.0, null, 2.77 * AU_KM)),
            Map.entry("jupiter", new Body(69_911.0, null, 5.203 * AU_KM)),
            Map.entry("saturn", new Body(58_232.0, null, 9.537 * AU_KM)),
            Map.entry("uranus", new Body(25_362.0, null, 19.19 * AU_KM)),
            Map.entry("neptune", new Body(24_622.0, null, 30.07 * AU_KM)));

    private SkyScale() {
    }

    public static boolean knows(String id) {
        return BODIES.containsKey(id);
    }

    @Nullable
    static Vec3 realPosition(String id, Map<String, Vec3> map) {
        Body body = BODIES.get(id);
        Vec3 here = map.get(id);
        if (body == null || here == null) return null;
        if (id.equals(SUN)) return Vec3.ZERO;
        String parentId = body.parent() == null ? SUN : body.parent();
        Vec3 parentMap = map.get(parentId);
        Vec3 parentReal = parentId.equals(SUN) ? Vec3.ZERO : realPosition(parentId, map);
        if (parentMap == null || parentReal == null) return null;
        Vec3 direction = here.subtract(parentMap);
        if (direction.lengthSqr() < 1.0E-9) return null;
        return parentReal.add(direction.normalize().scale(body.orbitKm()));
    }

    public static double trueDiameterDegrees(String observer, String body, Map<String, Vec3> map) {
        Vec3 from = realPosition(observer, map);
        Vec3 to = realPosition(body, map);
        Body data = BODIES.get(body);
        if (from == null || to == null || data == null) return Double.NaN;
        double distance = Math.max(data.radiusKm() * 1.0001, from.distanceTo(to));
        return Math.toDegrees(2.0 * Math.asin(data.radiusKm() / distance));
    }

    public static double drawnDiameterDegrees(String observer, String body, Map<String, Vec3> map) {
        return drawnDiameterDegrees(observer, body, map, MIN_DIAMETER_DEGREES);
    }

    public static double drawnDiameterDegrees(String observer, String body, Map<String, Vec3> map, double minimumDegrees) {
        return drawnDiameterDegrees(observer, body, map, minimumDegrees, DRAMATIC);
    }

    public static double drawnDiameterDegrees(String observer, String body, Map<String, Vec3> map, double minimumDegrees, double drama) {
        double diameter = trueDiameterDegrees(observer, body, map);
        if (Double.isNaN(diameter)) return Double.NaN;
        if (isDramatic(observer, body)) diameter *= drama;
        return Math.max(minimumDegrees, Math.min(60.0, diameter));
    }

    static boolean isDramatic(String observer, String body) {
        if (body.equals(SUN)) return true;
        Body seen = BODIES.get(body), from = BODIES.get(observer);
        return seen != null && observer.equals(seen.parent()) || from != null && body.equals(from.parent());
    }

    /** Half the cube's face width. */
    public static double renderRadius(double renderDistance, double diameterDegrees) {
        return renderDistance * Math.tan(Math.toRadians(diameterDegrees) / 2.0);
    }
}

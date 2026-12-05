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

package dev.galacticraft.mod.world.gen.volcano;

public final class VolcanoMath {
    private VolcanoMath() {
    }

    public static double clamp01(double v) {
        return v < 0.0 ? 0.0 : (v > 1.0 ? 1.0 : v);
    }

    /** Also accepts {@code edge0 > edge1} for a falling step. */
    public static double smoothstep(double edge0, double edge1, double x) {
        double t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3.0 - 2.0 * t);
    }

    public static double wrapAngle(double a) {
        a = (a + Math.PI) % (Math.PI * 2.0);
        if (a < 0) a += Math.PI * 2.0;
        return a - Math.PI;
    }

    public static long mix64(long z) {
        z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
        z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
        return z ^ (z >>> 33);
    }

    public static long hash(long seed, long a, long b, long c) {
        long h = seed;
        h = mix64(h ^ (a * 0x9E3779B97F4A7C15L));
        h = mix64(h ^ (b * 0xC2B2AE3D27D4EB4FL));
        h = mix64(h ^ (c * 0x165667B19E3779F9L));
        return h;
    }

    public static double hash01(long seed, int x, int z) {
        return (hash(seed, x, z, 0x51ED) >>> 11) * 0x1.0p-53;
    }

    /** Range {@code [-1, 1]}. */
    public static double valueNoise(long seed, double x, double z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double fx = x - x0;
        double fz = z - z0;
        double sx = fx * fx * (3.0 - 2.0 * fx);
        double sz = fz * fz * (3.0 - 2.0 * fz);
        double a = hash01(seed, x0, z0);
        double b = hash01(seed, x0 + 1, z0);
        double c = hash01(seed, x0, z0 + 1);
        double d = hash01(seed, x0 + 1, z0 + 1);
        double top = a + (b - a) * sx;
        double bottom = c + (d - c) * sx;
        return (top + (bottom - top) * sz) * 2.0 - 1.0;
    }
}

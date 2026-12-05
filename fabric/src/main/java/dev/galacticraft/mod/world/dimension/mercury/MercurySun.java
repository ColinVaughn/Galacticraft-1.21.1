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

package dev.galacticraft.mod.world.dimension.mercury;

import dev.galacticraft.mod.world.biome.GCBiomes;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The 3:2 spin-orbit resonance briefly reverses the sun's apparent motion near sunrise and sunset. */
public final class MercurySun {
    public static final int NIGHT_CELSIUS = -20;
    public static final int COLD_TRAP_CELSIUS = -25;
    public static final int SEARING_CELSIUS = 250;
    public static final int LETHAL_CELSIUS = 380;

    static final double LOOP_CENTER = 0.02;
    static final double LOOP_HALF_WIDTH = 0.02;
    static final double LOOP_DEPTH = 0.03;

    private MercurySun() {
    }

    public static boolean isMercury(Level level) {
        return level.dimension() == GCDimensions.MERCURY;
    }

    /** Fraction of the sky turned since sunrise: 0.25 noon, 0.5 sunset. */
    public static double sunTurn(double dayFraction) {
        double p = frac(dayFraction);
        return frac(p + loop(p, LOOP_CENTER) + loop(p, 0.5 - LOOP_CENTER));
    }

    private static double loop(double p, double centre) {
        double d = p - centre;
        if (Math.abs(d) >= LOOP_HALF_WIDTH) return 0.0;
        return -LOOP_DEPTH * Math.sin(Math.PI * d / LOOP_HALF_WIDTH);
    }

    /** Vanilla's sky angle convention: 0 noon, 0.25 sunset, 0.75 sunrise. */
    public static float timeOfDay(double dayFraction) {
        return (float) frac(sunTurn(dayFraction) + 0.75);
    }

    public static double dayFraction(Level level, float partialTick) {
        long length = Math.max(1L, level.galacticraft$getCelestialBody().value().dayLength());
        return (Math.floorMod(level.getDayTime(), length) + partialTick) / (double) length;
    }

    /** Sine of the sun's elevation; negative at night. */
    public static double sunHeight(double dayFraction) {
        return Math.sin(sunTurn(dayFraction) * Math.PI * 2.0);
    }

    public static double sunHeight(Level level) {
        return sunHeight(dayFraction(level, 0.0F));
    }

    public static int sunlitCelsius(double height) {
        if (height <= 0.0) return NIGHT_CELSIUS;
        return (int) Math.round(20.0 + 410.0 * Math.pow(height, 1.8));
    }

    public static int shadedCelsius(double height) {
        if (height <= 0.0) return NIGHT_CELSIUS;
        return (int) Math.round(20.0 + 140.0 * Math.pow(height, 1.8));
    }

    public static int celsiusAt(Level level, BlockPos pos) {
        if (level.getBiome(pos).is(GCBiomes.Mercury.MERCURY_COLD_TRAP)) return COLD_TRAP_CELSIUS;
        double height = sunHeight(level);
        return level.canSeeSky(pos) ? sunlitCelsius(height) : shadedCelsius(height);
    }

    public static boolean isScorching(Level level, BlockPos pos) {
        return celsiusAt(level, pos) >= SEARING_CELSIUS;
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }
}

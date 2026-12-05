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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MercurySunTest {
    private static final int SAMPLES = 96000;

    private static int[] horizonCrossings(double from, double to) {
        int rises = 0, sets = 0;
        double previous = MercurySun.sunHeight(from);
        for (int i = (int) (from * SAMPLES) + 1; i <= (int) (to * SAMPLES); i++) {
            double h = MercurySun.sunHeight(i / (double) SAMPLES);
            if (previous <= 0.0 && h > 0.0) rises++;
            if (previous > 0.0 && h <= 0.0) sets++;
            previous = h;
        }
        return new int[]{rises, sets};
    }

    @Test
    void dawnRisesSinksAndRisesAgain() {
        int[] dawn = horizonCrossings(-0.01, 0.1);
        assertEquals(2, dawn[0], "rises at dawn");
        assertEquals(1, dawn[1], "false sets at dawn");
    }

    @Test
    void duskSetsPeeksBackAndSetsAgain() {
        int[] dusk = horizonCrossings(0.4, 0.55);
        assertEquals(2, dusk[1], "sets at dusk");
        assertEquals(1, dusk[0], "the sun peeks back once");
    }

    @Test
    void theFalseSunriseClimbsWellClearOfTheHorizon() {
        double peak = 0.0;
        for (int i = 0; i < SAMPLES / 50; i++) peak = Math.max(peak, MercurySun.sunHeight(i / (double) SAMPLES));
        // About 14 degrees.
        assertTrue(peak > 0.2 && peak < 0.35, "false sunrise peak " + peak);
    }

    @Test
    void noonIsOverheadAndMidnightIsBelow() {
        assertEquals(1.0, MercurySun.sunHeight(0.25), 1.0E-9);
        assertTrue(MercurySun.sunHeight(0.75) < -0.99);
    }

    @Test
    void theSkyAngleNeverJumps() {
        float previous = MercurySun.timeOfDay(0.0);
        for (int i = 1; i <= SAMPLES; i++) {
            float t = MercurySun.timeOfDay(i / (double) SAMPLES);
            float step = Math.abs(t - previous);
            step = Math.min(step, 1.0F - step);
            assertTrue(step < 0.002F, "sky angle jumped by " + step + " at sample " + i);
            previous = t;
        }
    }

    @Test
    void dawnAndDuskAreSafeAndNoonInTheOpenIsLethal() {
        assertTrue(MercurySun.sunlitCelsius(Math.sin(Math.toRadians(10))) < 60);
        assertTrue(MercurySun.sunlitCelsius(1.0) >= MercurySun.LETHAL_CELSIUS);
        assertTrue(MercurySun.sunlitCelsius(0.8) >= MercurySun.SEARING_CELSIUS);
        assertTrue(MercurySun.shadedCelsius(1.0) >= 60);
        assertTrue(MercurySun.shadedCelsius(1.0) < MercurySun.SEARING_CELSIUS);
        assertEquals(MercurySun.NIGHT_CELSIUS, MercurySun.sunlitCelsius(-0.5));
        assertTrue(MercurySun.NIGHT_CELSIUS > -30, "night must stay above the cold-damage threshold");
    }

    @Test
    void panelsOnlyHeatInStrongSunAndCutOutWithinAMinuteAtNoon() {
        assertEquals(0.0F, MercuryPanelHeat.heatingRate(MercurySun.sunlitCelsius(0.3)));
        float net = MercuryPanelHeat.heatingRate(MercurySun.sunlitCelsius(1.0)) - 0.0004F;
        int ticks = (int) Math.ceil(1.0F / net);
        assertTrue(ticks > 600 && ticks < 1800, "uncooled noon cut-out after " + ticks + " ticks");
    }
}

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
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SkyScaleTest {
    /** Mirrors the stock layout in GCSpaceflight. */
    private static final Map<String, Vec3> MAP = Map.of(
            "sol", new Vec3(-8000, 1024, 0),
            "earth", new Vec3(0, 1024, 0),
            "moon", new Vec3(0, 1024, 2400),
            "mars", new Vec3(626.7, 1024, 8626.7),
            "venus", new Vec3(-13256.6, 1024, 2451.2),
            "mercury", new Vec3(-6871.3, 1024, -3101.0),
            "asteroid", new Vec3(6289.4, 1024, -8250.0),
            "jupiter", new Vec3(11918.6, 1024, 11500.0));

    @Test
    void theSunHasItsRealSizeEverywhereBeforeTheDramaticFactor() {
        assertEquals(1.38, SkyScale.trueDiameterDegrees("mercury", "sol", MAP), 0.03);
        assertEquals(0.53, SkyScale.trueDiameterDegrees("earth", "sol", MAP), 0.01);
        assertEquals(0.35, SkyScale.trueDiameterDegrees("mars", "sol", MAP), 0.01);
        assertEquals(0.10, SkyScale.trueDiameterDegrees("jupiter", "sol", MAP), 0.01);
    }

    @Test
    void theSunIsDramaticButKeepsItsProportions() {
        double mercury = SkyScale.drawnDiameterDegrees("mercury", "sol", MAP);
        double moon = SkyScale.drawnDiameterDegrees("moon", "sol", MAP);
        double jupiter = SkyScale.drawnDiameterDegrees("jupiter", "sol", MAP);
        assertEquals(1.38 * SkyScale.DRAMATIC, mercury, 0.2);
        assertEquals(mercury / moon, 1.0 / 0.387, 0.1, "the Sun from Mercury is ~2.6x the Sun from the Moon");
        assertTrue(jupiter < moon / 4.0);
    }

    @Test
    void distantPlanetsArePointsNotGiants() {
        assertEquals(SkyScale.MIN_DIAMETER_DEGREES, SkyScale.drawnDiameterDegrees("mercury", "jupiter", MAP), 1.0E-9);
        assertEquals(SkyScale.MIN_DIAMETER_DEGREES, SkyScale.drawnDiameterDegrees("mars", "jupiter", MAP), 1.0E-9);
        assertEquals(SkyScale.MIN_DIAMETER_DEGREES, SkyScale.drawnDiameterDegrees("mercury", "earth", MAP), 1.0E-9);
    }

    @Test
    void earthFromTheMoonKeepsItsSizeAgainstTheSun() {
        assertEquals(1.9, SkyScale.trueDiameterDegrees("moon", "earth", MAP), 0.05);
        double earth = SkyScale.drawnDiameterDegrees("moon", "earth", MAP);
        double sun = SkyScale.drawnDiameterDegrees("moon", "sol", MAP);
        assertEquals(3.6, earth / sun, 0.2);
    }

    @Test
    void unknownBodiesFallBack() {
        assertTrue(Double.isNaN(SkyScale.drawnDiameterDegrees("mercury", "someaddon:planet", MAP)));
        assertEquals(10.0, SkyScale.renderRadius(100.0, 2.0 * Math.toDegrees(Math.atan(0.1))), 1.0E-9);
    }
}

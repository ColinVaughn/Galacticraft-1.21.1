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

package dev.galacticraft.mod.world.gen.mercury;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MercuryLandformsTest {
    private static final MercuryLandforms FIELD = MercuryLandforms.of(0x5EED_CA10L);

    private static List<MercuryLandforms.Site> craters(int cells) {
        List<MercuryLandforms.Site> out = new ArrayList<>();
        for (int x = -cells; x <= cells; x++) {
            for (int z = -cells; z <= cells; z++) {
                MercuryLandforms.Site site = FIELD.crater(x, z);
                if (site != null) out.add(site);
            }
        }
        return out;
    }

    @Test
    void sameSeedSameLandforms() {
        MercuryLandforms again = MercuryLandforms.of(0x5EED_CA10L);
        assertEquals(FIELD.caloris(2, -3), again.caloris(2, -3));
        assertEquals(FIELD.crater(4, 1), again.crater(4, 1));
    }

    @Test
    void coldTrapsAreDeepShadowedBowls() {
        List<MercuryLandforms.Site> sites = craters(10);
        assertTrue(sites.size() > 40, "only " + sites.size() + " cold traps in 441 cells");
        for (MercuryLandforms.Site site : sites) {
            MercuryLandforms.Column floor = FIELD.column((int) Math.floor(site.cx()), (int) Math.floor(site.cz()));
            assertEquals(MercuryLandforms.COLD_TRAP, floor.zone);
            assertEquals(1.0, floor.weight, 1.0E-9);
            assertTrue(floor.height < 40, "crater floor at " + floor.height);
            // Columns are reused from a cache, so read the floor before looking anywhere else.
            double floorY = floor.height;
            double rim = 0.0;
            for (int a = 0; a < 16; a++) {
                double angle = a * Math.PI / 8.0;
                MercuryLandforms.Column c = FIELD.column((int) Math.floor(site.cx() + Math.cos(angle) * site.radius()),
                        (int) Math.floor(site.cz() + Math.sin(angle) * site.radius()));
                rim = Math.max(rim, c.height);
            }
            assertTrue(rim - floorY > 60, "crater only " + (rim - floorY) + " deep");
        }
    }

    @Test
    void cratersKeepClearOfTheBasinsAndTheChaos() {
        for (MercuryLandforms.Site site : craters(10)) {
            assertTrue(FIELD.calorisAt(site.cx(), site.cz()).t(site.cx(), site.cz()) >= 1.5);
            assertTrue(FIELD.chaosAt(site.cx(), site.cz()).t(site.cx(), site.cz()) >= 1.3);
        }
    }

    @Test
    void calorisIsAFlatPlainRingedByMountains() {
        MercuryLandforms.Site basin = FIELD.caloris(0, 0);
        MercuryLandforms.Column center = FIELD.column((int) Math.floor(basin.cx()), (int) Math.floor(basin.cz()));
        assertEquals(MercuryLandforms.CALORIS, center.zone);
        assertEquals(basin.floorY(), center.height, 8.0);
        double highest = 0.0;
        for (int a = 0; a < 64; a++) {
            double angle = a * Math.PI / 32.0;
            MercuryLandforms.Column ring = FIELD.column((int) Math.floor(basin.cx() + Math.cos(angle) * basin.radius() * 0.94),
                    (int) Math.floor(basin.cz() + Math.sin(angle) * basin.radius() * 0.94));
            highest = Math.max(highest, ring.height);
        }
        assertTrue(highest > basin.floorY() + 40, "ring massifs only reach " + highest);
        MercuryLandforms.Column outside = FIELD.column((int) Math.floor(basin.cx() + basin.radius() * 1.3), (int) Math.floor(basin.cz()));
        assertEquals(0.0, outside.weight, 1.0E-9);
    }

    @Test
    void basinsStayInsideTheirCells() {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                MercuryLandforms.Site basin = FIELD.caloris(x, z);
                double reach = basin.radius() * 1.2;
                assertTrue(basin.cx() - reach >= x * (double) MercuryLandforms.CALORIS_CELL);
                assertTrue(basin.cx() + reach <= (x + 1) * (double) MercuryLandforms.CALORIS_CELL);
                assertEquals(basin, FIELD.calorisAt(basin.cx(), basin.cz()));
            }
        }
    }

    @Test
    void theChaosSitsBetweenBasins() {
        MercuryLandforms.Site chaos = FIELD.chaos(0, 0);
        MercuryLandforms.Column middle = FIELD.column((int) Math.floor(chaos.cx()), (int) Math.floor(chaos.cz()));
        assertEquals(MercuryLandforms.CHAOS, middle.zone);
        assertEquals(chaos, FIELD.chaosAt(chaos.cx(), chaos.cz()));
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                MercuryLandforms.Site basin = FIELD.caloris(dx, dz);
                assertTrue(basin.t(chaos.cx(), chaos.cz()) > 1.2, "chaos overlaps a basin");
            }
        }
    }
}

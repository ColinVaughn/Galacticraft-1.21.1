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

import dev.galacticraft.mod.content.entity.venus.LavaBombBallistics;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VolcanoFieldTest {
    private static List<VolcanoSite> sites(VolcanoField field, VolcanoKind kind, int cells) {
        List<VolcanoSite> out = new ArrayList<>();
        for (int x = -cells; x <= cells; x++) {
            for (int z = -cells; z <= cells; z++) {
                VolcanoSite site = field.site(kind, x, z);
                if (site != null) out.add(site);
            }
        }
        return out;
    }

    private static VolcanoSite firstShield(VolcanoField field) {
        List<VolcanoSite> shields = sites(field, VolcanoKind.SHIELD, 4);
        assertFalse(shields.isEmpty(), "a 9x9 block of shield cells should hold at least one giant");
        return shields.get(0);
    }

    @Test
    void theSameWorldSeedAlwaysGivesTheSameVolcanoes() {
        NormalNoise.NoiseParameters params = new NormalNoise.NoiseParameters(0, 1.0);
        VolcanoField a = VolcanoField.forNoise(NormalNoise.create(RandomSource.create(1234L), params));
        VolcanoField b = VolcanoField.forNoise(NormalNoise.create(RandomSource.create(1234L), params));
        VolcanoField c = VolcanoField.forNoise(NormalNoise.create(RandomSource.create(9999L), params));
        assertEquals(a.seed, b.seed);
        assertNotEquals(a.seed, c.seed);
        VolcanoSite sa = firstShield(a), sb = firstShield(b);
        assertEquals(sa.cx, sb.cx);
        assertEquals(sa.height(sa.cx + 60, sa.cz), sb.height(sb.cx + 60, sb.cz));
    }

    @Test
    void everySiteFitsInsideItsOwnGridCell() {
        VolcanoField field = VolcanoField.of(77L);
        for (VolcanoKind kind : VolcanoKind.values()) {
            for (VolcanoSite site : sites(field, kind, kind == VolcanoKind.CINDER ? 40 : 6)) {
                double minX = (double) site.cellX * kind.cell, minZ = (double) site.cellZ * kind.cell;
                assertTrue(site.cx - site.maxRadius() >= minX && site.cx + site.maxRadius() <= minX + kind.cell, site + " spills out of its cell in x");
                assertTrue(site.cz - site.maxRadius() >= minZ && site.cz + site.maxRadius() <= minZ + kind.cell, site + " spills out of its cell in z");
            }
        }
    }

    @Test
    void giantsAreHugeAndSitWellAboveTheLavaSea() {
        VolcanoField field = VolcanoField.of(5L);
        List<VolcanoSite> shields = sites(field, VolcanoKind.SHIELD, 4);
        assertTrue(shields.size() >= 20, "about 60% of 81 cells should host a giant, got " + shields.size());
        for (VolcanoSite site : shields) {
            assertTrue(site.radius * 2 >= 380, site + " is not giant");
            double rim = site.height(site.cx + site.rimR + 2, site.cz);
            assertTrue(rim > 180, site + " rim only reaches " + rim);
            assertTrue(site.lakeY > 150 && site.lakeY < rim, site + " lava lake at " + site.lakeY);
        }
    }

    @Test
    void groundIsContinuousAcrossTheWholeFootprint() {
        VolcanoField field = VolcanoField.of(11L);
        for (VolcanoSite site : sites(field, VolcanoKind.SHIELD, 2)) {
            for (int angle = 0; angle < 360; angle += 15) {
                double ux = Math.cos(Math.toRadians(angle)), uz = Math.sin(Math.toRadians(angle));
                double prev = Double.NaN;
                for (double r = 0; site.t(site.cx + ux * r, site.cz + uz * r) < 0.97; r += 1.0) {
                    double h = site.height(site.cx + ux * r, site.cz + uz * r);
                    assertFalse(Double.isNaN(h), site + " has a hole at r=" + r);
                    if (!Double.isNaN(prev)) {
                        assertTrue(Math.abs(h - prev) < 10.0, site + " jumps " + (h - prev) + " at r=" + r + " angle " + angle);
                    }
                    prev = h;
                }
            }
        }
    }

    @Test
    void cinderConesOnlyGrowOnTheirParentsFlank() {
        VolcanoField field = VolcanoField.of(3L);
        List<VolcanoSite> cones = sites(field, VolcanoKind.CINDER, 40);
        assertFalse(cones.isEmpty());
        for (VolcanoSite cone : cones) {
            assertNotNull(cone.parent);
            double t = cone.parent.t(cone.cx, cone.cz);
            assertTrue(t > 0.35 && t < 0.85, cone + " sits at t=" + t + " on " + cone.parent);
            double base = cone.parent.smoothSurface(cone.cx + cone.rimR + 1, cone.cz);
            assertTrue(cone.height(cone.cx + cone.rimR + 1, cone.cz) > base + 4, cone + " does not stand above its parent");
        }
    }

    @Test
    void lavaTubesRunUndergroundAndCanBeCarved() {
        VolcanoField field = VolcanoField.of(21L);
        int checked = 0;
        for (VolcanoSite site : sites(field, VolcanoKind.SHIELD, 3)) {
            for (LavaTube tube : site.tubes) {
                double r = (tube.rStart() + tube.rEnd()) * 0.5;
                double theta = tube.thetaAt(r);
                int x = (int) Math.floor(site.cx + Math.cos(theta) * r);
                int z = (int) Math.floor(site.cz + Math.sin(theta) * r);
                VolcanoColumn column = field.column(x, z);
                double floor = column.tubeFloor();
                if (Double.isNaN(floor)) continue;
                checked++;
                double surface = site.smoothSurface(x + 0.5, z + 0.5);
                assertTrue(floor + tube.halfHeight() * 2 < surface - 2, site + " tube roof breaks the surface");
                assertTrue(column.carve(floor + 1.5) < 0.0, "open space just above the tube floor");
                assertEquals(1.0, column.carve(surface + 20), 1.0E-9, "nothing carved in the sky");
            }
        }
        assertTrue(checked > 5, "expected to find tube midpoints, found " + checked);
    }

    @Test
    void siteIdsRoundTripForNegativeCells() {
        VolcanoField field = VolcanoField.of(8L);
        for (VolcanoSite site : sites(field, VolcanoKind.STRATO, 8)) {
            VolcanoSite again = field.siteById(site.id);
            assertNotNull(again);
            assertEquals(site.cellX, again.cellX);
            assertEquals(site.cellZ, again.cellZ);
            assertEquals(site.kind, again.kind);
        }
    }

    @Test
    void bombsLandWhereTheyAreAimed() {
        Vec3 vent = new Vec3(0.5, 210, 0.5);
        for (double distance : new double[]{10, 40, 80, 120}) {
            for (double drop : new double[]{0, 30, 90}) {
                Vec3 target = new Vec3(distance, vent.y - drop, 0.5);
                Vec3 v = LavaBombBallistics.solveLaunch(vent, target, Math.toRadians(60));
                double travelled = LavaBombBallistics.range(Math.hypot(v.x, v.z), v.y, vent.y, target.y);
                assertEquals(distance - 0.5, travelled, 1.5, "distance " + distance + " drop " + drop);
            }
        }
    }
}

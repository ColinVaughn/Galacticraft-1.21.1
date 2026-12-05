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

import dev.galacticraft.mod.world.gen.GCNoiseData;
import dev.galacticraft.mod.world.gen.volcano.VolcanoMath;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MercuryLandforms {
    public static final int NONE = 0, COLD_TRAP = 1, CALORIS = 2, CHAOS = 3;
    static final int CRATER_CELL = 768;
    static final int CALORIS_CELL = 3072;
    static final double CRATER_CHANCE = 0.55;

    private static final Map<Long, MercuryLandforms> FIELDS = new ConcurrentHashMap<>();

    private final long seed;
    private final ThreadLocal<Column[]> columnCache = ThreadLocal.withInitial(() -> {
        Column[] columns = new Column[256];
        for (int i = 0; i < columns.length; i++) columns[i] = new Column();
        return columns;
    });

    public static final class Column {
        int x, z;
        boolean valid;
        public double height;
        public double weight;
        public int zone;
        public int kind;
        @Nullable
        public Site site;
    }

    public record Site(int kind, int cellX, int cellZ, double cx, double cz, double radius, double floorY, double rimY, long seed) {
        public double t(double x, double z) {
            return Math.hypot(x - this.cx, z - this.cz) / this.radius;
        }
    }

    private MercuryLandforms(long seed) {
        this.seed = seed;
    }

    public static MercuryLandforms of(long seed) {
        return FIELDS.computeIfAbsent(seed, MercuryLandforms::new);
    }

    public static MercuryLandforms forNoise(NormalNoise noise) {
        long seed = Double.doubleToLongBits(noise.getValue(3.11, 0.0, -7.29));
        seed = VolcanoMath.mix64(seed ^ Double.doubleToLongBits(noise.getValue(-211.7, 5.0, 61.3)));
        return of(VolcanoMath.mix64(seed ^ 0x3E2C0F7L));
    }

    public static MercuryLandforms forLevel(ServerLevel level) {
        return forNoise(level.getChunkSource().randomState().getOrCreateNoise(GCNoiseData.MERCURY_LANDFORM_SEED));
    }

    @Nullable
    public Site crater(int cellX, int cellZ) {
        long h = VolcanoMath.hash(this.seed, cellX, cellZ, COLD_TRAP);
        if (unit(h) >= CRATER_CHANCE) return null;
        double radius = 42.0 + unit(h * 31) * 18.0;
        double margin = radius * 1.4 + 8.0;
        double cx = cellX * (double) CRATER_CELL + margin + unit(h * 7) * (CRATER_CELL - 2.0 * margin);
        double cz = cellZ * (double) CRATER_CELL + margin + unit(h * 13) * (CRATER_CELL - 2.0 * margin);
        double floor = 26.0 + unit(h * 17) * 8.0;
        if (calorisAt(cx, cz).t(cx, cz) < 1.5 || chaosAt(cx, cz).t(cx, cz) < 1.3) return null;
        return new Site(COLD_TRAP, cellX, cellZ, cx, cz, radius, floor, 112.0 + unit(h * 19) * 10.0, h);
    }

    public Site caloris(int cellX, int cellZ) {
        long h = VolcanoMath.hash(this.seed, cellX, cellZ, CALORIS);
        double radius = 300.0 + unit(h * 31) * 60.0;
        double margin = radius * 1.2 + 400.0;
        double cx = cellX * (double) CALORIS_CELL + margin + unit(h * 7) * (CALORIS_CELL - 2.0 * margin);
        double cz = cellZ * (double) CALORIS_CELL + margin + unit(h * 13) * (CALORIS_CELL - 2.0 * margin);
        return new Site(CALORIS, cellX, cellZ, cx, cz, radius, 58.0, 118.0, h);
    }

    /** At the Caloris cell corner, as far as possible from the four nearest basins. */
    public Site chaos(int cellX, int cellZ) {
        long h = VolcanoMath.hash(this.seed, cellX, cellZ, CHAOS);
        double radius = 230.0 + unit(h * 31) * 50.0;
        double cx = (cellX + 1.0) * CALORIS_CELL + (unit(h * 7) - 0.5) * 300.0;
        double cz = (cellZ + 1.0) * CALORIS_CELL + (unit(h * 13) - 0.5) * 300.0;
        return new Site(CHAOS, cellX, cellZ, cx, cz, radius, 64.0, 104.0, h);
    }

    public Site calorisAt(double x, double z) {
        return caloris(Math.floorDiv((int) Math.floor(x), CALORIS_CELL), Math.floorDiv((int) Math.floor(z), CALORIS_CELL));
    }

    public Site chaosAt(double x, double z) {
        return chaos(Math.floorDiv((int) Math.floor(x) - CALORIS_CELL / 2, CALORIS_CELL), Math.floorDiv((int) Math.floor(z) - CALORIS_CELL / 2, CALORIS_CELL));
    }

    public Column column(int x, int z) {
        Column column = this.columnCache.get()[((x & 15) << 4) | (z & 15)];
        if (column.valid && column.x == x && column.z == z) return column;
        column.x = x;
        column.z = z;
        column.height = 0.0;
        column.weight = 0.0;
        column.zone = NONE;
        column.kind = NONE;
        column.site = null;
        fill(column, x + 0.5, z + 0.5);
        column.valid = true;
        return column;
    }

    private void fill(Column column, double x, double z) {
        Site basin = calorisAt(x, z);
        if (basin.t(x, z) < 1.2) {
            shapeCaloris(column, basin, x, z);
            if (column.weight > 0.0) return;
        }
        Site chaos = chaosAt(x, z);
        if (chaos.t(x, z) < 1.0) {
            shapeChaos(column, chaos, x, z);
            if (column.weight > 0.0) return;
        }
        Site crater = crater(Math.floorDiv((int) Math.floor(x), CRATER_CELL), Math.floorDiv((int) Math.floor(z), CRATER_CELL));
        if (crater != null && crater.t(x, z) < 1.4) shapeCrater(column, crater, x, z);
    }

    private void shapeCrater(Column column, Site site, double x, double z) {
        double angle = Math.atan2(z - site.cz(), x - site.cx());
        double wobble = 1.0 + 0.08 * VolcanoMath.valueNoise(site.seed(), Math.cos(angle) * 2.2 + 9.0, Math.sin(angle) * 2.2 + 9.0);
        double t = site.t(x, z) / wobble;
        double height;
        if (t < 1.0) {
            double wall = VolcanoMath.smoothstep(0.32, 1.0, t);
            height = site.floorY() + (site.rimY() - site.floorY()) * Math.pow(wall, 1.4);
        } else {
            height = site.rimY() - 46.0 * Math.min(1.0, (t - 1.0) / 0.4);
        }
        column.height = height;
        column.weight = t < 1.0 ? 1.0 : VolcanoMath.smoothstep(1.4, 1.0, t);
        column.kind = COLD_TRAP;
        column.site = site;
        if (t < 0.62) column.zone = COLD_TRAP;
    }

    private void shapeCaloris(Column column, Site site, double x, double z) {
        double t = site.t(x, z);
        double angle = Math.atan2(z - site.cz(), x - site.cx());
        long s = site.seed();
        double plain = site.floorY() + 2.5 * VolcanoMath.valueNoise(s ^ 0x51L, x / 40.0, z / 40.0);
        double wrinkle = 1.0 - Math.abs(VolcanoMath.valueNoise(s ^ 0x77L, x / 90.0, z / 90.0));
        plain += 5.0 * Math.pow(VolcanoMath.smoothstep(0.86, 1.0, wrinkle), 2.0);
        double massifs = 0.45 + 0.55 * VolcanoMath.clamp01(0.5 + 0.8 * VolcanoMath.valueNoise(s ^ 0x9AL, Math.cos(angle) * 9.0 + 40.0, Math.sin(angle) * 9.0 + 40.0));
        double outer = Math.max(0.0, 1.0 - Math.abs(t - 0.94) / 0.08) * massifs;
        double inner = Math.max(0.0, 1.0 - Math.abs(t - 0.62) / 0.05) * (0.3 + 0.7 * massifs);
        double ring = (site.rimY() - site.floorY()) * Math.pow(outer, 1.2) + 18.0 * inner;
        column.height = plain + ring;
        column.weight = t < 1.0 ? 1.0 : VolcanoMath.smoothstep(1.2, 1.0, t);
        column.kind = CALORIS;
        column.site = site;
        if (t < 0.88) column.zone = CALORIS;
    }

    private void shapeChaos(Column column, Site site, double x, double z) {
        double t = site.t(x, z);
        long s = site.seed();
        double knobs = 1.0 - Math.abs(VolcanoMath.valueNoise(s ^ 0x13L, x / 26.0, z / 26.0));
        double blocks = VolcanoMath.valueNoise(s ^ 0x29L, x / 11.0, z / 11.0);
        double lineation = Math.abs(VolcanoMath.valueNoise(s ^ 0x41L, (x + z) / 60.0, (x - z) / 14.0));
        double height = site.floorY() + 34.0 * Math.pow(knobs, 1.6) + 7.0 * blocks - 10.0 * Math.pow(1.0 - lineation, 4.0);
        column.height = height;
        column.weight = VolcanoMath.smoothstep(1.0, 0.75, t);
        column.kind = CHAOS;
        column.site = site;
        if (t < 0.85) column.zone = CHAOS;
    }

    private static double unit(long h) {
        return (VolcanoMath.mix64(h) >>> 11) * 0x1.0p-53;
    }
}

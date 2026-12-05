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

import dev.galacticraft.mod.world.gen.GCNoiseData;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sites live on three jittered grids (see {@link VolcanoKind}); each site fits inside its own cell, so a column
 * only ever needs its own cell of each grid. The seed comes from the world-seeded
 * {@code galacticraft:venus/volcano_seed} noise, which the density function, the decoration features, the outpost
 * placement and the eruption manager can all reach.
 */
public final class VolcanoField {
    public static final int CALDERA_ZONE = 2;
    public static final int FLANK_ZONE = 1;
    public static final int NO_ZONE = 0;

    private static final Map<Long, VolcanoField> FIELDS = new ConcurrentHashMap<>();

    public final long seed;
    private final ThreadLocal<Long2ObjectOpenHashMap<Object>> siteCache = ThreadLocal.withInitial(Long2ObjectOpenHashMap::new);
    private final ThreadLocal<VolcanoColumn[]> columnCache = ThreadLocal.withInitial(() -> {
        VolcanoColumn[] columns = new VolcanoColumn[256];
        for (int i = 0; i < columns.length; i++) columns[i] = new VolcanoColumn();
        return columns;
    });

    private VolcanoField(long seed) {
        this.seed = seed;
    }

    public static VolcanoField of(long seed) {
        return FIELDS.computeIfAbsent(seed, VolcanoField::new);
    }

    /** Folds a world-seeded noise into a stable seed (the noise itself is the only seeded thing a density function sees). */
    public static VolcanoField forNoise(NormalNoise noise) {
        long seed = Double.doubleToLongBits(noise.getValue(1.37, 0.0, 2.71));
        seed = VolcanoMath.mix64(seed ^ Double.doubleToLongBits(noise.getValue(-51.3, 7.0, 33.9)));
        seed = VolcanoMath.mix64(seed ^ Double.doubleToLongBits(noise.getValue(911.1, -3.0, -402.6)));
        return of(seed);
    }

    public static VolcanoField forLevel(ServerLevel level) {
        return forNoise(level.getChunkSource().randomState().getOrCreateNoise(GCNoiseData.VENUS_VOLCANO_SEED));
    }

    @Nullable
    public VolcanoSite site(VolcanoKind kind, int cellX, int cellZ) {
        Long2ObjectOpenHashMap<Object> cache = this.siteCache.get();
        long key = VolcanoSite.packId(kind, cellX, cellZ);
        Object cached = cache.get(key);
        if (cached != null) return cached == Boolean.FALSE ? null : (VolcanoSite) cached;
        if (cache.size() > 4096) cache.clear();
        VolcanoSite site = createSite(kind, cellX, cellZ);
        cache.put(key, site == null ? Boolean.FALSE : site);
        return site;
    }

    @Nullable
    public VolcanoSite siteById(long id) {
        VolcanoKind kind = VolcanoKind.byId((int) (id >>> 56));
        int cellX = (int) ((id >> 28) & 0xFFFFFFFL) << 4 >> 4;
        int cellZ = (int) (id & 0xFFFFFFFL) << 4 >> 4;
        return site(kind, cellX, cellZ);
    }

    @Nullable
    public VolcanoSite siteAt(VolcanoKind kind, double x, double z) {
        return site(kind, Math.floorDiv((int) Math.floor(x), kind.cell), Math.floorDiv((int) Math.floor(z), kind.cell));
    }

    @Nullable
    private VolcanoSite createSite(VolcanoKind kind, int cellX, int cellZ) {
        SplittableRandom r = new SplittableRandom(VolcanoMath.hash(this.seed, kind.ordinal(), cellX, cellZ));
        double margin = switch (kind) {
            case SHIELD -> 300;
            case STRATO -> 125;
            default -> 30;
        };
        double span = kind.cell - 2 * margin;
        double cx = (double) cellX * kind.cell + margin + r.nextDouble() * span;
        double cz = (double) cellZ * kind.cell + margin + r.nextDouble() * span;
        double roll = r.nextDouble();
        switch (kind) {
            case SHIELD -> {
                if (roll >= kind.chance) return null;
                return new VolcanoSite(kind, cellX, cellZ, this.seed, null, cx, cz);
            }
            case STRATO -> {
                if (roll >= kind.chance) return null;
                // Keep stratovolcanoes off giant shields so the two never fight over one summit.
                VolcanoSite shield = siteAt(VolcanoKind.SHIELD, cx, cz);
                if (shield != null && shield.t(cx, cz) < 1.35) return null;
                return new VolcanoSite(kind, cellX, cellZ, this.seed, null, cx, cz);
            }
            default -> {
                return createCinderSite(kind, cellX, cellZ, cx, cz, roll);
            }
        }
    }

    @Nullable
    private VolcanoSite createCinderSite(VolcanoKind kind, int cellX, int cellZ, double cx, double cz, double roll) {
        VolcanoSite parent = siteAt(VolcanoKind.SHIELD, cx, cz);
        double chance = 0.0;
        if (parent != null) {
            double t = parent.t(cx, cz);
            if (t > 0.35 && t < 0.85) chance = 0.75;
        } else {
            parent = siteAt(VolcanoKind.STRATO, cx, cz);
            if (parent != null) {
                double t = parent.t(cx, cz);
                if (t > 0.5 && t < 0.85) chance = 0.4;
            }
        }
        if (parent == null || roll >= chance) return null;
        return new VolcanoSite(kind, cellX, cellZ, this.seed, parent, cx, cz);
    }

    public List<VolcanoSite> eruptiveSitesNear(double x, double z, double range) {
        List<VolcanoSite> out = new ArrayList<>();
        for (VolcanoKind kind : new VolcanoKind[]{VolcanoKind.SHIELD, VolcanoKind.STRATO}) {
            int minX = Math.floorDiv((int) Math.floor(x - range), kind.cell);
            int maxX = Math.floorDiv((int) Math.floor(x + range), kind.cell);
            int minZ = Math.floorDiv((int) Math.floor(z - range), kind.cell);
            int maxZ = Math.floorDiv((int) Math.floor(z + range), kind.cell);
            for (int cx = minX; cx <= maxX; cx++) {
                for (int cz = minZ; cz <= maxZ; cz++) {
                    VolcanoSite site = site(kind, cx, cz);
                    if (site == null) continue;
                    double dx = site.cx - x, dz = site.cz - z;
                    double reach = range + site.maxRadius();
                    if (dx * dx + dz * dz <= reach * reach) out.add(site);
                }
            }
        }
        return out;
    }

    public List<VolcanoSite> sitesTouching(int minX, int minZ, int maxX, int maxZ) {
        List<VolcanoSite> out = new ArrayList<>();
        for (VolcanoKind kind : VolcanoKind.values()) {
            for (int cx = Math.floorDiv(minX, kind.cell); cx <= Math.floorDiv(maxX, kind.cell); cx++) {
                for (int cz = Math.floorDiv(minZ, kind.cell); cz <= Math.floorDiv(maxZ, kind.cell); cz++) {
                    VolcanoSite site = site(kind, cx, cz);
                    if (site == null) continue;
                    double m = site.maxRadius();
                    if (site.cx + m < minX || site.cx - m > maxX || site.cz + m < minZ || site.cz - m > maxZ) continue;
                    out.add(site);
                }
            }
        }
        return out;
    }

    /** Reuses a per-thread cache slot: the result is only valid until the next call on this thread. */
    public VolcanoColumn column(int x, int z) {
        VolcanoColumn column = this.columnCache.get()[((x & 15) << 4) | (z & 15)];
        if (column.valid && column.x == x && column.z == z) return column;
        column.reset(x, z);
        fill(column, x, z);
        column.valid = true;
        return column;
    }

    private void fill(VolcanoColumn column, int x, int z) {
        double px = x + 0.5, pz = z + 0.5;
        VolcanoSite best = null;
        double bestH = Double.NaN;
        for (VolcanoKind kind : VolcanoKind.values()) {
            VolcanoSite site = siteAt(kind, px, pz);
            if (site == null || !site.mayContain(px, pz)) continue;
            double h = site.height(px, pz);
            if (Double.isNaN(h)) continue;
            if (Double.isNaN(bestH) || h > bestH) {
                bestH = h;
                best = site;
            }
            if (kind != VolcanoKind.CINDER) addTubes(column, site, px, pz);
        }
        column.height = bestH;
        column.site = best;
        if (best != null) {
            boolean caldera = best.kind != VolcanoKind.CINDER && best.inCrater(px, pz) || best.kind != VolcanoKind.CINDER
                    && Math.hypot(px - best.cx, pz - best.cz) < best.rimR * 1.15;
            column.zone = caldera ? CALDERA_ZONE : (best.t(px, pz) < 0.92 ? FLANK_ZONE : NO_ZONE);
        }
    }

    private static void addTubes(VolcanoColumn column, VolcanoSite site, double px, double pz) {
        if (site.tubes.length == 0) return;
        double dx = px - site.cx, dz = pz - site.cz;
        double r = Math.sqrt(dx * dx + dz * dz);
        double theta = Math.atan2(dz, dx);
        for (LavaTube tube : site.tubes) {
            if (r < tube.rStart() - 8 || r > tube.rEnd() + 8) continue;
            double rc = Math.max(tube.rStart(), Math.min(tube.rEnd(), r));
            double lateral = rc * VolcanoMath.wrapAngle(theta - tube.thetaAt(rc));
            double along = r - rc;
            double dist = Math.sqrt(lateral * lateral + along * along);
            if (dist <= tube.halfWidth() + 1.0) {
                double cxT = site.cx + Math.cos(tube.thetaAt(rc)) * rc;
                double czT = site.cz + Math.sin(tube.thetaAt(rc)) * rc;
                double surface = site.smoothSurface(cxT, czT);
                if (!Double.isNaN(surface)) {
                    double centerY = surface - tube.depthAt(rc);
                    if (centerY > 64) column.addTube(dist, centerY, tube.halfWidth(), tube.halfHeight());
                }
            }
            for (double rs : tube.skylights()) {
                double sx = site.cx + Math.cos(tube.thetaAt(rs)) * rs;
                double sz = site.cz + Math.sin(tube.thetaAt(rs)) * rs;
                double d = Math.hypot(px - sx, pz - sz);
                if (d <= tube.skylightRadius() + 0.5) {
                    double surface = site.smoothSurface(sx, sz);
                    if (Double.isNaN(surface)) continue;
                    double bottom = surface - tube.depthAt(rs);
                    column.addSkylight(d, bottom, surface + 8, tube.skylightRadius());
                }
            }
        }
    }
}

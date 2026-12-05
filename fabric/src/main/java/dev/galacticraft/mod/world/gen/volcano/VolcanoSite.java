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

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.SplittableRandom;

/**
 * Every value derives from the world seed and the volcano's grid cell, so terrain, decoration, structures and the
 * eruption manager agree without sharing state. Heights are absolute block Y; {@link Double#NaN} means outside.
 */
public final class VolcanoSite {
    public final VolcanoKind kind;
    public final long id;
    public final int cellX;
    public final int cellZ;
    public final double cx;
    public final double cz;
    public final double radius;
    public final double rimR;
    public final double floorY;
    public final double lakeY;
    public final LavaTube[] tubes;
    public final int[] channels;
    @Nullable
    public final VolcanoSite parent;
    public final double outpostX;
    public final double outpostZ;
    private final double benchRel;

    private final double baseY;
    private final double amp;
    private final double wallW;
    private final double lipH;
    private final double floorRel;
    private final int gullies;
    private final double gullyPhase;
    private final double gullyWobble;
    private final double gullyFreq;
    private final double gullyWobblePhase;
    private final double gullyDepth;
    private final double ridgeHeight;
    private final double fa1, fa2, fa3, fp1, fp2, fp3;
    private final long microSeed;

    VolcanoSite(VolcanoKind kind, int cellX, int cellZ, long seed, @Nullable VolcanoSite parent, double cx, double cz) {
        this.kind = kind;
        this.cellX = cellX;
        this.cellZ = cellZ;
        this.id = packId(kind, cellX, cellZ);
        this.parent = parent;
        this.cx = cx;
        this.cz = cz;
        SplittableRandom r = new SplittableRandom(VolcanoMath.hash(seed, kind.ordinal() + 101, cellX, cellZ) ^ 0x7A11L);
        this.microSeed = r.nextLong();

        double depth;
        switch (kind) {
            case SHIELD -> {
                this.radius = range(r, 190, 250);
                this.baseY = 62; // just above the lava sea
                this.amp = range(r, 190, 225) - this.baseY;
                this.rimR = this.radius * range(r, 0.13, 0.17);
                depth = range(r, 20, 32);
                this.wallW = Math.max(6, this.rimR * 0.3);
                this.lipH = 3;
                this.gullies = 14 + r.nextInt(9);
                this.gullyDepth = range(r, 4, 7);
                this.ridgeHeight = 1.5;
                this.gullyWobble = range(r, 0.05, 0.1);
                this.gullyFreq = range(r, 0.012, 0.025);
            }
            case STRATO -> {
                this.radius = range(r, 75, 105);
                this.baseY = 60;
                this.amp = range(r, 150, 185) - this.baseY;
                this.rimR = range(r, 9, 14);
                depth = range(r, 12, 18);
                this.wallW = Math.max(4, this.rimR * 0.45);
                this.lipH = 3;
                this.gullies = 10 + r.nextInt(7);
                this.gullyDepth = range(r, 5, 8);
                this.ridgeHeight = 2;
                this.gullyWobble = range(r, 0.08, 0.16);
                this.gullyFreq = range(r, 0.03, 0.05);
            }
            default -> {
                this.radius = range(r, 14, 22);
                this.baseY = 0; // cinder cones sit on their parent's flank
                this.amp = range(r, 12, 20);
                this.rimR = this.radius * 0.35;
                depth = range(r, 5, 7);
                this.wallW = Math.max(2, this.rimR * 0.5);
                this.lipH = 1.5;
                this.gullies = 0;
                this.gullyDepth = 0;
                this.ridgeHeight = 0;
                this.gullyWobble = 0;
                this.gullyFreq = 0;
            }
        }
        this.gullyPhase = r.nextDouble() * Math.PI * 2.0;
        this.gullyWobblePhase = r.nextDouble() * Math.PI * 2.0;
        double wobble = kind == VolcanoKind.CINDER ? 0.06 : 0.07;
        this.fa1 = wobble * range(r, 0.5, 1.0);
        this.fa2 = wobble * range(r, 0.3, 0.8);
        this.fa3 = wobble * range(r, 0.2, 0.5);
        this.fp1 = r.nextDouble() * Math.PI * 2.0;
        this.fp2 = r.nextDouble() * Math.PI * 2.0;
        this.fp3 = r.nextDouble() * Math.PI * 2.0;

        double rimRel = this.amp * profile(this.rimR / this.radius) + this.lipH;
        this.floorRel = rimRel - depth;
        double base = parent == null ? this.baseY : parent.smoothSurface(cx, cz);
        this.floorY = base + this.floorRel;

        if (kind == VolcanoKind.SHIELD && (VolcanoMath.mix64(this.id ^ 0x0F7905L) & 1L) == 0L) {
            double angle = (VolcanoMath.mix64(this.id ^ 0xA11E) >>> 11) * 0x1.0p-53 * Math.PI * 2.0;
            double benchR = this.rimR + this.wallW + 20.0;
            this.outpostX = cx + Math.cos(angle) * benchR;
            this.outpostZ = cz + Math.sin(angle) * benchR;
            this.benchRel = this.amp * profile(benchR / effectiveRadius(angle));
        } else {
            this.outpostX = Double.NaN;
            this.outpostZ = Double.NaN;
            this.benchRel = 0.0;
        }
        this.lakeY = switch (kind) {
            case SHIELD -> this.floorY + 3;
            case STRATO -> this.floorY + 1;
            default -> Double.NaN;
        };

        int channelCount = switch (kind) {
            case SHIELD -> 3;
            case STRATO -> 2;
            default -> 0;
        };
        this.channels = new int[channelCount];
        for (int i = 0; i < channelCount; i++) {
            this.channels[i] = Math.floorMod(Math.round((float) (i * this.gullies) / channelCount) + r.nextInt(2), this.gullies);
        }

        int tubeCount = switch (kind) {
            case SHIELD -> 2 + r.nextInt(3);
            case STRATO -> 1 + r.nextInt(2);
            default -> 0;
        };
        this.tubes = new LavaTube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            // Under ridges (halfway between gullies) so gullies do not slice the tubes open.
            int slot = Math.floorMod((int) ((i + 0.5) * this.gullies / tubeCount) + r.nextInt(2), Math.max(1, this.gullies));
            double ridgeTheta = (2.0 * slot + 1.0) * Math.PI / Math.max(1, this.gullies) - this.gullyPhase;
            double rStart = this.rimR + this.wallW + 8;
            double rEnd = this.radius * range(r, 0.72, 0.85);
            int skylightCount = 1 + r.nextInt(3);
            double[] skylights = new double[skylightCount];
            for (int s = 0; s < skylightCount; s++) {
                skylights[s] = rStart + 20 + r.nextDouble() * Math.max(1, rEnd - rStart - 50);
            }
            this.tubes[i] = new LavaTube(ridgeTheta, range(r, 0.03, 0.07), range(r, 0.02, 0.04), r.nextDouble() * Math.PI * 2.0,
                    rStart, rEnd, range(r, 8, 12), range(r, 3.2, 4.2), range(r, 2.6, 3.2), skylights, range(r, 2.0, 2.8));
        }
    }

    public static long packId(VolcanoKind kind, int cellX, int cellZ) {
        return ((long) kind.ordinal() << 56) | (((long) cellX & 0xFFFFFFFL) << 28) | ((long) cellZ & 0xFFFFFFFL);
    }

    private static double range(SplittableRandom r, double min, double max) {
        return min + r.nextDouble() * (max - min);
    }

    private double profile(double t) {
        if (t >= 1.0) return 0.0;
        if (t <= 0.0) return 1.0;
        return switch (this.kind) {
            case SHIELD -> 0.5 * (1.0 + Math.cos(Math.PI * t));
            case STRATO -> Math.pow(1.0 - t, 1.5);
            default -> Math.pow(1.0 - t, 1.1);
        };
    }

    private double effectiveRadius(double theta) {
        return this.radius * (1.0 + this.fa1 * Math.sin(2 * theta + this.fp1)
                + this.fa2 * Math.sin(3 * theta + this.fp2) + this.fa3 * Math.sin(5 * theta + this.fp3));
    }

    public double maxRadius() {
        return this.radius * (1.0 + this.fa1 + this.fa2 + this.fa3);
    }

    public boolean mayContain(double x, double z) {
        double m = maxRadius();
        return Math.abs(x - this.cx) <= m && Math.abs(z - this.cz) <= m;
    }

    /** Radius fraction; {@code >= 1} is outside the footprint. */
    public double t(double x, double z) {
        double dx = x - this.cx, dz = z - this.cz;
        return Math.sqrt(dx * dx + dz * dz) / effectiveRadius(Math.atan2(dz, dx));
    }

    public double smoothSurface(double x, double z) {
        double t = t(x, z);
        if (t >= 1.0) return Double.NaN;
        double base = this.parent == null ? this.baseY : this.parent.smoothSurface(x, z);
        return base + this.amp * profile(t);
    }

    public double height(double x, double z) {
        double dx = x - this.cx, dz = z - this.cz;
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > maxRadius()) return Double.NaN;
        double theta = Math.atan2(dz, dx);
        double reff = effectiveRadius(theta);
        double t = r / reff;
        if (t >= 1.0) return Double.NaN;
        double base = this.parent == null ? this.baseY : this.parent.smoothSurface(x, z);
        if (Double.isNaN(base)) return Double.NaN;

        double h;
        if (r < this.rimR) {
            double rimRel = this.amp * profile(this.rimR / reff) + this.lipH;
            double u = VolcanoMath.clamp01((r - (this.rimR - this.wallW)) / this.wallW);
            h = this.floorRel + (rimRel - this.floorRel) * Math.pow(u, 1.6);
            if (u <= 0.0) h += 0.8 * VolcanoMath.valueNoise(this.microSeed, x / 7.0, z / 7.0);
        } else {
            double e = (r - this.rimR) / this.wallW;
            h = this.amp * profile(t) + this.lipH * Math.exp(-e * e);
            if (this.gullies > 0) {
                h += gullyRelief(r, t, theta);
            }
            double flank = VolcanoMath.smoothstep(0.0, 1.5, e) * (1.0 - VolcanoMath.smoothstep(0.85, 1.0, t));
            h += flank * (1.3 * VolcanoMath.valueNoise(this.microSeed, x / 13.0, z / 13.0)
                    + 0.5 * VolcanoMath.valueNoise(this.microSeed + 1, x / 5.5, z / 5.5));
        }
        if (!Double.isNaN(this.outpostX)) {
            double d = Math.hypot(x - this.outpostX, z - this.outpostZ);
            if (d < 24.0) {
                double w = VolcanoMath.smoothstep(24.0, 14.0, d);
                h = h * (1.0 - w) + this.benchRel * w;
            }
        }
        return base + h;
    }

    private double flankWeight(double t) {
        double tStart = this.rimR / this.radius + 0.06;
        return VolcanoMath.smoothstep(tStart, tStart + 0.08, t) * (1.0 - VolcanoMath.smoothstep(0.9, 1.0, t));
    }

    private double gullyPhaseAt(double r, double theta) {
        return theta + this.gullyPhase + this.gullyWobble * Math.sin(r * this.gullyFreq + this.gullyWobblePhase);
    }

    private double gullyRelief(double r, double t, double theta) {
        double w = flankWeight(t);
        if (w <= 0.0) return 0.0;
        double g = Math.abs(Math.sin(this.gullies * gullyPhaseAt(r, theta) * 0.5));
        double cut = 1.0 - VolcanoMath.smoothstep(0.0, 0.2, g);
        double ridge = VolcanoMath.smoothstep(0.55, 1.0, g);
        return w * (-this.gullyDepth * cut + this.ridgeHeight * ridge);
    }

    public double gullyness(double x, double z) {
        if (this.gullies == 0) return 0.0;
        double dx = x - this.cx, dz = z - this.cz;
        double r = Math.sqrt(dx * dx + dz * dz);
        double theta = Math.atan2(dz, dx);
        double t = r / effectiveRadius(theta);
        if (t >= 1.0 || r < this.rimR) return 0.0;
        double g = Math.abs(Math.sin(this.gullies * gullyPhaseAt(r, theta) * 0.5));
        return flankWeight(t) * (1.0 - VolcanoMath.smoothstep(0.0, 0.12, g));
    }

    /** Meaningless off the flank. */
    public int gullyIndexAt(double x, double z) {
        if (this.gullies == 0) return -1;
        double dx = x - this.cx, dz = z - this.cz;
        double r = Math.sqrt(dx * dx + dz * dz);
        double phase = gullyPhaseAt(r, Math.atan2(dz, dx));
        return Math.floorMod((int) Math.round(phase * this.gullies / (2.0 * Math.PI)), this.gullies);
    }

    public boolean isChannelGully(double x, double z) {
        int gully = gullyIndexAt(x, z);
        for (int channel : this.channels) {
            if (channel == gully) return true;
        }
        return false;
    }

    public double ridgeness(double x, double z) {
        if (this.gullies == 0) return 0.0;
        double dx = x - this.cx, dz = z - this.cz;
        double r = Math.sqrt(dx * dx + dz * dz);
        double theta = Math.atan2(dz, dx);
        double t = r / effectiveRadius(theta);
        if (t >= 1.0 || r < this.rimR) return 0.0;
        double g = Math.abs(Math.sin(this.gullies * gullyPhaseAt(r, theta) * 0.5));
        return flankWeight(t) * VolcanoMath.smoothstep(0.8, 1.0, g);
    }

    public boolean inCrater(double x, double z) {
        double dx = x - this.cx, dz = z - this.cz;
        return dx * dx + dz * dz < this.rimR * this.rimR;
    }

    public int gullyCount() {
        return this.gullies;
    }

    public double[] gullyPoint(int gully, double r) {
        double target = 2.0 * Math.PI * gully / this.gullies - this.gullyPhase;
        double theta = target - this.gullyWobble * Math.sin(r * this.gullyFreq + this.gullyWobblePhase);
        return new double[]{this.cx + Math.cos(theta) * r, this.cz + Math.sin(theta) * r};
    }

    public double channelStartRadius() {
        return this.rimR + this.wallW * 0.5 + 1;
    }

    public double channelEndRadius() {
        return this.radius * 0.9;
    }

    public BlockPos ventPos() {
        int y = switch (this.kind) {
            case SHIELD -> (int) Math.floor(this.lakeY) + 3;
            case STRATO -> (int) Math.floor(this.floorY) + 1;
            default -> (int) Math.floor(this.floorY);
        };
        return BlockPos.containing(this.cx, y, this.cz);
    }

    public double bombRange() {
        return switch (this.kind) {
            case SHIELD -> 120;
            case STRATO -> 80;
            default -> 0;
        };
    }

    @Override
    public String toString() {
        return this.kind + "@" + (int) this.cx + "," + (int) this.cz + " r=" + (int) this.radius;
    }
}

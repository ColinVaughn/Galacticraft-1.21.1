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

import org.jetbrains.annotations.Nullable;

public final class VolcanoColumn {
    private static final int MAX = 4;

    int x;
    int z;
    boolean valid;
    public double height = Double.NaN;
    @Nullable
    public VolcanoSite site;
    public int zone;

    int tubes;
    final double[] tubeDist = new double[MAX];
    final double[] tubeY = new double[MAX];
    final double[] tubeHalfWidth = new double[MAX];
    final double[] tubeHalfHeight = new double[MAX];

    int skylights;
    final double[] skyDist = new double[MAX];
    final double[] skyBottom = new double[MAX];
    final double[] skyTop = new double[MAX];
    final double[] skyRadius = new double[MAX];

    void reset(int x, int z) {
        this.x = x;
        this.z = z;
        this.valid = false;
        this.height = Double.NaN;
        this.site = null;
        this.zone = VolcanoField.NO_ZONE;
        this.tubes = 0;
        this.skylights = 0;
    }

    void addTube(double dist, double y, double halfWidth, double halfHeight) {
        if (this.tubes >= MAX) return;
        this.tubeDist[this.tubes] = dist;
        this.tubeY[this.tubes] = y;
        this.tubeHalfWidth[this.tubes] = halfWidth;
        this.tubeHalfHeight[this.tubes] = halfHeight;
        this.tubes++;
    }

    void addSkylight(double dist, double bottom, double top, double radius) {
        if (this.skylights >= MAX) return;
        this.skyDist[this.skylights] = dist;
        this.skyBottom[this.skylights] = bottom;
        this.skyTop[this.skylights] = top;
        this.skyRadius[this.skylights] = radius;
        this.skylights++;
    }

    public boolean hasVolcano() {
        return this.site != null;
    }

    public boolean hasCavities() {
        return this.tubes > 0 || this.skylights > 0;
    }

    /** Negative inside a lava tube or skylight shaft; tubes get a flat floor 0.55 half-heights below center. */
    public double carve(double y) {
        double best = 1.0;
        for (int i = 0; i < this.tubes; i++) {
            double dy = y - this.tubeY[i];
            if (dy < -this.tubeHalfHeight[i] * 0.55) continue;
            double a = this.tubeDist[i] / this.tubeHalfWidth[i];
            double b = dy / this.tubeHalfHeight[i];
            best = Math.min(best, (Math.sqrt(a * a + b * b) - 1.0) * 2.0);
        }
        for (int i = 0; i < this.skylights; i++) {
            if (y < this.skyBottom[i] || y > this.skyTop[i]) continue;
            best = Math.min(best, (this.skyDist[i] / this.skyRadius[i] - 1.0) * 2.0);
        }
        return Math.max(-1.0, best);
    }

    public boolean inTube(double y) {
        return carve(y) < 0.0;
    }

    public double tubeFloor() {
        if (this.tubes == 0) return Double.NaN;
        return this.tubeY[0] - this.tubeHalfHeight[0] * 0.55;
    }

    public double tubeLateral() {
        return this.tubes == 0 ? Double.NaN : this.tubeDist[0];
    }
}

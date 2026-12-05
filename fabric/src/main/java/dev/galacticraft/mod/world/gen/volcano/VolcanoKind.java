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

public enum VolcanoKind {
    SHIELD(1536, 0.6, true),
    STRATO(640, 0.5, true),
    CINDER(192, 0.0, false);

    /** Grid cell size in blocks; every site fits entirely inside its own cell. */
    public final int cell;
    /** Chance that a cell holds a site; cinder cones ignore it for a flank-based rule. */
    public final double chance;
    public final boolean erupts;

    VolcanoKind(int cell, double chance, boolean erupts) {
        this.cell = cell;
        this.chance = chance;
        this.erupts = erupts;
    }

    public static VolcanoKind byId(int id) {
        VolcanoKind[] values = values();
        return values[Math.floorMod(id, values.length)];
    }
}

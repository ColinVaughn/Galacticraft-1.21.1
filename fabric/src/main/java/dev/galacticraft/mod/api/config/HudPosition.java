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
package dev.galacticraft.mod.api.config;

import net.minecraft.util.Mth;

/** GUI-pixel offset from the nearest corner, so the position holds at any window size. */
public record HudPosition(Corner corner, int x, int y) {
    public enum Corner {
        TOP_LEFT(false, false),
        TOP_RIGHT(true, false),
        BOTTOM_LEFT(false, true),
        BOTTOM_RIGHT(true, true);

        private final boolean right;
        private final boolean bottom;

        Corner(boolean right, boolean bottom) {
            this.right = right;
            this.bottom = bottom;
        }
    }

    public static HudPosition of(int left, int top, int width, int height, int screenWidth, int screenHeight) {
        left = clamp(left, screenWidth - width);
        top = clamp(top, screenHeight - height);
        boolean right = left * 2 + width > screenWidth;
        boolean bottom = top * 2 + height > screenHeight;
        Corner corner = bottom ? (right ? Corner.BOTTOM_RIGHT : Corner.BOTTOM_LEFT) : (right ? Corner.TOP_RIGHT : Corner.TOP_LEFT);
        return new HudPosition(corner, right ? screenWidth - width - left : left, bottom ? screenHeight - height - top : top);
    }

    public int left(int width, int screenWidth) {
        return clamp(this.corner.right ? screenWidth - width - this.x : this.x, screenWidth - width);
    }

    public int top(int height, int screenHeight) {
        return clamp(this.corner.bottom ? screenHeight - height - this.y : this.y, screenHeight - height);
    }

    private static int clamp(int value, int max) {
        return Mth.clamp(value, 0, Math.max(0, max));
    }
}

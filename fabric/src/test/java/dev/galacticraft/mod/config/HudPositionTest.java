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
package dev.galacticraft.mod.config;

import dev.galacticraft.mod.api.config.HudPosition;
import dev.galacticraft.mod.api.config.HudPosition.Corner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HudPositionTest {
    @Test
    void defaultMatchesTheOriginalPlacement() {
        var position = ConfigImpl.DEFAULT_OXYGEN_HUD_POSITION;
        assertEquals(427 - 40, position.left(36, 427));
        assertEquals(4, position.top(48, 240));
    }

    @Test
    void everyPlacementReadsBackUnchanged() {
        for (int left = 0; left <= 427 - 36; left++) {
            for (int top = 0; top <= 240 - 48; top++) {
                var position = HudPosition.of(left, top, 36, 48, 427, 240);
                assertEquals(left, position.left(36, 427));
                assertEquals(top, position.top(48, 240));
            }
        }
    }

    @Test
    void followsItsCornerWhenTheWindowChanges() {
        var position = HudPosition.of(427 - 36 - 7, 240 - 48 - 9, 36, 48, 427, 240);
        assertEquals(new HudPosition(Corner.BOTTOM_RIGHT, 7, 9), position);
        assertEquals(960 - 36 - 7, position.left(36, 960));
        assertEquals(540 - 48 - 9, position.top(48, 540));
    }

    @Test
    void staysOnScreen() {
        assertEquals(new HudPosition(Corner.TOP_LEFT, 0, 0), HudPosition.of(-50, -50, 36, 48, 427, 240));
        assertEquals(320 - 36, new HudPosition(Corner.TOP_LEFT, 5000, 0).left(36, 320));
        assertEquals(0, new HudPosition(Corner.TOP_RIGHT, 5000, 0).left(36, 320));
    }
}

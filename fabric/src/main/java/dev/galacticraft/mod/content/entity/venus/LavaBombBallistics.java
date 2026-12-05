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

package dev.galacticraft.mod.content.entity.venus;

import net.minecraft.world.phys.Vec3;

public final class LavaBombBallistics {
    public static final double GRAVITY = 0.05;
    public static final double DRAG = 0.99;

    private LavaBombBallistics() {
    }

    /** Bisects the speed against the move-then-drag-then-gravity integration vanilla {@code ThrowableProjectile} uses. */
    public static Vec3 solveLaunch(Vec3 from, Vec3 target, double elevation) {
        double dx = target.x - from.x, dz = target.z - from.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double ux = horizontal < 1.0E-4 ? 0.0 : dx / horizontal;
        double uz = horizontal < 1.0E-4 ? 0.0 : dz / horizontal;
        double cos = Math.cos(elevation), sin = Math.sin(elevation);
        double lo = 0.05, hi = 8.0;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) * 0.5;
            if (range(mid * cos, mid * sin, from.y, target.y) < horizontal) lo = mid;
            else hi = mid;
        }
        double speed = (lo + hi) * 0.5;
        return new Vec3(ux * speed * cos, speed * sin, uz * speed * cos);
    }

    public static double range(double vh, double vy, double y, double targetY) {
        double travelled = 0.0;
        for (int tick = 0; tick < 1200; tick++) {
            y += vy;
            travelled += vh;
            vh *= DRAG;
            vy = vy * DRAG - GRAVITY;
            if (vy < 0.0 && y <= targetY) return travelled;
        }
        return travelled;
    }

}

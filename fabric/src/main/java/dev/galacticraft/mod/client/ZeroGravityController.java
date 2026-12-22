/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.client;

import dev.galacticraft.mod.world.dimension.ZeroGravity;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/** Floating, charged jumps and landings on space stations, as in Galacticraft 4. */
public final class ZeroGravityController {
    private static final int MAX_JUMP_TICKS = 25;
    private static final double JUMP_PER_TICK = 0.0145;
    private static final double WALL_THRUST = 0.015;
    private static final double LANDING_SPEED = 0.008;
    private static final int MAX_LANDING_TICKS = 15;

    private int jumpTicks;
    private int landingTicks;
    private boolean onGroundLast;
    private boolean floating;
    private Vec3 motion = Vec3.ZERO;

    public interface Holder {
        ZeroGravityController galacticraft$zeroGravity();
    }

    public static boolean controls(LocalPlayer player) {
        return ZeroGravity.affects(player) && !player.isSleeping() && !player.isFallFlying() && !player.onClimbable();
    }

    public boolean isCrouching() {
        return this.jumpTicks > 0 || this.landingTicks > 0;
    }

    public boolean isLanding() {
        return this.landingTicks > 0;
    }

    /** Returns true if the player was moved here and vanilla must not move them. */
    public boolean beforeTravel(LocalPlayer player) {
        if (!controls(player)) {
            this.reset();
            return false;
        }
        player.resetFallDistance();
        if (this.landingTicks > 0) this.landingTicks--;

        boolean pushingOff = this.jumpTicks > 0 || (this.onGroundLast || player.onGround()) && player.input.jumping;
        if (pushingOff || !ZeroGravity.isFreefalling(player)) {
            this.floating = false;
            this.motion = player.getDeltaMovement();
            this.onGroundLast = player.onGround();
            return false;
        }

        Vec3 start = this.floating ? this.keepSlowDrift(player.getDeltaMovement()) : player.getDeltaMovement();
        Vec3 next = ZeroGravity.thrust(start, player.getYRot(), player.input.forwardImpulse, player.input.jumping, player.input.shiftKeyDown);
        player.setDeltaMovement(next);
        player.move(MoverType.SELF, next);
        this.motion = player.getDeltaMovement();
        this.floating = !player.onGround();
        this.onGroundLast = player.onGround();
        if (player.onGround()) this.land(-next.y);
        return true;
    }

    public void afterTravel(LocalPlayer player) {
        if (!controls(player)) return;
        Vec3 now = player.getDeltaMovement();
        if (player.input.jumping) {
            if (player.onGround() || this.onGroundLast) {
                if (this.jumpTicks < MAX_JUMP_TICKS) this.jumpTicks++;
            } else {
                double speed = this.jumpTicks == 0 && !player.verticalCollision ? this.motion.y : now.y;
                player.setDeltaMovement(now.x, Math.min(speed + WALL_THRUST, ZeroGravity.SPEED_LIMIT), now.z);
            }
        } else if (this.jumpTicks > 0) {
            player.setDeltaMovement(now.x, now.y + JUMP_PER_TICK * this.jumpTicks, now.z);
            this.jumpTicks = 0;
        } else if (player.input.shiftKeyDown && !player.onGround()) {
            player.setDeltaMovement(now.x, Math.max(now.y - WALL_THRUST, -ZeroGravity.SPEED_LIMIT), now.z);
        }
    }

    private void land(double speed) {
        if (speed <= LANDING_SPEED) return;
        int ticks = 5 + (int) (speed * 40.0);
        if (ticks > MAX_LANDING_TICKS + 4) this.jumpTicks = ticks - MAX_LANDING_TICKS - 5;
        this.landingTicks = Math.min(ticks, MAX_LANDING_TICKS);
    }

    /** Vanilla stops anything slower than 0.003 blocks a tick, which would swallow gentle thrust. */
    private Vec3 keepSlowDrift(Vec3 now) {
        return new Vec3(keepSlowDrift(now.x, this.motion.x), keepSlowDrift(now.y, this.motion.y), keepSlowDrift(now.z, this.motion.z));
    }

    private static double keepSlowDrift(double now, double before) {
        return now == 0.0 && Math.abs(before) < 0.003 ? before : now;
    }

    private void reset() {
        this.jumpTicks = 0;
        this.landingTicks = 0;
        this.onGroundLast = false;
        this.floating = false;
        this.motion = Vec3.ZERO;
    }
}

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

package dev.galacticraft.mod.world.dimension;

import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Freefall on space stations, with the constants of Galacticraft 4. */
public final class ZeroGravity {
    public static final double SPEED_LIMIT = 0.7;
    private static final double FORWARD_THRUST = 1.0 / 200.0;
    private static final double VERTICAL_THRUST = 0.0032;
    private static final double REACH = 0.2;
    private static final double AIR_DRAG = 0.98F;
    private static final double LIVING_AIR_DRAG = 0.91F;

    private ZeroGravity() {
    }

    public static boolean isZeroG(Level level) {
        Holder<CelestialBody<?, ?>> body = level.galacticraft$getCelestialBody();
        return body != null && body.value().isSatellite();
    }

    /** Whether a player on a station moves under their own power, so not flying, riding or swimming. */
    public static boolean affects(Player player) {
        return isZeroG(player.level()) && !player.getAbilities().flying && !player.isPassenger() && !player.isSpectator()
                && !player.isInWater() && !player.isInLava();
    }

    public static boolean isAirborne(Player player) {
        return affects(player) && !player.onGround();
    }

    public static boolean isFreefalling(Player player) {
        if (!isAirborne(player) || player.isFallFlying() || player.isSleeping()) return false;
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        AABB box = player.getBoundingBox();
        AABB reach = box.expandTowards(reach(facing.x), 0.0, reach(facing.z));
        // Without gravity, a player who joins standing on a floor would never touch it.
        return !hasHandhold(player.level(), reach) && player.level().noCollision(player, box.move(0.0, -0.01, 0.0));
    }

    private static double reach(double facing) {
        return Math.abs(facing) < Mth.sin(10.0F * Mth.DEG_TO_RAD) ? 0.0 : Math.copySign(REACH, facing);
    }

    /** Breathable air counts, so sealed rooms never go weightless. */
    public static boolean hasHandhold(Level level, AABB box) {
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (!level.hasChunkAt(pos)) continue;
            if (!level.getBlockState(pos).isAir() || level.isBreathable(pos)) return true;
        }
        return false;
    }

    public static Vec3 thrust(Vec3 motion, float yRot, float forward, boolean up, boolean down) {
        float yaw = yRot * Mth.DEG_TO_RAD;
        double vertical = (up ? VERTICAL_THRUST : 0.0) - (down ? VERTICAL_THRUST : 0.0);
        return new Vec3(
                limit(motion.x - forward * Mth.sin(yaw) * FORWARD_THRUST),
                limit(motion.y + vertical),
                limit(motion.z + forward * Mth.cos(yaw) * FORWARD_THRUST));
    }

    private static double limit(double speed) {
        return Mth.clamp(speed, -SPEED_LIMIT, SPEED_LIMIT);
    }

    /** Gives a floating entity back the speed vanilla air drag took this tick. */
    public static void undoDrag(Entity entity) {
        boolean living = entity instanceof LivingEntity;
        if (!living && !(entity instanceof ItemEntity) && !(entity instanceof PrimedTnt) && !(entity instanceof FallingBlockEntity)) return;
        if (!isZeroG(entity.level()) || entity.isRemoved() || entity.onGround() || entity.isPassenger()) return;
        // Players move themselves, other mobs only move on the server, and fliers steer against the drag.
        if (living && (entity instanceof Player || entity.level().isClientSide() || entity.isNoGravity()
                || entity instanceof FlyingMob || entity instanceof FlyingAnimal)) return;
        Vec3 motion = entity.getDeltaMovement();
        if (motion.equals(Vec3.ZERO) || hasHandhold(entity.level(), entity.getBoundingBox().inflate(REACH, 0.1, REACH))) return;

        double sideways = living ? LIVING_AIR_DRAG : AIR_DRAG;
        entity.setDeltaMovement(withoutDrag(motion.x, sideways), withoutDrag(motion.y, AIR_DRAG), withoutDrag(motion.z, sideways));
    }

    private static double withoutDrag(double speed, double drag) {
        double restored = speed / drag;
        return Math.abs(restored) > SPEED_LIMIT ? speed : restored;
    }
}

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

package dev.galacticraft.test.compat;

import com.mojang.authlib.GameProfile;
import dev.galacticraft.impl.internal.accessor.LivingEntityOxygenAccessor;
import dev.galacticraft.mod.compat.sable.SableCompat;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

public final class SableCheck {
    private SableCheck() {}

    public static void check(MinecraftServer server) {
        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        var probe = new org.joml.Vector3d(0, 100, 0);
        double moonGravity = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData.getGravity(moon).y();
        double earthGravity = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData.getGravity(server.overworld()).y();
        double moonAir = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData.getAirPressure(moon, probe);
        double venusAir = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData.getAirPressure(server.getLevel(GCDimensions.VENUS), probe);
        double earthAir = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData.getAirPressure(server.overworld(), probe);
        LOGGER.info("Sable: gravity Moon {} vs Earth {}; air at y=100 Moon {}, Venus {}, Earth {}", moonGravity, earthGravity, moonAir, venusAir, earthAir);
        require(Math.abs(moonGravity - 0.166 * earthGravity) < 0.05, "Ships do not feel the Moon's gravity");
        require(moonAir == 0 && venusAir > earthAir && earthAir > 0, "Ships do not feel each planet's air");
        BlockPos cabin = new BlockPos(8, 200, 8);
        moon.setChunkForced(0, 0, true);
        List<BlockPos> hull = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(cabin.offset(-1, -1, -1), cabin.offset(1, 1, 1))) {
            if (pos.equals(cabin)) continue;
            moon.setBlockAndUpdate(pos, Blocks.IRON_BLOCK.defaultBlockState());
            hull.add(pos.immutable());
        }
        var ship = SubLevelAssemblyHelper.assembleBlocks(moon, cabin, hull, new BoundingBox3i(cabin.offset(-1, -1, -1), cabin.offset(1, 1, 1)));
        require(ship != null, "Sable did not assemble the cabin");
        if (ship == null) return;

        Vec3 plot = ship.logicalPose().transformPositionInverse(cabin.getCenter());
        LOGGER.info("Sable: cabin at {} is stored at {}", cabin.getCenter(), plot);
        // Sable enters a new ship into its world lookup over the next few ticks. Check before it has
        // fallen far: with nobody watching, its server pose lags the physics body as it drops.
        Checks.later(server, 5, s -> inspect(moon, ship, plot));
    }

    private static void inspect(ServerLevel moon, dev.ryanhcode.sable.sublevel.ServerSubLevel ship, Vec3 plot) {
        Vec3 inside = ship.logicalPose().transformPosition(plot);
        LOGGER.info("Sable: a few ticks on, the cabin is at {}", inside);
        var container = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(moon);
        for (var sub : container.getAllSubLevels()) {
            var b = sub.boundingBox();
            LOGGER.info("Sable: sub-level {} bounds {},{},{} .. {},{},{}", sub, b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ());
        }
        LOGGER.info("Sable: containing(plot) = {}", dev.ryanhcode.sable.companion.SableCompanion.INSTANCE.getContaining(moon, BlockPos.containing(plot)));
        LOGGER.info("Sable: logical pose puts the cabin at {}, last pose at {}", ship.logicalPose().transformPosition(plot), ship.lastPose().transformPosition(plot));
        require(!SableCompat.breathableAboard(moon, inside), "The cabin breathes before it is sealed (control)");

        moon.setBreathable(BlockPos.containing(plot), true);
        require(SableCompat.breathableAboard(moon, inside), "The sealed cabin's air does not reach its crew");
        require(!SableCompat.breathableAboard(moon, inside.add(30, 0, 0)), "Air leaks to a spot far from the ship");

        // Never added to the level: the breathing check only reads its position and level.
        var crew = new ServerPlayer(moon.getServer(), moon, new GameProfile(UUID.randomUUID(), "sable-crew"), ClientInformation.createDefault());
        crew.setPos(inside.x, Math.floor(inside.y) - 1, inside.z);
        boolean breathes = ((LivingEntityOxygenAccessor) crew).galacticraft$isEyePositionBreathable();
        LOGGER.info("Sable: crew member in the cabin breathes: {}", breathes);
        require(breathes, "A crew member in the sealed cabin cannot breathe");
    }
}

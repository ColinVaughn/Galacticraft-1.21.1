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


package dev.galacticraft.mod.client.render.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.block.jupiter.machine.VehicleDockBlockEntity;
import dev.galacticraft.mod.content.entity.vehicle.CloudDiverEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

@Environment(EnvType.CLIENT)
public class VehicleDockRenderer implements BlockEntityRenderer<VehicleDockBlockEntity> {
    private static final ResourceLocation TEXTURE = Constant.id("textures/block/vehicle_dock_top.png");
    private static final float RUBBER_U = 5.5F / 16, RUBBER_V = 7.5F / 16, STEEL_U = 7.5F / 16, STEEL_V = 4.5F / 16;
    private static final float HOSE_RADIUS = 0.06F, COLLAR_RADIUS = 0.1F;
    private static final int HOSE_SEGMENTS = 24;
    private static final Vec3 PORT = new Vec3(0.5, 1.0, 0.5);

    private static final class Motion { double time = Double.NaN; float connect; }
    private static final Map<VehicleDockBlockEntity, Motion> MOTION = new WeakHashMap<>();

    public VehicleDockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(VehicleDockBlockEntity dock, float partialTick, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        var level = dock.getLevel();
        if (level == null) return;
        BlockPos pos = dock.getBlockPos();
        double ticks = level.getGameTime() + partialTick;
        CloudDiverEntity diver = linkedDiver(dock);
        Motion motion = MOTION.computeIfAbsent(dock, key -> new Motion());
        float dt = Double.isNaN(motion.time) ? 0 : (float) Mth.clamp((ticks - motion.time) / 20.0, 0, 0.25);
        motion.time = ticks;
        motion.connect = Mth.approach(motion.connect, diver != null ? 1 : 0, dt * 1.2F);
        if (diver == null || motion.connect <= 0) return;

        Vec3 socket = diver.servicePort(Vec3.atCenterOf(pos), partialTick).subtract(Vec3.atLowerCornerOf(pos));
        if (PORT.distanceTo(socket) > 7) return;
        float connect = motion.connect * motion.connect * (3 - 2 * motion.connect);
        PoseStack.Pose pose = poses.last();
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        int portLight = LevelRenderer.getLightColor(level, pos.above());
        tube(out, pose, PORT, PORT.add(0, 0.14, 0), COLLAR_RADIUS, portLight, portLight, STEEL_U, STEEL_V);

        Vec3[] points = new Vec3[HOSE_SEGMENTS + 1];
        int[] lights = new int[HOSE_SEGMENTS + 1];
        for (int i = 0; i <= HOSE_SEGMENTS; i++) {
            points[i] = hosePoint(socket, i / (float) HOSE_SEGMENTS * connect);
            lights[i] = LevelRenderer.getLightColor(level, BlockPos.containing(points[i].add(Vec3.atLowerCornerOf(pos))));
        }
        for (int i = 0; i < HOSE_SEGMENTS; i++) tube(out, pose, points[i], points[i + 1], HOSE_RADIUS, lights[i], lights[i + 1], RUBBER_U, RUBBER_V);
        if (connect < 1 || !dock.isAnimating()) return;

        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        for (int k = 0; k < 4; k++) {
            float t = (float) ((ticks / 20.0 * 0.9 + k / 4.0) % 1.0);
            float a = Math.max(0, t - 0.025F), b = Math.min(1, t + 0.025F);
            boolean oxygen = k % 2 == 1;
            glowRing(glow, pose, hosePoint(socket, a), hosePoint(socket, b), HOSE_RADIUS * 1.5F,
                    oxygen ? 0.1F : 0.12F, oxygen ? 0.42F : 0.6F, oxygen ? 0.6F : 0.55F);
        }
    }

    private static CloudDiverEntity linkedDiver(VehicleDockBlockEntity dock) {
        BlockPos pos = dock.getBlockPos();
        var divers = dock.getLevel().getEntitiesOfClass(CloudDiverEntity.class, new AABB(pos).inflate(5, 6, 5),
                diver -> diver.isAlive() && diver.dock().filter(pos::equals).isPresent());
        return divers.isEmpty() ? null : divers.getFirst();
    }

    private static Vec3 hosePoint(Vec3 socket, float t) {
        double span = PORT.distanceTo(socket);
        Vec3 rise = PORT.add(0, 0.6 + 0.25 * span, 0);
        Vec3 settle = socket.add(PORT.subtract(socket).multiply(1, 0, 1).normalize().scale(0.5)).add(0, 0.35, 0);
        float u = 1 - t;
        return PORT.scale(u * u * u).add(rise.scale(3 * u * u * t)).add(settle.scale(3 * u * t * t)).add(socket.scale(t * t * t));
    }

    /** Two perpendicular unit vectors across the segment from {@code a} to {@code b}. */
    private static Vec3[] frame(Vec3 a, Vec3 b) {
        Vec3 along = b.subtract(a).normalize();
        Vec3 side = along.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-6) side = along.cross(new Vec3(1, 0, 0));
        side = side.normalize();
        return new Vec3[]{side, along.cross(side).normalize()};
    }

    private static void tube(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b, float radius, int lightA, int lightB, float u, float v) {
        if (a.distanceToSqr(b) < 1e-8) return;
        Vec3[] f = frame(a, b);
        Vec3[] corners = {f[0].add(f[1]), f[0].scale(-1).add(f[1]), f[0].scale(-1).subtract(f[1]), f[0].subtract(f[1])};
        for (int i = 0; i < 4; i++) {
            Vec3 c0 = corners[i].scale(radius), c1 = corners[(i + 1) % 4].scale(radius);
            Vec3 normal = c0.add(c1).normalize();
            vertex(out, pose, a.add(c0), lightA, normal, u, v);
            vertex(out, pose, b.add(c0), lightB, normal, u, v);
            vertex(out, pose, b.add(c1), lightB, normal, u, v);
            vertex(out, pose, a.add(c1), lightA, normal, u, v);
        }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, Vec3 p, int light, Vec3 normal, float u, float v) {
        out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(1F, 1F, 1F, 1F).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private static void glowRing(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b, float radius, float red, float green, float blue) {
        if (a.distanceToSqr(b) < 1e-8) return;
        Vec3[] f = frame(a, b);
        Vec3[] corners = {f[0].add(f[1]), f[0].scale(-1).add(f[1]), f[0].scale(-1).subtract(f[1]), f[0].subtract(f[1])};
        for (int i = 0; i < 4; i++) {
            Vec3 c0 = corners[i].scale(radius), c1 = corners[(i + 1) % 4].scale(radius);
            for (Vec3 p : new Vec3[]{a.add(c0), b.add(c0), b.add(c1), a.add(c1)}) {
                out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(red, green, blue, 0.9F);
            }
        }
    }

    @Override public boolean shouldRenderOffScreen(VehicleDockBlockEntity dock) { return true; }
    @Override public int getViewDistance() { return 96; }
}

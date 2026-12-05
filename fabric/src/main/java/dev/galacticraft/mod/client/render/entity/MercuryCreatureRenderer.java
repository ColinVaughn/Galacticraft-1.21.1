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

package dev.galacticraft.mod.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.MeteorDefenseModel;
import dev.galacticraft.mod.content.entity.mercury.CalorisSentinelEntity;
import dev.galacticraft.mod.content.entity.mercury.DuskSkitterEntity;
import dev.galacticraft.mod.content.entity.mercury.MagmaEelEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class MercuryCreatureRenderer<T extends Mob> extends EntityRenderer<T> {
    private static final ResourceLocation BEAM = Constant.id("textures/entity/mercury/caloris_sentinel_beam.png");
    private static final ResourceLocation FLARE = Constant.id("textures/entity/mercury/caloris_sentinel_flare.png");

    private final String id;
    private final float scale;
    private final MeteorDefenseModel model;
    private final ResourceLocation texture, emissive;

    public MercuryCreatureRenderer(EntityRendererProvider.Context context, String id, float scale, float shadow) {
        super(context);
        this.id = id;
        this.scale = scale;
        this.shadowRadius = shadow;
        this.model = new MeteorDefenseModel(context.getResourceManager(), "entity/mercury", id);
        this.texture = Constant.id("textures/entity/mercury/" + id + ".png");
        this.emissive = Constant.id("textures/entity/mercury/" + id + "_emissive.png");
    }

    private String clip(String name) {
        return "animation." + this.id + "." + name;
    }

    private void play(String name, double seconds, float weight) {
        if (this.model.hasAnimation(this.clip(name))) this.model.animate(this.clip(name), seconds, weight);
    }

    private void hold(String name, double seconds) {
        String clip = this.clip(name);
        if (!this.model.hasAnimation(clip)) return;
        this.model.animate(clip, Math.min(seconds, this.model.length(clip) - 0.001), 1.0F);
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        // The beam can reach well outside the sentinel's own box.
        if (entity instanceof CalorisSentinelEntity sentinel && sentinel.action() == CalorisSentinelEntity.BEAM) return true;
        return super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
        double time = entity.tickCount + partialTick;
        double seconds = time / 20.0 + (entity.getId() % 17) * 0.37;
        float speed = (float) Math.sqrt(Mth.square(entity.getX() - entity.xo) + Mth.square(entity.getZ() - entity.zo));

        this.model.reset();
        float glow = 1.0F;
        boolean dying = entity.deathTime > 0;
        if (entity instanceof DuskSkitterEntity skitter) poseSkitter(skitter, seconds, speed, partialTick);
        else if (entity instanceof MagmaEelEntity eel) poseEel(eel, seconds, partialTick);
        else if (entity instanceof CalorisSentinelEntity sentinel) glow = poseSentinel(sentinel, seconds, speed, partialTick, time);

        poses.pushPose();
        poses.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
        if (dying && !(entity instanceof CalorisSentinelEntity)) {
            float fall = Math.min(1.0F, (entity.deathTime + partialTick - 1.0F) / 20.0F * 1.6F);
            poses.mulPose(Axis.ZP.rotationDegrees(Mth.sqrt(fall) * 90.0F));
        }
        poses.scale(this.scale, this.scale, this.scale);
        int overlay = OverlayTexture.pack(0, OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        this.model.render(poses, buffers.getBuffer(RenderType.entityCutout(this.texture)), light, overlay);
        VertexConsumer glowBuffer = buffers.getBuffer(RenderType.eyes(this.emissive));
        this.model.render(poses, glowBuffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        if (glow > 1.05F) this.model.render(poses, glowBuffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poses.popPose();

        if (entity instanceof CalorisSentinelEntity sentinel && sentinel.action() == CalorisSentinelEntity.BEAM) {
            this.renderBeam(sentinel, partialTick, poses, buffers);
        }
        super.render(entity, yaw, partialTick, poses, buffers, light);
    }

    private void poseSkitter(DuskSkitterEntity skitter, double seconds, float speed, float partialTick) {
        double phase = (skitter.stateTicks() + partialTick) / 20.0;
        switch (skitter.burrowState()) {
            case DuskSkitterEntity.BURROWING -> hold("burrow", phase);
            case DuskSkitterEntity.BURIED -> hold("burrow", 99.0);
            case DuskSkitterEntity.EMERGING -> hold("emerge", phase);
            default -> {
                float walk = Mth.clamp(speed / 0.12F, 0.0F, 1.0F);
                this.play("idle", seconds, 1.0F - walk);
                this.play("walk", seconds * (0.6 + walk), walk);
                int since = skitter.tickCount - skitter.attackAnim();
                if (since >= 0 && since < 8) this.play("attack", (since + partialTick) / 20.0, 1.0F);
            }
        }
    }

    private void poseEel(MagmaEelEntity eel, double seconds, float partialTick) {
        this.play("swim", seconds, 1.0F);
        int since = eel.tickCount - eel.attackAnim();
        if (since >= 0 && since < 10) this.play("attack", (since + partialTick) / 20.0, 1.0F);
    }

    private float poseSentinel(CalorisSentinelEntity sentinel, double seconds, float speed, float partialTick, double time) {
        double phase = (sentinel.actionTicks() + partialTick) / 20.0;
        if (sentinel.deathTime > 0) {
            hold("death", (sentinel.deathTime + partialTick) / 20.0);
            return 1.0F;
        }
        switch (sentinel.action()) {
            case CalorisSentinelEntity.DORMANT -> hold("dormant", seconds);
            case CalorisSentinelEntity.AWAKEN -> hold("awaken", phase);
            case CalorisSentinelEntity.SLAM -> hold("slam", phase);
            case CalorisSentinelEntity.BEAM_CHARGE -> {
                hold("beam_charge", phase);
                return 1.0F + (float) Math.min(1.0, phase / 1.5);
            }
            case CalorisSentinelEntity.BEAM -> {
                this.play("beam", seconds, 1.0F);
                return 2.0F;
            }
            default -> {
                float walk = Mth.clamp(speed / 0.08F, 0.0F, 1.0F);
                this.play("idle", seconds, 1.0F - walk);
                this.play("walk", seconds, walk);
            }
        }
        return sentinel.action() == CalorisSentinelEntity.VENT ? 0.6F + 0.4F * Mth.sin((float) time * 0.5F) : 1.0F;
    }

    private void renderBeam(CalorisSentinelEntity sentinel, float partialTick, PoseStack poses, MultiBufferSource buffers) {
        Vec3 end = sentinel.beamEnd();
        if (end.lengthSqr() == 0.0) return;
        Vec3 origin = sentinel.getPosition(partialTick);
        Vec3 from = sentinel.corePosition().subtract(sentinel.position());
        Vec3 to = end.subtract(origin);
        Vec3 axis = to.subtract(from);
        double length = axis.length();
        if (length < 0.1) return;
        Vec3 dir = axis.scale(1.0 / length);
        Vec3 camera = this.entityRenderDispatcher.camera.getPosition().subtract(origin);
        // A beam that ends in the viewer's own eye projects across the whole screen; stop it short of the camera.
        if (camera.distanceTo(to) < 1.5 && length > 2.5) {
            to = to.subtract(dir.scale(1.5));
            length -= 1.5;
        }
        Vec3 side = dir.cross(camera.subtract(from.add(to).scale(0.5)));
        if (side.lengthSqr() < 1.0E-6) side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-6) side = new Vec3(1, 0, 0);
        side = side.normalize();
        float scroll = (sentinel.tickCount + partialTick) * -0.05F;
        float v1 = scroll + (float) length * 0.5F;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM));
        PoseStack.Pose pose = poses.last();
        quad(vc, pose, from, to, side.scale(0.35), scroll, v1, 255, 255, 255, 255);
        quad(vc, pose, from, to, side.scale(1.0), scroll, v1, 255, 190, 120, 140);
        Vec3 view = camera.subtract(from).normalize();
        Vec3 right = view.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1.0E-6) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = right.cross(view).normalize();
        float pulse = 1.1F + 0.15F * Mth.sin((sentinel.tickCount + partialTick) * 0.9F);
        Vec3 c = from.add(view.scale(0.2));
        vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(FLARE));
        Vec3 r = right.scale(pulse), u = up.scale(pulse);
        vertex(vc, pose, c.subtract(r).subtract(u), 0.0F, 1.0F, 255, 255, 255, 255);
        vertex(vc, pose, c.add(r).subtract(u), 1.0F, 1.0F, 255, 255, 255, 255);
        vertex(vc, pose, c.add(r).add(u), 1.0F, 0.0F, 255, 255, 255, 255);
        vertex(vc, pose, c.subtract(r).add(u), 0.0F, 0.0F, 255, 255, 255, 255);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 half, float v0, float v1, int r, int g, int bl, int alpha) {
        vertex(vc, pose, a.add(half), 0.0F, v0, r, g, bl, alpha);
        vertex(vc, pose, a.subtract(half), 1.0F, v0, r, g, bl, alpha);
        vertex(vc, pose, b.subtract(half), 1.0F, v1, r, g, bl, alpha);
        vertex(vc, pose, b.add(half), 0.0F, v1, r, g, bl, alpha);
        // Back face, so the beam shows from both sides.
        vertex(vc, pose, b.add(half), 0.0F, v1, r, g, bl, alpha);
        vertex(vc, pose, b.subtract(half), 1.0F, v1, r, g, bl, alpha);
        vertex(vc, pose, a.subtract(half), 1.0F, v0, r, g, bl, alpha);
        vertex(vc, pose, a.add(half), 0.0F, v0, r, g, bl, alpha);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, Vec3 p, float u, float v, int r, int g, int b, int a) {
        vc.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}

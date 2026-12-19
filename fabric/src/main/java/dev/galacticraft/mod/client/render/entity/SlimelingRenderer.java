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
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.MeteorDefenseModel;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Three passes (tinted core, tinted translucent shell, untinted eyes); each texture is blank
 * wherever the other passes paint.
 */
public class SlimelingRenderer extends EntityRenderer<SlimelingEntity> {
    private static final ResourceLocation CORE = Constant.id("textures/entity/mars/slimeling_core.png");
    private static final ResourceLocation SHELL = Constant.id("textures/entity/mars/slimeling_shell.png");
    private static final ResourceLocation EYES = Constant.id("textures/entity/mars/slimeling_eyes.png");
    /** Set while a Slimeling panel draws its preview, so the name tag stays off the panel. */
    public static boolean renderingInGui;

    private final MeteorDefenseModel model;

    public SlimelingRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.3F;
        this.model = new MeteorDefenseModel(context.getResourceManager(), "entity/mars", "slimeling");
    }

    private static String clip(String name) {
        return "animation.slimeling." + name;
    }

    private void play(String name, double seconds, float weight) {
        if (this.model.hasAnimation(clip(name))) this.model.animate(clip(name), seconds, weight);
    }

    @Override
    public void render(SlimelingEntity entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
        double time = entity.tickCount + partialTick;
        double seconds = time / 20.0 + (entity.getId() % 13) * 0.29;
        float scale = entity.getSizeScale();
        this.shadowRadius = 0.3F * scale;

        this.model.reset();
        if (entity.deathTime > 0) {
            this.play("death", (entity.deathTime + partialTick) / 20.0, 1.0F);
        } else {
            this.pose(entity, seconds, time, partialTick);
        }

        poses.pushPose();
        poses.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
        poses.scale(scale, scale, scale);
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        int color = entity.getColor();
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        int core = FastColor.ARGB32.color(255, (int) (r * 0.55F), (int) (g * 0.55F), (int) (b * 0.55F));
        this.model.render(poses, buffers.getBuffer(RenderType.entityCutout(CORE)), light, overlay, core);
        this.model.render(poses, buffers.getBuffer(RenderType.entityCutout(EYES)), light, overlay, -1);
        // Legacy colors are fully saturated; lifting toward white lets the shell's shading read.
        int shell = FastColor.ARGB32.color(255, r + (255 - r) * 3 / 10, g + (255 - g) * 3 / 10, b + (255 - b) * 3 / 10);
        this.model.render(poses, buffers.getBuffer(RenderType.entityTranslucent(SHELL)), light, overlay, shell);
        poses.popPose();
        super.render(entity, yaw, partialTick, poses, buffers, light);
    }

    private void pose(SlimelingEntity entity, double seconds, double time, float partialTick) {
        float speed = (float) Math.sqrt(Mth.square(entity.getX() - entity.xo) + Mth.square(entity.getZ() - entity.zo));
        boolean airborne = !entity.onGround() && !entity.isInWater() && entity.getDeltaMovement().y > 0.05;
        if (entity.isInSittingPose()) {
            this.play("idle", seconds, 0.5F);
            this.play("sit", 0.5, 1.0F);
        } else if (airborne) {
            this.play("leap", 0.4, 1.0F);
        } else {
            float walk = Mth.clamp(speed / 0.08F, 0.0F, 1.0F);
            this.play("idle", seconds, 1.0F - walk);
            // The hop cycle speeds up with pace so the squash lands on each step.
            this.play("walk", entity.walkAnimation.position(partialTick) * 0.12, walk);
        }
        double attack = (time - entity.attackAnimStart) / 20.0;
        if (attack >= 0 && attack < 0.42) this.play("attack", attack, 1.0F);
        double happy = (time - entity.happyAnimStart) / 20.0;
        if (happy >= 0 && happy < 0.84) this.play("happy", happy, 1.0F);
        if (entity.hurtTime > 0) this.play("hurt", (entity.hurtDuration - entity.hurtTime + partialTick) / 20.0, 1.0F);

        float headYaw = Mth.wrapDegrees(Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot) - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot));
        var head = this.model.bone("head");
        head.yRot += Mth.clamp(headYaw, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
        head.xRot += Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) * Mth.DEG_TO_RAD * 0.6F;
    }

    @Override
    protected boolean shouldShowName(SlimelingEntity entity) {
        return !renderingInGui && super.shouldShowName(entity);
    }

    @Override
    protected void renderNameTag(SlimelingEntity entity, Component name, PoseStack poses, MultiBufferSource buffers, int light, float partialTick) {
        if (!renderingInGui) super.renderNameTag(entity, name, poses, buffers, light, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(SlimelingEntity entity) {
        return SHELL;
    }
}

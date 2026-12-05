/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.client.render.dimension;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.ShaderPackCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/** Renders Mercury's airless sky with a large Sun and daylight-visible stars. */
public class MercurySkyRenderer {
    public static final MercurySkyRenderer INSTANCE = new MercurySkyRenderer();

    // Minimum starfield brightness on the airless day side.
    private static final float MIN_STAR_BRIGHTNESS = 0.55F;

    private final Minecraft minecraft = Minecraft.getInstance();
    public VertexBuffer starBuffer;
    public VertexBuffer skyBuffer;
    public VertexBuffer darkBuffer;
    private final float sunSize;

    public MercurySkyRenderer() {
        this.sunSize = 45.0F; // large close-orbit Sun

        this.starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);

        this.starBuffer.bind();
        this.starBuffer.upload(StarManager.buildStarField(10842L, 24000, 11000, 210.0));
        VertexBuffer.unbind();

        this.skyBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        final byte byte2 = 64;
        final int i = 256 / byte2 + 2;
        float f = 16F;
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        RenderSystem.setShader(GameRenderer::getPositionShader);
        for (int j = -byte2 * i; j <= byte2 * i; j += byte2) {
            for (int l = -byte2 * i; l <= byte2 * i; l += byte2) {

                buffer.addVertex(j, f, l)
                        .addVertex(j + byte2, f, l)
                        .addVertex(j + byte2, f, l + byte2)
                        .addVertex(j, f, l + byte2);
            }
        }
        this.skyBuffer.bind();
        this.skyBuffer.upload(buffer.buildOrThrow());
        VertexBuffer.unbind();

        this.darkBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        f = -16F;
        buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        for (int k = -byte2 * i; k <= byte2 * i; k += byte2) {
            for (int i1 = -byte2 * i; i1 <= byte2 * i; i1 += byte2) {
                buffer.addVertex(k + byte2, f, i1 + 0)
                        .addVertex(k + 0, f, i1 + 0)
                        .addVertex(k + 0, f, i1 + byte2)
                        .addVertex(k + byte2, f, i1 + byte2);
            }
        }

        this.darkBuffer.bind();
        this.darkBuffer.upload(buffer.buildOrThrow());
        VertexBuffer.unbind();
    }

    public void render(GCWorldRenderContext context) {
        ClientLevel level = context.world();
        float partialTicks = context.tickCounter().getGameTimeDeltaPartialTick(true);
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(context.positionMatrix());
        Vec3 vec3 = level.getSkyColor(context.camera().getPosition(), partialTicks);
        float f1 = (float) vec3.x;
        float f2 = (float) vec3.y;
        float f3 = (float) vec3.z;
        float f6;

        RenderSystem.depthMask(false);
        FogRenderer.levelFogColor();
        RenderSystem.setShaderColor(f1, f2, f3, 1.0F);
        ShaderInstance shader = RenderSystem.getShader();
        this.skyBuffer.bind();
        this.skyBuffer.drawWithShader(poseStack.last().pose(), context.projectionMatrix(), shader);
        VertexBuffer.unbind();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(770, 771, 1, 0);
        float f7;
        float f8;
        float f9;
        float f10;

        // Airless: keep the starfield lit even on the day side.
        float displayStars = Math.max(MIN_STAR_BRIGHTNESS, level.getStarBrightness(partialTicks));

        if (displayStars > 0.0F) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.XN.rotationDegrees(level.getTimeOfDay(partialTicks) * 360.0F));
            poseStack.mulPose(Axis.YN.rotationDegrees(-19.0F));
            RenderSystem.setShaderColor(displayStars, displayStars, displayStars, displayStars);
            FogRenderer.setupNoFog();
            this.starBuffer.bind();
            this.starBuffer.drawWithShader(poseStack.last().pose(), context.projectionMatrix(), GameRenderer.getPositionColorShader());
            VertexBuffer.unbind();
            poseStack.popPose();
        }

        BufferBuilder buffer;
        if (!ShaderPackCompat.ownsSkyDraws() && !SurfaceCelestialRenderer.available()) {
            float[] afloat = new float[4];
            poseStack.pushPose();
            poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.XN.rotationDegrees(level.getTimeOfDay(partialTicks) * 360.0F));
            // Sun aura tint.
            afloat[0] = 255 / 255.0F;
            afloat[1] = 245 / 255.0F;
            afloat[2] = 220 / 255.0F;
            afloat[3] = 0.35F;
            f6 = afloat[0];
            f7 = afloat[1];
            f8 = afloat[2];

            // Aura uses real daylight, not the forced star brightness.
            float sunFactor = 1.0F - level.getStarBrightness(partialTicks);

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            float r = f6 * sunFactor;
            float g = f7 * sunFactor;
            float b = f8 * sunFactor;
            float a = afloat[3] * 2 / Math.max(0.001F, sunFactor);
            buffer.addVertex(poseStack.last().pose(), 0.0F, 100.0F, 0.0F).setColor(r, g, b, a);
            r = afloat[0] * sunFactor;
            g = afloat[1] * sunFactor;
            b = afloat[2] * sunFactor / 20.0F;
            a = 0.0F;

            // Inner sun aura.
            f10 = 40.0F;
            Matrix4f last = poseStack.last().pose();
            buffer.addVertex(last, -f10, 100.0F, -f10).setColor(r, g, b, a)
                    .addVertex(last, 0, 100.0F, -f10 * 1.5F).setColor(r, g, b, a)
                    .addVertex(last, f10, 100.0F, -f10).setColor(r, g, b, a)
                    .addVertex(last, f10 * 1.5F, 100.0F, 0).setColor(r, g, b, a)
                    .addVertex(last, f10, 100.0F, f10).setColor(r, g, b, a)
                    .addVertex(last, 0, 100.0F, f10 * 1.5F).setColor(r, g, b, a)
                    .addVertex(last, -f10, 100.0F, f10).setColor(r, g, b, a)
                    .addVertex(last, -f10 * 1.5F, 100.0F, 0).setColor(r, g, b, a)
                    .addVertex(last, -f10, 100.0F, -f10).setColor(r, g, b, a);

            BufferUploader.drawWithShader(buffer.buildOrThrow());
            buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

            r = f6 * sunFactor;
            g = f7 * sunFactor;
            b = f8 * sunFactor;
            a = afloat[3] * sunFactor;
            buffer.addVertex(last, 0.0F, 100.0F, 0.0F).setColor(r, g, b, a);
            r = afloat[0] * sunFactor;
            g = afloat[1] * sunFactor;
            b = afloat[2] * sunFactor;
            a = 0.0F;

            // Outer sun aura.
            f10 = 75.0F;
            buffer.addVertex(last, -f10, 100.0F, -f10).setColor(r, g, b, a)
                    .addVertex(last, 0, 100.0F, -f10 * 1.5F).setColor(r, g, b, a)
                    .addVertex(last, f10, 100.0F, -f10).setColor(r, g, b, a)
                    .addVertex(last, f10 * 1.5F, 100.0F, 0).setColor(r, g, b, a)
                    .addVertex(last, f10, 100.0F, f10).setColor(r, g, b, a)
                    .addVertex(last, 0, 100.0F, f10 * 1.5F).setColor(r, g, b, a)
                    .addVertex(last, -f10, 100.0F, f10).setColor(r, g, b, a)
                    .addVertex(last, -f10 * 1.5F, 100.0F, 0).setColor(r, g, b, a)
                    .addVertex(last, -f10, 100.0F, -f10).setColor(r, g, b, a);

            BufferUploader.drawWithShader(buffer.buildOrThrow());
            poseStack.popPose();

        }

        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        poseStack.pushPose();
        f7 = 0.0F;
        f8 = 0.0F;
        f9 = 0.0F;
        poseStack.translate(f7, f8, f9);
        poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-level.getTimeOfDay(partialTicks) * 360.0F));
        Matrix4f last2 = poseStack.last().pose();
        if (!SurfaceCelestialRenderer.render(context)) {
            if (!ShaderPackCompat.ownsSkyDraws()) {
                // Sun disk.
                RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
                // Blanking quad hides stars behind the disk.
                f10 = this.sunSize / 3.5F;
                buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
                buffer.addVertex(last2, -f10, 99.9F, -f10)
                        .addVertex(last2, f10, 99.9F, -f10)
                        .addVertex(last2, f10, 99.9F, f10)
                        .addVertex(last2, -f10, 99.9F, f10);
                BufferUploader.drawWithShader(buffer.buildOrThrow());
            }
            ShaderPackCompat.renderSun(context.positionMatrix(), level.getTimeOfDay(partialTicks) * 360.0F, last2, sunMatrix -> {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.15F);
                float radius = this.sunSize;
                RenderSystem.setShaderTexture(0, Constant.Skybox.SUN_MERCURY);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                BufferBuilder sunBuffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                sunBuffer.addVertex(sunMatrix, -radius, 100.0F, -radius).setUv(0.0F, 0.0F)
                        .addVertex(sunMatrix, radius, 100.0F, -radius).setUv(1.0F, 0.0F)
                        .addVertex(sunMatrix, radius, 100.0F, radius).setUv(1.0F, 1.0F)
                        .addVertex(sunMatrix, -radius, 100.0F, radius).setUv(0.0F, 1.0F);
                BufferUploader.drawWithShader(sunBuffer.buildOrThrow());
            });
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        poseStack.popPose();
        RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
        double horizon = minecraft.player.getEyePosition().y - level.getLevelData().getHorizonHeight(level);

        if (horizon < 0.0D) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 12.0F, 0.0F);
            this.darkBuffer.bind();
            this.darkBuffer.drawWithShader(poseStack.last().pose(), context.projectionMatrix(), shader);
            VertexBuffer.unbind();
            poseStack.popPose();
            f8 = 1.0F;
            f9 = -((float) (horizon + 65.0D));
            f10 = -f8;
            Matrix4f last3 = poseStack.last().pose();
            buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            buffer.addVertex(last3, -f8, f9, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f9, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f9, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f9, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f9, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f9, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f9, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f9, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, -f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, -f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, f8).setColor(0, 0, 0, 1.0F)
                    .addVertex(last3, f8, f10, -f8).setColor(0, 0, 0, 1.0F);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, -((float) (horizon - 16.0D)), 0.0F);
        this.darkBuffer.bind();
        this.darkBuffer.drawWithShader(poseStack.last().pose(), context.projectionMatrix(), shader);
        VertexBuffer.unbind();
        poseStack.popPose();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableBlend();
    }
}

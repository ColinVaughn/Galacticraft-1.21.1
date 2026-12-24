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

package dev.galacticraft.mod.client.render.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.content.GCCelestialBodies;
import dev.galacticraft.mod.world.dimension.SpaceTravel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3d;
import org.joml.Matrix4f;

public class SatelliteSkyRenderer extends SpaceSkyRenderer {
    public static final SatelliteSkyRenderer INSTANCE = new SatelliteSkyRenderer();
    private static final double PLANET_RADIUS = 50.0;
    private static final float PLANET_AMBIENT = 0.45F;
    protected final EarthManager earthManager = new EarthManager();

    protected SatelliteSkyRenderer() {
    }

    @Override
    public void render(GCWorldRenderContext context) {
        context.profiler().push("satellite_sky_renderer");
        RenderSystem.disableBlend();
        RenderSystem.depthMask(false);

        float partialTicks = context.tickCounter().getGameTimeDeltaPartialTick(true);
        ResourceKey<CelestialBody<?, ?>> parent = parentBody(context.world());
        boolean aboveEarth = GCCelestialBodies.EARTH.equals(parent);
        PoseStack matrices = new PoseStack();
        matrices.mulPose(context.positionMatrix());
        Tesselator tesselator = Tesselator.getInstance();

        context.profiler().push("stars");
        matrices.pushPose();
        matrices.mulPose(Axis.ZP.rotationDegrees(context.world().getTimeOfDay(partialTicks) * 360.0f));

        this.starManager.render(matrices, context.projectionMatrix(), context.world(), partialTicks);

        matrices.popPose();
        context.profiler().pop();

        context.profiler().push("sun");
        matrices.pushPose();

        matrices.mulPose(Axis.ZP.rotationDegrees(context.world().getTimeOfDay(partialTicks) * 360.0f));

        Matrix4f matrix = matrices.last().pose();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, Constant.CelestialBody.SOL_FROM_MOON);
        float size = 6.0F;
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(matrix, -size, 100.0F, -size).setUv(1.0F, 0.0F)
                .addVertex(matrix, size, 100.0F, -size).setUv(0.0F, 0.0F)
                .addVertex(matrix, size, 100.0F, size).setUv(0.0F, 1.0F)
                .addVertex(matrix, -size, 100.0F, size).setUv(1.0F, 1.0F);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        context.profiler().pop();
        context.profiler().push("moon");

        if (aboveEarth) {
            RenderSystem.setShaderTexture(0, Constant.Skybox.MOON_PHASES);
            size = 6.0F;
            final float phase = context.world().getMoonPhase();
            final int u = (int) (phase % 4);
            final int v = (int) (phase / 4 % 2);
            final float u0 = (u + 0.375F) / 4.0F;
            final float u1 = (u + 0.625F) / 4.0F;
            final float v0 = (v + 0.375F) / 2.0F;
            final float v1 = (v + 0.625F) / 2.0F;
            buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            buffer.addVertex(matrix, -size, -100.0F, size).setUv(u0, v1)
                    .addVertex(matrix, size, -100.0F, size).setUv(u0, v0)
                    .addVertex(matrix, size, -100.0F, -size).setUv(u1, v0)
                    .addVertex(matrix, -size, -100.0F, -size).setUv(u1, v1);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }

        matrices.popPose();
        context.profiler().pop();

        context.profiler().push("planet");
        if (aboveEarth) {
            float light = Mth.clamp(Mth.cos(context.world().getTimeOfDay(partialTicks) * Mth.TWO_PI) * 2.0F + 1.5F, 0.5F, 1.0F);
            RenderSystem.setShaderColor(light, light, light, 1.0F);
            this.earthManager.render(matrices, context.world(), context.camera().getPosition().y() + 2048.0D, partialTicks, context.camera());
        } else if (parent != null) {
            renderPlanet(context, parent, partialTicks);
        }
        context.profiler().pop();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        context.profiler().pop();
    }

    private static @Nullable ResourceKey<CelestialBody<?, ?>> parentBody(ClientLevel level) {
        var station = level.galacticraft$getCelestialBody();
        if (station == null) return null;
        return station.value().<CelestialBody<?, ?>>parent().orElse(null);
    }

    private static void renderPlanet(GCWorldRenderContext context, ResourceKey<CelestialBody<?, ?>> parent, float partialTicks) {
        ClientLevel level = context.world();
        var shader = GCRenderTypes.getSpacePlanetShader();
        var planet = SpaceTravel.bodies(level.registryAccess()).stream().filter(body -> body.body().equals(parent)).findFirst().orElse(null);
        if (shader == null || planet == null) return;

        // The near face fills as much of the view as Earth does.
        double depth = PLANET_RADIUS / EarthManager.apparentSize(context.camera().getPosition().y() + 2048.0D);
        var below = new SpaceTravel.Destination(parent, new Vec3(0, -PLANET_RADIUS - depth, 0), PLANET_RADIUS, planet.texture(), SpaceTravel.Spin.NONE);
        String name = parent.location().getNamespace().equals(Constant.MOD_ID) ? parent.location().getPath() : "addon";
        double angle = level.getTimeOfDay(partialTicks) * Math.PI * 2.0;
        Vec3 sun = new Vec3(-Math.sin(angle), Math.cos(angle), 0);

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        FogRenderer.setupNoFog();
        var previous = RenderSystem.getShader();
        RenderSystem.setShader(() -> shader);
        shader.safeGetUniform("ViewMat").set(context.positionMatrix());
        shader.safeGetUniform("HorizonFade").set(0F);
        shader.safeGetUniform("Opacity").set(1F);
        shader.safeGetUniform("AmbientLight").set(PLANET_AMBIENT);
        try {
            // Turned so a side of the planet faces the station instead of its pole.
            SolarSystemSkyRenderer.renderBody(shader, below, Vec3.ZERO, name, (float) (SpaceTravel.days(level, partialTicks) % 10),
                    new Matrix3d().rotateZ(Math.PI / 2), sun);
        } finally {
            shader.safeGetUniform("AmbientLight").set(.009F);
            RenderSystem.setShader(() -> previous);
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
        }
    }
}

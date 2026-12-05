package dev.galacticraft.mod.client.render;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Iris disables color and depth writes for every shader it does not know while its pack renders the world,
 * which hides all of Galacticraft's sky shaders, and it hands vanilla's sky draws to the pack's own sky
 * programs, which repaint them. Iris leaves a framebuffer of our own alone, so under a pack the sky is drawn
 * there exactly as it is without one and then copied into the pack's main color buffer, where its sky
 * programs would have written. The pack still adds its fog, clouds, bloom and tone mapping on top.
 */
public final class ShaderPackSkyLayer {
    private static @Nullable TextureTarget target;
    private static boolean framing, used, drawing, replacesSky;
    private static int packFramebuffer;

    private ShaderPackSkyLayer() {}

    public static boolean isDrawing() {
        return drawing;
    }

    public static void frame(Runnable pass) {
        if (framing || !ShaderPackCompat.isActive()) {
            pass.run();
            return;
        }
        framing = true;
        try {
            pass.run();
        } finally {
            framing = false;
            if (used) composite();
            used = false;
        }
    }

    public static void sky(Runnable draw) {
        draw(draw, true);
    }

    public static void overlay(Runnable draw) {
        draw(draw, false);
    }

    private static void draw(Runnable draw, boolean replace) {
        if (drawing || !ShaderPackCompat.isActive() || GCRenderTypes.getSkyLayerShader() == null) {
            draw.run();
            return;
        }
        if (!framing) {
            frame(() -> draw(draw, replace));
            return;
        }
        if (!used) begin(replace);
        target.bindWrite(true);
        Object phase = ShaderPackCompat.leaveSkyPhase();
        // Vanilla's sky draws with whatever shader is current, which Iris resolved to one of its own.
        RenderSystem.setShader(GameRenderer::getPositionShader);
        drawing = true;
        try {
            draw.run();
        } finally {
            drawing = false;
            ShaderPackCompat.restorePhase(phase);
        }
    }

    private static void begin(boolean replace) {
        packFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        var main = Minecraft.getInstance().getMainRenderTarget();
        if (target == null) {
            target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        } else if (target.width != main.width || target.height != main.height) {
            target.resize(main.width, main.height, Minecraft.ON_OSX);
        }
        if (replace) {
            // Vanilla clears to the fog color before drawing a sky.
            float[] clear = new float[4];
            GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE, clear);
            target.setClearColor(clear[0], clear[1], clear[2], 1.0F);
        } else {
            target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        }
        target.clear(Minecraft.ON_OSX);
        replacesSky = replace;
        used = true;
    }

    private static void composite() {
        var main = Minecraft.getInstance().getMainRenderTarget();
        // Our target is still the last one bound through RenderTarget, so Iris lets the copy shader run.
        if (!ShaderPackCompat.bindPackColorTarget()) GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, packFramebuffer);
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        if (replacesSky) {
            RenderSystem.disableBlend();
        } else {
            // Overlays were blended onto transparent black, which leaves premultiplied color behind.
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GCRenderTypes::getSkyLayerShader);
        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        buffer.addVertex(0, 0, 0).addVertex(1, 0, 0).addVertex(1, 1, 0).addVertex(0, 1, 0);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        // Tell Iris the main target is current again, then put back the framebuffer its sky pass had bound.
        main.bindWrite(true);
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, packFramebuffer);
    }
}

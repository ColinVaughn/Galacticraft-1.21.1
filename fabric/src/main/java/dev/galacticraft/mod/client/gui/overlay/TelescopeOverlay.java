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

package dev.galacticraft.mod.client.gui.overlay;

import dev.galacticraft.mod.client.render.dimension.SurfaceCelestialRenderer;
import dev.galacticraft.mod.client.telescope.TelescopeView;
import dev.galacticraft.mod.content.TelescopeObservations;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public final class TelescopeOverlay {
    private static final int RETICLE = 0xB0E8F4FF;
    private static final int TEXT = 0xFFE8F4FF;
    private static final int DIM = 0xFF8FA3B5;

    private TelescopeOverlay() {
    }

    public static void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
        if (!TelescopeView.isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        float partialTick = delta.getGameTimeDeltaPartialTick(true);
        int width = graphics.guiWidth(), height = graphics.guiHeight();
        // Stays centered on the line of sight; shrinks instead to clear the text and hotbar.
        int bottom = 46;
        int cx = width / 2, cy = height / 2;
        int radius = Math.max(40, Math.min(width / 2 - 8, cy - bottom));
        Font font = mc.font;

        for (int y = 0; y < height; y++) {
            int dy = y - cy;
            if (Math.abs(dy) >= radius) {
                graphics.fill(0, y, width, y + 1, 0xFF000000);
                continue;
            }
            int half = (int) Math.sqrt((double) radius * radius - (double) dy * dy);
            graphics.fill(0, y, cx - half, y + 1, 0xFF000000);
            graphics.fill(cx + half, y, width, y + 1, 0xFF000000);
            graphics.fill(cx - half, y, cx - half + 3, y + 1, 0x80000000);
            graphics.fill(cx + half - 3, y, cx + half, y + 1, 0x80000000);
        }

        int gap = 6, arm = radius - 8;
        graphics.fill(cx - arm, cy, cx - gap, cy + 1, RETICLE);
        graphics.fill(cx + gap, cy, cx + arm, cy + 1, RETICLE);
        graphics.fill(cx, cy - arm, cx + 1, cy - gap, RETICLE);
        graphics.fill(cx, cy + gap, cx + 1, cy + arm, RETICLE);
        for (int tick = 1; tick <= 4; tick++) {
            int r = arm * tick / 5;
            graphics.fill(cx - r, cy - 2, cx - r + 1, cy + 3, RETICLE);
            graphics.fill(cx + r, cy - 2, cx + r + 1, cy + 3, RETICLE);
            graphics.fill(cx - 2, cy - r, cx + 3, cy - r + 1, RETICLE);
            graphics.fill(cx - 2, cy + r, cx + 3, cy + r + 1, RETICLE);
        }

        String zoom = String.format("%.0f×", TelescopeView.zoom());
        graphics.drawString(font, zoom, cx + radius - font.width(zoom) - 12, cy - radius + 14, TEXT, false);

        drawSighting(graphics, mc, font, partialTick, cx, cy, radius);

        drawMarkers(graphics, mc, font, partialTick, cx, cy, radius);
        if (mc.level.getStarBrightness(partialTick) < 0.2F && mc.level.dimensionType().hasSkyLight()
                && mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            graphics.drawCenteredString(font, Component.translatable(Translations.Telescope.DAYLIGHT), cx, cy - radius / 3, 0xFFFFD27A);
        }

        MutableComponent log = Component.translatable(Translations.Telescope.LOG).withStyle(ChatFormatting.GRAY);
        for (String name : TelescopeObservations.BODIES) {
            ResourceLocation body = TelescopeObservations.body(name);
            boolean done = TelescopeView.observed().contains(body);
            log.append(Component.literal("  "));
            log.append(TelescopeView.bodyName(body).copy().withStyle(done ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        }
        graphics.drawCenteredString(font, log, cx, 4, TEXT);
        Component message = TelescopeView.message();
        graphics.drawCenteredString(font, message != null ? message : Component.translatable(Translations.Telescope.HELP), cx, 15, DIM);

        float glare = TelescopeView.glare(partialTick);
        if (glare > 0.0F) {
            int alpha = (int) (Math.min(1.0F, glare) * 235.0F);
            graphics.fill(0, 0, width, height, alpha << 24 | 0xFFF6D8);
        }
    }

    private static void drawSighting(GuiGraphics graphics, Minecraft mc, Font font, float partialTick, int cx, int cy, int radius) {
        SurfaceCelestialRenderer.Sighting sighting = TelescopeView.target() != null
                ? TelescopeView.find(SurfaceCelestialRenderer.sightings(mc.level, partialTick), TelescopeView.target())
                : TelescopeView.pointedAt(mc.level, mc.player, partialTick);
        if (sighting == null) return;
        ResourceLocation body = sighting.body().location();
        MutableComponent name = TelescopeView.bodyName(body).copy();
        if (TelescopeView.target() != null) {
            name = Component.translatable(Translations.Telescope.TRACKING_LABEL, name);
        }
        graphics.drawCenteredString(font, name, cx, cy + radius / 3, TEXT);
        double size = Double.isNaN(sighting.trueDiameterDegrees()) ? sighting.diameterDegrees() : sighting.trueDiameterDegrees();
        graphics.drawCenteredString(font, Component.literal(apparentSize(size)), cx, cy + radius / 3 + 11, DIM);
        if (TelescopeView.target() != null && !TelescopeView.observed().contains(body) && TelescopeObservations.observable(body)) {
            int barWidth = 80;
            int left = cx - barWidth / 2, top = cy + radius / 3 + 24;
            graphics.fill(left, top, left + barWidth, top + 3, 0x80303A44);
            graphics.fill(left, top, left + (int) (barWidth * TelescopeView.observeProgress()), top + 3, 0xFF9FE0FF);
            if (TelescopeView.zoom() < TelescopeView.OBSERVE_ZOOM) {
                graphics.drawCenteredString(font, Component.translatable(Translations.Telescope.ZOOM_TO_OBSERVE,
                        String.format("%.0f×", TelescopeView.OBSERVE_ZOOM)), cx, top + 6, DIM);
            }
        } else if (TelescopeView.observed().contains(body)) {
            graphics.drawCenteredString(font, Component.translatable(Translations.Telescope.ALREADY_LOGGED), cx, cy + radius / 3 + 24, DIM);
        }
    }

    private static void drawMarkers(GuiGraphics graphics, Minecraft mc, Font font, float partialTick, int cx, int cy, int radius) {
        net.minecraft.world.phys.Vec3 look = mc.player.getViewVector(partialTick);
        net.minecraft.world.phys.Vec3 right = look.cross(new net.minecraft.world.phys.Vec3(0, 1, 0));
        if (right.lengthSqr() < 1.0E-6) right = new net.minecraft.world.phys.Vec3(1, 0, 0);
        right = right.normalize();
        net.minecraft.world.phys.Vec3 up = right.cross(look).normalize();
        double halfFov = Math.toRadians(mc.gameRenderer.getMainCamera() == null ? 35.0
                : mc.options.fov().get() / TelescopeView.magnification() / 2.0);
        double pixelsPerUnit = (graphics.guiHeight() / 2.0) / Math.tan(halfFov);
        java.util.List<int[]> labels = new java.util.ArrayList<>();
        for (var sighting : SurfaceCelestialRenderer.sightings(mc.level, partialTick)) {
            if (sighting.direction().y < -0.03) continue;
            ResourceLocation body = sighting.body().location();
            boolean tracked = body.equals(TelescopeView.target());
            double forward = sighting.direction().dot(look);
            double x = sighting.direction().dot(right), y = sighting.direction().dot(up);
            Component name = sighting.sun() ? Component.translatable("star.galacticraft.sol") : TelescopeView.bodyName(body);
            int color = markerColor(sighting, body);
            if (drawFieldMarker(graphics, font, name, color, tracked, forward, x, y, pixelsPerUnit, cx, cy, radius)) continue;
            drawRimMarker(graphics, font, name, color, labels, forward, x, y, cx, cy, radius);
        }
    }

    private static int markerColor(SurfaceCelestialRenderer.Sighting sighting, ResourceLocation body) {
        return sighting.sun() ? 0xFFFFC46B : TelescopeView.observed().contains(body) ? 0xFF7FD8FF : 0xFFE8F4FF;
    }

    private static boolean drawFieldMarker(GuiGraphics graphics, Font font, Component name, int color, boolean tracked,
                                           double forward, double x, double y, double pixelsPerUnit, int cx, int cy, int radius) {
        if (forward > 0.0) {
            int sx = cx + (int) Math.round(x / forward * pixelsPerUnit);
            int sy = cy - (int) Math.round(y / forward * pixelsPerUnit);
            int dx = sx - cx, dy = sy - cy;
            if (dx * dx + dy * dy < (radius - 6) * (radius - 6)) {
                if (tracked) return true;
                int r = 5;
                graphics.fill(sx - r, sy - r, sx - r + 3, sy - r + 1, color);
                graphics.fill(sx - r, sy - r, sx - r + 1, sy - r + 3, color);
                graphics.fill(sx + r - 2, sy - r, sx + r + 1, sy - r + 1, color);
                graphics.fill(sx + r, sy - r, sx + r + 1, sy - r + 3, color);
                graphics.fill(sx - r, sy + r, sx - r + 3, sy + r + 1, color);
                graphics.fill(sx - r, sy + r - 2, sx - r + 1, sy + r + 1, color);
                graphics.fill(sx + r - 2, sy + r, sx + r + 1, sy + r + 1, color);
                graphics.fill(sx + r, sy + r - 2, sx + r + 1, sy + r + 1, color);
                graphics.drawString(font, name, sx + r + 4, sy - 4, color, false);
                return true;
            }
        }
        return false;
    }

    private static void drawRimMarker(GuiGraphics graphics, Font font, Component name, int color, java.util.List<int[]> labels,
                                      double forward, double x, double y, int cx, int cy, int radius) {
        double angle = Math.atan2(-y, x);
        if (forward <= 0.0 && Math.abs(x) < 1.0E-3 && Math.abs(y) < 1.0E-3) angle = Math.PI / 2;
        int rx = cx + (int) Math.round(Math.cos(angle) * (radius - 10));
        int ry = cy + (int) Math.round(Math.sin(angle) * (radius - 10));
        graphics.fill(rx - 2, ry - 2, rx + 3, ry + 3, color);
        int labelX = Math.cos(angle) > 0.3 ? rx - font.width(name) - 6 : Math.cos(angle) < -0.3 ? rx + 6 : rx - font.width(name) / 2;
        int labelY = Math.sin(angle) > 0.3 ? ry - 12 : Math.sin(angle) < -0.3 ? ry + 6 : ry - 4;
        boolean crowded = false;
        for (int[] other : labels) crowded |= Math.abs(other[0] - labelX) < 40 && Math.abs(other[1] - labelY) < 10;
        if (crowded) return;
        labels.add(new int[]{labelX, labelY});
        graphics.drawString(font, name, labelX, labelY, color & 0xC0FFFFFF, false);
    }

    static String apparentSize(double degrees) {
        if (degrees >= 1.0) return String.format("%.1f°", degrees);
        if (degrees * 60.0 >= 1.0) return String.format("%.1f′", degrees * 60.0);
        return String.format("%.1f″", degrees * 3600.0);
    }
}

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

package dev.galacticraft.mod.client.telescope;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.mod.client.render.dimension.SurfaceCelestialRenderer;
import dev.galacticraft.mod.content.block.special.TelescopeBlock;
import dev.galacticraft.mod.network.c2s.TelescopeObservationPayload;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TelescopeView {
    public static final double MIN_ZOOM = 2.0;
    public static final double MAX_ZOOM = 300.0;
    public static final double OBSERVE_ZOOM = 10.0;
    public static final int OBSERVE_TICKS = 60;
    private static final double REACH_SQR = 5.0 * 5.0;

    private static boolean active;
    private static BlockPos pos = BlockPos.ZERO;
    private static double zoom = 4.0;
    private static final float START_PITCH = -40.0F;
    private static double shownZoom = 1.0;
    @Nullable
    private static ResourceLocation target;
    private static int observeTicks;
    private static float glare;
    private static float prevGlare;
    private static CameraType previousCamera = CameraType.FIRST_PERSON;
    private static final Set<ResourceLocation> observed = new HashSet<>();
    private static final Set<ResourceLocation> sentThisSession = new HashSet<>();
    @Nullable
    private static Component message;
    private static int messageTicks;

    private TelescopeView() {
    }

    public static boolean isActive() {
        return active;
    }

    public static BlockPos pos() {
        return pos;
    }

    public static double magnification() {
        return active ? Math.max(1.0, shownZoom) : 1.0;
    }

    public static double zoom() {
        return zoom;
    }

    @Nullable
    public static ResourceLocation target() {
        return target;
    }

    public static float observeProgress() {
        return Mth.clamp(observeTicks / (float) OBSERVE_TICKS, 0.0F, 1.0F);
    }

    public static Set<ResourceLocation> observed() {
        return observed;
    }

    public static float glare(float partialTick) {
        return Mth.lerp(partialTick, prevGlare, glare);
    }

    @Nullable
    public static Component message() {
        return messageTicks > 0 ? message : null;
    }

    public static void accept(BlockPos at, boolean open, List<ResourceLocation> log) {
        observed.clear();
        observed.addAll(log);
        if (!open) return;
        Minecraft mc = Minecraft.getInstance();
        if (!active) previousCamera = mc.options.getCameraType();
        active = true;
        pos = at;
        target = null;
        observeTicks = 0;
        glare = prevGlare = 0.0F;
        shownZoom = 1.0;
        sentThisSession.clear();
        zoom = 4.0;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        if (mc.player != null && mc.level != null) {
            var state = mc.level.getBlockState(at);
            float yaw = state.hasProperty(TelescopeBlock.FACING) ? state.getValue(TelescopeBlock.FACING).toYRot() : mc.player.getYRot();
            mc.player.setYRot(yaw);
            mc.player.setXRot(START_PITCH);
            mc.player.yRotO = yaw;
            mc.player.xRotO = START_PITCH;
            mc.player.yHeadRot = yaw;
        }
        flash(Component.translatable(Translations.Telescope.HELP));
    }

    public static void stop(@Nullable Component why) {
        if (!active) return;
        active = false;
        target = null;
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(previousCamera);
        if (why != null && mc.player != null) mc.player.displayClientMessage(why, true);
    }

    public static boolean scroll(double amount) {
        if (!active || amount == 0.0) return false;
        zoom = Mth.clamp(zoom * Math.pow(1.25, amount), MIN_ZOOM, MAX_ZOOM);
        return true;
    }

    public static double sensitivityScale() {
        if (!active) return 1.0;
        return target != null ? 0.0 : 1.0 / magnification();
    }

    public static void clientTick() {
        prevGlare = glare;
        if (messageTicks > 0) messageTicks--;
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || !(level.getBlockState(pos).getBlock() instanceof TelescopeBlock)
                || player.distanceToSqr(Vec3.atCenterOf(pos)) > REACH_SQR) {
            stop(null);
            return;
        }
        if (mc.options.keyShift.isDown()) {
            stop(null);
            return;
        }
        if (mc.screen != null) return;
        shownZoom += (zoom - shownZoom) * 0.35;

        List<SurfaceCelestialRenderer.Sighting> sky = SurfaceCelestialRenderer.sightings(level, 1.0F);
        Vec3 look = player.getViewVector(1.0F);
        if (target != null) track(player, sky, look);
        else observeTicks = 0;

        boolean sunInView = false;
        double halfField = mc.options.fov().get() / magnification() / 2.0;
        for (var sighting : sky) {
            if (sighting.sun() && angle(look, sighting.direction()) < halfField + sighting.diameterDegrees() / 2.0) sunInView = true;
        }
        glare = sunInView && magnification() >= 3.0 ? glare + 0.12F : Math.max(0.0F, glare - 0.08F);
        if (glare >= 1.0F) {
            glare = 1.0F;
            player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.6F, 1.6F);
            stop(Component.translatable(Translations.Telescope.SUN_WARNING));
        }
    }

    private static void track(LocalPlayer player, List<SurfaceCelestialRenderer.Sighting> sky, Vec3 look) {
        SurfaceCelestialRenderer.Sighting sighting = find(sky, target);
        if (sighting == null || sighting.direction().y < -0.03) {
            target = null;
            observeTicks = 0;
            flash(Component.translatable(Translations.Telescope.LOST));
            return;
        }
        Vec3 dir = sighting.direction();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) -Math.toDegrees(Math.asin(Mth.clamp(dir.y, -1.0, 1.0)));
        float newYaw = player.getYRot() + Mth.wrapDegrees(yaw - player.getYRot()) * 0.35F;
        float newPitch = Mth.lerp(0.35F, player.getXRot(), pitch);
        player.setYRot(newYaw);
        player.setXRot(newPitch);
        player.yHeadRot = newYaw;

        if (observed.contains(target) || sentThisSession.contains(target)) return;
        if (magnification() >= OBSERVE_ZOOM && angle(look, dir) < 1.0) {
            if (++observeTicks >= OBSERVE_TICKS) {
                sentThisSession.add(target);
                NetworkManager.sendToServer(new TelescopeObservationPayload(pos, target));
                player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.8F, 1.2F);
                flash(Component.translatable(Translations.Telescope.LOGGED, bodyName(target)));
            }
        } else {
            observeTicks = 0;
        }
    }

    public static void onAttack() {
        Minecraft mc = Minecraft.getInstance();
        if (active && mc.level != null && mc.player != null) toggleLock(mc.level, mc.player);
    }

    private static void toggleLock(ClientLevel level, LocalPlayer player) {
        if (target != null) {
            target = null;
            observeTicks = 0;
            flash(Component.translatable(Translations.Telescope.RELEASED));
            return;
        }
        SurfaceCelestialRenderer.Sighting best = pointedAt(level, player, 1.0F);
        if (best == null) {
            flash(Component.translatable(Translations.Telescope.NOTHING));
            return;
        }
        target = best.body().location();
        observeTicks = 0;
        flash(Component.translatable(Translations.Telescope.TRACKING, bodyName(target)));
    }

    @Nullable
    public static SurfaceCelestialRenderer.Sighting pointedAt(ClientLevel level, LocalPlayer player, float partialTick) {
        Vec3 look = player.getViewVector(partialTick);
        double field = Minecraft.getInstance().options.fov().get() / magnification() / 2.0;
        SurfaceCelestialRenderer.Sighting best = null;
        double bestAngle = Double.MAX_VALUE;
        for (var sighting : SurfaceCelestialRenderer.sightings(level, partialTick)) {
            if (sighting.sun() || sighting.direction().y < -0.03) continue;
            double angle = angle(look, sighting.direction());
            if (angle < field && angle < bestAngle) {
                best = sighting;
                bestAngle = angle;
            }
        }
        return best;
    }

    @Nullable
    public static SurfaceCelestialRenderer.Sighting find(List<SurfaceCelestialRenderer.Sighting> sky, @Nullable ResourceLocation body) {
        if (body == null) return null;
        for (var sighting : sky) if (sighting.body().location().equals(body)) return sighting;
        return null;
    }

    public static Component bodyName(ResourceLocation body) {
        return Component.translatable((body.getPath().equals("sol") ? "star." : "planet.") + body.getNamespace() + "." + body.getPath());
    }

    private static void flash(Component text) {
        message = text;
        messageTicks = 60;
    }

    /** Normalizes both: the float-trig view vector is off unit length by enough to exceed the field at high zoom. */
    static double angle(Vec3 a, Vec3 b) {
        return Math.toDegrees(Math.acos(Mth.clamp(a.normalize().dot(b.normalize()), -1.0, 1.0)));
    }
}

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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.particle.VolcanicEmberParticle;
import dev.galacticraft.mod.client.particle.VolcanicPlumeParticle;
import dev.galacticraft.mod.client.render.dimension.SpaceflightTransition;
import dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes;
import dev.galacticraft.mod.content.entity.venus.LavaBombEntity;
import dev.galacticraft.mod.util.DimensionTime;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.volcano.VenusVolcanoManager;
import dev.galacticraft.mod.world.dimension.volcano.VolcanoPhase;
import dev.galacticraft.mod.world.gen.feature.VolcanoOutpost;
import dev.galacticraft.mod.world.gen.volcano.VolcanoField;
import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import dev.galacticraft.mod.world.gen.volcano.VolcanoSite;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/** Run with {@code gradlew :fabric:runClient -PvolcanoClientTest -Prei=false -Pastrocraft=false}. */
public final class VolcanoClientTest implements ClientModInitializer {
    private static final int SETTLE_TICKS = 260;

    private record Shot(String name, VolcanoSite volcano, Vec3 eye, Vec3 target, boolean night, boolean erupting, int holdTicks) {
    }

    private final List<Shot> shots = new ArrayList<>();
    private VolcanoSite site;
    private VolcanoSite strato;
    private int stage, shot, ticks, timeout;
    private int plumeParticles, emberParticles, bombsSeen, lightningSeen;
    private boolean sawErupting;
    private Field particles;

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("galacticraft.volcano.client-test")) ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (++timeout > 12000) throw new AssertionError("Volcano check timed out in stage " + stage + ", shot " + shot);
        if (stage >= 2 && client.screen instanceof PauseScreen) client.setScreen(null);
        if (client.getOverlay() != null || SpaceflightTransition.isActive()) return;
        if (stage == 0) {
            if (client.screen == null) return;
            stage = 1;
            org.lwjgl.glfw.GLFW.glfwHideWindow(client.getWindow().getWindow());
            org.lwjgl.glfw.GLFW.glfwSetWindowSize(client.getWindow().getWindow(), 1280, 720);
            client.options.renderDistance().set(14);
            client.options.simulationDistance().set(12);
            client.options.particles().set(ParticleStatus.ALL);
            client.options.pauseOnLostFocus = false;
            client.options.hideGui = true;
            client.options.tutorialStep = TutorialSteps.NONE;
            client.createWorldOpenFlows().createFreshLevel("volcano-" + System.currentTimeMillis(),
                    new LevelSettings("Volcano Check", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(73, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions(), client.screen);
            return;
        }
        if (client.player == null || client.level == null || client.getSingleplayerServer() == null) return;
        if (stage == 1) {
            if (client.screen != null) return;
            client.options.setCameraType(CameraType.FIRST_PERSON);
            ServerLevel venus = client.getSingleplayerServer().getLevel(GCDimensions.VENUS);
            if (venus == null) throw new AssertionError("The integrated server has no Venus");
            this.site = pickShieldWithOutpost(VolcanoField.forLevel(venus));
            this.strato = pickStratoNear(VolcanoField.forLevel(venus), site);
            planShots();
            Constant.LOGGER.info("VOLCANO CLIENT TEST using {} (vent {})", site, site.ventPos());
            stage = 2;
            goTo(client, shots.get(0));
            return;
        }
        if (stage != 2) return;

        Shot current = shots.get(shot);
        if (!client.level.dimension().equals(GCDimensions.VENUS) || client.screen != null) return;
        if (client.player.position().distanceTo(current.eye.subtract(0, client.player.getEyeHeight(), 0)) > 2.0) return;
        aim(client, current);
        if (current.erupting) observe(client);
        if (++ticks < current.holdTicks) return;

        Screenshot.grab(client.gameDirectory, "volcano-" + current.name + ".png", client.getMainRenderTarget(), ignored -> {});
        Constant.LOGGER.info("VOLCANO SHOT {}: plume particles {}, ember particles {}, bombs seen {}, blasts {}, lightning {}, client volcanoes {}",
                current.name, plumeParticles, emberParticles, bombsSeen, ClientVolcanoes.blastsSeen(), lightningSeen, ClientVolcanoes.volcanoes().size());
        if (++shot < shots.size()) {
            ticks = 0;
            goTo(client, shots.get(shot));
            return;
        }

        List<String> failures = new ArrayList<>();
        if (!sawErupting) failures.add("the client never heard the volcano was erupting");
        if (plumeParticles < 200) failures.add("only " + plumeParticles + " plume particles rendered during the eruption");
        if (emberParticles < 50) failures.add("only " + emberParticles + " fountain embers rendered");
        if (bombsSeen < 3) failures.add("only " + bombsSeen + " lava bombs reached the client");
        if (ClientVolcanoes.blastsSeen() < 3) failures.add("only " + ClientVolcanoes.blastsSeen() + " eruption blasts reached the client");
        if (lightningSeen < 1) failures.add("no plume lightning reached the client");
        if (!failures.isEmpty()) throw new AssertionError("Volcano check failed: " + String.join("; ", failures));
        Constant.LOGGER.info("VOLCANO CLIENT CHECK PASSED");
        client.stop();
        stage = 3;
    }

    private static VolcanoSite pickShieldWithOutpost(VolcanoField field) {
        VolcanoSite best = null;
        double bestD = Double.MAX_VALUE;
        for (VolcanoSite candidate : field.eruptiveSitesNear(0, 0, 8000)) {
            if (candidate.kind != VolcanoKind.SHIELD || VolcanoOutpost.origin(candidate) == null) continue;
            double d = Math.hypot(candidate.cx, candidate.cz);
            if (d < bestD) {
                bestD = d;
                best = candidate;
            }
        }
        if (best == null) throw new AssertionError("No giant volcano with an outpost within 8000 blocks");
        return best;
    }

    private static VolcanoSite pickStratoNear(VolcanoField field, VolcanoSite shield) {
        VolcanoSite best = null;
        double bestD = Double.MAX_VALUE;
        for (VolcanoSite candidate : field.eruptiveSitesNear(shield.cx, shield.cz, 4000)) {
            if (candidate.kind != VolcanoKind.STRATO) continue;
            double d = Math.hypot(candidate.cx - shield.cx, candidate.cz - shield.cz);
            if (d < bestD) {
                bestD = d;
                best = candidate;
            }
        }
        if (best == null) throw new AssertionError("No stratovolcano within 4000 blocks of the shield");
        return best;
    }

    private void planShots() {
        Vec3 vent = Vec3.atCenterOf(site.ventPos());
        BlockPos outpost = VolcanoOutpost.origin(site);
        double ax = site.cx - outpost.getX(), az = site.cz - outpost.getZ();
        double len = Math.hypot(ax, az);
        ax /= len;
        az /= len;
        Vec3 far = new Vec3(site.cx + ax * site.radius * 0.72, vent.y + 25, site.cz + az * site.radius * 0.72);
        Vec3 rim = new Vec3(site.cx + ax * site.rimR * 0.7, vent.y + 38, site.cz + az * site.rimR * 0.7);
        double groundAtOutpost = site.height(outpost.getX() + 0.5, outpost.getZ() + 0.5);
        Vec3 outpostTarget = new Vec3(outpost.getX() + 0.5, groundAtOutpost + 2, outpost.getZ() + 0.5);
        Vec3 outpostEye = new Vec3(outpost.getX() - ax * 16 + az * 10, groundAtOutpost + 9, outpost.getZ() - az * 16 - ax * 10);
        Vec3 summit = vent.add(0, 10, 0);
        shots.add(new Shot("quiet-flank", site, far, summit, false, false, SETTLE_TICKS * 2));
        shots.add(new Shot("eruption-day", site, far, summit.add(0, 25, 0), false, true, 320));
        Vec3 afar = new Vec3(site.cx + ax * site.radius * 2.2, 150, site.cz + az * site.radius * 2.2);
        shots.add(new Shot("plume-from-afar", site, afar, summit.add(0, 40, 0), false, true, 160));
        shots.add(new Shot("eruption-night", site, far, summit.add(0, 25, 0), true, true, 120));
        shots.add(new Shot("vent-closeup", site, rim, vent, true, true, 200));
        Vec3 stratoVent = Vec3.atCenterOf(strato.ventPos());
        double sx = 1.0, sz = 0.35;
        double sl = Math.hypot(sx, sz);
        sx /= sl;
        sz /= sl;
        double nearR = strato.radius * 1.15;
        // height() is NaN off the cone; sample well inside the foot.
        double footY = strato.height(strato.cx - sx * strato.radius * 0.6, strato.cz - sz * strato.radius * 0.6);
        if (Double.isNaN(footY)) footY = stratoVent.y - 60;
        Vec3 stratoEye = new Vec3(strato.cx - sx * nearR, footY + 10, strato.cz - sz * nearR);
        shots.add(new Shot("strato-blast", strato, stratoEye, stratoVent.add(0, 45, 0), false, true, 520));
        double farR = strato.radius * 3.2;
        Vec3 stratoFar = new Vec3(strato.cx - sx * farR, stratoVent.y - 30, strato.cz - sz * farR);
        shots.add(new Shot("strato-from-plains", strato, stratoFar, stratoVent.add(0, 70, 0), false, true, 260));
        shots.add(new Shot("outpost", site, outpostEye, outpostTarget, false, false, SETTLE_TICKS));
    }

    private void goTo(Minecraft client, Shot shot) {
        boolean first = this.shot == 0;
        client.getSingleplayerServer().execute(() -> {
            ServerLevel venus = client.getSingleplayerServer().getLevel(GCDimensions.VENUS);
            venus.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, venus.getServer());
            venus.setDayTime(DimensionTime.sameTimeOfDay(shot.night ? 18000 : 6000, DimensionTime.dayLength(venus)));
            var player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.teleportTo(venus, shot.eye.x, shot.eye.y - player.getEyeHeight(), shot.eye.z, 0.0F, 0.0F);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            Vec3 at = new Vec3(shot.volcano.cx, 0, shot.volcano.cz);
            if (first) VenusVolcanoManager.force(venus, at, VolcanoPhase.DORMANT);
            if (shot.erupting && currentPhase(venus, shot.volcano) != VolcanoPhase.ERUPTING) {
                VenusVolcanoManager.force(venus, at, VolcanoPhase.ERUPTING);
            }
            if (!shot.erupting && !first) VenusVolcanoManager.force(venus, at, VolcanoPhase.DORMANT);
        });
    }

    private static VolcanoPhase currentPhase(ServerLevel venus, VolcanoSite volcano) {
        var eruption = dev.galacticraft.mod.world.dimension.volcano.VenusVolcanoState.get(venus).get(volcano.id);
        return eruption == null ? VolcanoPhase.DORMANT : eruption.phase();
    }

    /** Server-side rotations don't reach the client, so this runs every tick. */
    private static void aim(Minecraft client, Shot shot) {
        Vec3 d = shot.target.subtract(shot.eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        client.player.setYRot(yaw);
        client.player.setXRot(pitch);
        client.player.yRotO = yaw;
        client.player.xRotO = pitch;
        client.player.setDeltaMovement(Vec3.ZERO);
    }

    @SuppressWarnings("unchecked")
    private void observe(Minecraft client) {
        if (ClientVolcanoes.volcanoes().stream().anyMatch(e -> e.id() == site.id && e.phase() == VolcanoPhase.ERUPTING.id())) sawErupting = true;
        try {
            if (particles == null) {
                particles = ParticleEngine.class.getDeclaredField("particles");
                particles.setAccessible(true);
            }
            int plume = 0, embers = 0;
            for (Queue<Particle> queue : ((Map<ParticleRenderType, Queue<Particle>>) particles.get(client.particleEngine)).values()) {
                for (Particle particle : queue) {
                    if (particle instanceof VolcanicPlumeParticle) plume++;
                    else if (particle instanceof VolcanicEmberParticle) embers++;
                }
            }
            plumeParticles = Math.max(plumeParticles, plume);
            emberParticles = Math.max(emberParticles, embers);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not read the particle engine", e);
        }
        int bombs = 0;
        int bolts = 0;
        for (var entity : client.level.entitiesForRendering()) {
            if (entity instanceof LavaBombEntity) bombs++;
            else if (entity instanceof net.minecraft.world.entity.LightningBolt) bolts++;
        }
        bombsSeen = Math.max(bombsSeen, bombs);
        if (bolts > 0) lightningSeen++;
    }
}

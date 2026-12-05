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

package dev.galacticraft.mod.client.render.dimension.volcano;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.client.particle.VolcanicEmberParticle;
import dev.galacticraft.mod.client.particle.VolcanicPlumeParticle;
import dev.galacticraft.mod.network.s2c.VolcanoBlastPayload;
import dev.galacticraft.mod.network.s2c.VolcanoSyncPayload;
import dev.galacticraft.mod.particle.GCParticleTypes;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.volcano.VolcanoPhase;
import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ClientVolcanoes {
    /** Blocks per tick. */
    private static final double SOUND_SPEED = 17.0;

    private static volatile List<VolcanoSyncPayload.Entry> volcanoes = List.of();
    private static final List<Boom> BOOMS = new ArrayList<>();
    private static float tremor, prevTremor;
    private static float kick, prevKick;
    private static float gloom, prevGloom;
    private static int blastsSeen;

    private record Boom(double x, double z, float power, float radius, boolean strato, int[] delay) {
    }

    private ClientVolcanoes() {
    }

    public static void accept(VolcanoSyncPayload payload) {
        volcanoes = List.copyOf(payload.volcanoes());
    }

    public static List<VolcanoSyncPayload.Entry> volcanoes() {
        return volcanoes;
    }

    public static int blastsSeen() {
        return blastsSeen;
    }

    public static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Player player = mc.player;
        prevTremor = tremor;
        prevKick = kick;
        prevGloom = gloom;
        if (level == null || player == null || level.dimension() != GCDimensions.VENUS) {
            volcanoes = List.of();
            BOOMS.clear();
            tremor = kick = gloom = 0.0F;
            return;
        }
        if (mc.isPaused()) return;
        RandomSource random = level.random;
        float target = 0.0F;
        float gloomTarget = 0.0F;
        for (VolcanoSyncPayload.Entry e : volcanoes) {
            VolcanoPhase phase = VolcanoPhase.byId(e.phase());
            VolcanoKind kind = VolcanoKind.byId(e.kind());
            double dx = e.x() + 0.5 - player.getX();
            double dz = e.z() + 0.5 - player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            emitPlume(mc.particleEngine, e, phase, kind, dist, random);
            if (phase == VolcanoPhase.ERUPTING && dist < 900) emitFountain(mc.particleEngine, e, kind, dist, random, level.getGameTime());
            playRumbles(mc, player, e, phase, dx, dz, dist, random);
            if (phase == VolcanoPhase.ERUPTING) {
                // The umbrella runs downwind (+x), so the gloom reaches much further on that side.
                boolean downwind = player.getX() > e.x() - e.radius() * 0.3;
                float reach = e.radius() * (downwind ? 1.6F : 0.9F);
                float g = e.intensity() * (float) Mth.clamp(1.0 - dist / reach, 0.0, 1.0) * (kind == VolcanoKind.SHIELD ? 0.5F : 1.0F);
                gloomTarget = Math.max(gloomTarget, g);
                if (g > 0.05F) ashFall(level, player, g, random);
            }
            target = Math.max(target, tremorFrom(e, phase, dist));
        }
        tremor += (target - tremor) * 0.08F;
        gloom += (Mth.clamp(gloomTarget * 1.4F, 0.0F, 1.0F) - gloom) * 0.01F;
        kick *= 0.86F;
        tickBooms(mc, player, random);
    }

    public static void blast(VolcanoBlastPayload blast) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.level.dimension() != GCDimensions.VENUS) return;
        blastsSeen++;
        RandomSource random = mc.level.random;
        ParticleEngine engine = mc.particleEngine;
        boolean strato = VolcanoKind.byId(blast.kind()) == VolcanoKind.STRATO;
        float power = blast.power();
        double x = blast.x() + 0.5, y = blast.y() + 1.5, z = blast.z() + 0.5;
        double dist = Math.hypot(x - player.getX(), z - player.getZ());
        BOOMS.add(new Boom(x, z, power, blast.radius(), strato, new int[]{(int) Math.min(120, dist / SOUND_SPEED)}));
        if (dist > 1600) return;
        boolean far = dist > 500;

        blastBillows(engine, random, x, y, z, strato);
        blastJet(engine, random, x, y, z, strato, power, far);
        if (strato || power >= 1.0F) {
            blastRing(engine, random, x, y, z, power, far);
        }
        int sparks = Math.round((strato ? 110 : 60) * power * (far ? 0.5F : 1.0F));
        float scale = emberScale(dist);
        for (int i = 0; i < sparks; i++) {
            double up = 1.0 + random.nextDouble() * 1.2;
            ember(engine, x, y + 1.0, z, random.nextGaussian() * 0.3, up, random.nextGaussian() * 0.3, scale * (1.0F + random.nextFloat()), 110 + random.nextInt(60));
        }
        for (int i = 0; i < 6; i++) engine.createParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
    }

    private static void blastBillows(ParticleEngine engine, RandomSource random, double x, double y, double z, boolean strato) {
        for (int i = 0; i < (strato ? 6 : 3); i++) {
            VolcanicPlumeParticle ball = billow(engine, x + random.nextGaussian() * 2.0, y + 2.0 + random.nextDouble() * 6.0, z + random.nextGaussian() * 2.0,
                    random.nextGaussian() * 0.05, 0.25 + random.nextDouble() * 0.2, random.nextGaussian() * 0.05);
            if (ball != null) ball.axis(x, z).hot(50).size(7.0F + random.nextFloat() * 5.0F, 2.2F, 160 + random.nextInt(60)).shade(0.25F, 1.1F, 1.0F, 0.9F);
        }
    }

    private static void blastJet(ParticleEngine engine, RandomSource random, double x, double y, double z, boolean strato, float power, boolean far) {
        int jet = Math.round((strato ? 50 : 18) * power * (far ? 0.5F : 1.0F));
        double speed = (strato ? 1.6 : 0.85) * (0.75 + 0.25 * Math.min(power, 1.6F));
        for (int i = 0; i < jet; i++) {
            VolcanicPlumeParticle p = billow(engine, x + random.nextGaussian() * 1.5, y + random.nextDouble() * 3.0, z + random.nextGaussian() * 1.5,
                    random.nextGaussian() * 0.12, speed * (0.7 + random.nextDouble() * 0.6), random.nextGaussian() * 0.12);
            if (p == null) break;
            p.axis(x, z).hot(35 + random.nextInt(25))
                    .size((4.0F + random.nextFloat() * 4.0F) * (far ? 1.5F : 1.0F), 4.0F + random.nextFloat() * 2.0F, 520 + random.nextInt(220));
            if (strato) p.shade(0.13F + random.nextFloat() * 0.16F, 1.1F, 1.0F, 0.9F);
            else p.shade(0.45F + random.nextFloat() * 0.18F, 1.05F, 1.0F, 0.82F);
        }
    }

    private static void blastRing(ParticleEngine engine, RandomSource random, double x, double y, double z, float power, boolean far) {
        int ring = far ? 20 : 40;
        for (int i = 0; i < ring; i++) {
            double a = (i + random.nextDouble() * 0.5) * Math.PI * 2.0 / ring;
            double v = (0.9 + random.nextDouble() * 0.4) * Math.min(power, 1.6F);
            VolcanicPlumeParticle p = billow(engine, x, y + 2.0, z, Math.cos(a) * v, 0.03 + random.nextDouble() * 0.05, Math.sin(a) * v);
            if (p == null) break;
            p.axis(x, z).spread(0.0, 0.94F, 0.6F).size(3.0F + random.nextFloat() * 2.0F, 3.5F, 70 + random.nextInt(40))
                    .shade(0.6F + random.nextFloat() * 0.15F, 1.0F, 0.97F, 0.9F);
        }
    }

    private static void tickBooms(Minecraft mc, Player player, RandomSource random) {
        for (Iterator<Boom> it = BOOMS.iterator(); it.hasNext(); ) {
            Boom boom = it.next();
            if (boom.delay[0]-- > 0) continue;
            it.remove();
            double dx = boom.x - player.getX(), dz = boom.z - player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            float closeness = (float) Mth.clamp(1.0 - dist / (boom.radius * 3.0), 0.0, 1.0);
            kick = Math.max(kick, boom.power * (0.15F + 0.85F * closeness));
            float volume = (float) Mth.clamp(1.0 - dist / 1400.0, 0.15, 1.0);
            playToward(mc, player, dx, dz, dist, SoundEvents.GENERIC_EXPLODE.value(), volume, 0.4F + random.nextFloat() * 0.15F, random);
            playToward(mc, player, dx, dz, dist, SoundEvents.LIGHTNING_BOLT_THUNDER, volume, 0.35F + random.nextFloat() * 0.1F, random);
            if (boom.strato && closeness > 0.3F) {
                playToward(mc, player, dx, dz, dist, SoundEvents.GENERIC_EXPLODE.value(), volume, 0.3F, random);
            }
        }
    }

    private static float tremorFrom(VolcanoSyncPayload.Entry e, VolcanoPhase phase, double dist) {
        float strength = switch (phase) {
            case UNREST -> 0.25F + e.intensity() * 2.0F;
            case ERUPTING -> 0.3F + 0.4F * e.intensity();
            case WANING -> 0.3F * e.intensity();
            default -> 0.0F;
        };
        double reach = e.radius() * 1.6;
        return strength * (float) Mth.clamp(1.0 - dist / reach, 0.0, 1.0);
    }

    private static void emitPlume(ParticleEngine engine, VolcanoSyncPayload.Entry e, VolcanoPhase phase, VolcanoKind kind, double dist, RandomSource random) {
        if (dist > 1600) return;
        boolean strato = kind == VolcanoKind.STRATO;
        boolean far = dist > 500;
        double x = e.x() + 0.5, y = e.y() + 2.0, z = e.z() + 0.5;
        float intensity = e.intensity();
        switch (phase) {
            case DORMANT -> plumeDormant(engine, random, x, y, z);
            case UNREST -> plumeUnrest(engine, random, x, y, z);
            case ERUPTING -> plumeErupting(engine, random, x, y, z, strato, far, intensity);
            case WANING -> plumeWaning(engine, random, x, y, z, intensity);
        }
    }

    private static void plumeDormant(ParticleEngine engine, RandomSource random, double x, double y, double z) {
        if (random.nextInt(8) != 0) return;
        VolcanicPlumeParticle p = billow(engine, x + random.nextGaussian(), y, z + random.nextGaussian(), 0.0, 0.08, 0.0);
        if (p != null) p.spread(0.0, 0.997F, 0.5F).size(1.5F + random.nextFloat(), 4.0F, 240).shade(0.6F, 1.05F, 1.0F, 0.85F);
    }

    private static void plumeUnrest(ParticleEngine engine, RandomSource random, double x, double y, double z) {
        if (random.nextInt(2) != 0) return;
        VolcanicPlumeParticle p = billow(engine, x + random.nextGaussian() * 1.5, y, z + random.nextGaussian() * 1.5,
                random.nextGaussian() * 0.02, 0.12 + random.nextDouble() * 0.06, random.nextGaussian() * 0.02);
        if (p != null) p.spread(0.0, 0.997F, 0.7F).size(2.5F + random.nextFloat() * 1.5F, 4.5F, 320)
                .shade(0.55F + random.nextFloat() * 0.1F, 1.05F, 1.0F, 0.85F);
    }

    private static void plumeErupting(ParticleEngine engine, RandomSource random, double x, double y, double z, boolean strato, boolean far, float intensity) {
        int count = strato ? 2 + Math.round(4 * intensity) : 1 + Math.round(2 * intensity);
        if (far) count = (count + 1) / 2;
        for (int i = 0; i < count; i++) {
            double rise = strato ? (0.9 + random.nextDouble() * 0.6) * (0.6 + 0.4 * intensity) : 0.6 + random.nextDouble() * 0.3;
            VolcanicPlumeParticle p = billow(engine, x + random.nextGaussian() * 2.0, y + random.nextDouble() * 2.0, z + random.nextGaussian() * 2.0,
                    random.nextGaussian() * 0.04, rise, random.nextGaussian() * 0.04);
            if (p == null) return;
            styleEruptionPlume(p, random, x, z, strato, far);
        }
    }

    private static void styleEruptionPlume(VolcanicPlumeParticle p, RandomSource random, double x, double z, boolean strato, boolean far) {
        float size = (strato ? 3.0F + random.nextFloat() * 3.0F : 3.0F + random.nextFloat() * 2.0F) * (far ? 1.5F : 1.0F);
        p.axis(x, z).hot(25 + random.nextInt(20)).size(size, 4.5F + random.nextFloat() * 2.0F, (strato ? 460 : 380) + random.nextInt(200));
        if (strato) p.shade(0.15F + random.nextFloat() * 0.2F, 1.1F, 1.0F, 0.9F);
        else p.spread(0.0015, 0.99F, 0.75F).shade(0.5F + random.nextFloat() * 0.18F, 1.05F, 1.0F, 0.8F);
    }

    private static void plumeWaning(ParticleEngine engine, RandomSource random, double x, double y, double z, float intensity) {
        if (random.nextFloat() > 0.3F + intensity) return;
        VolcanicPlumeParticle p = billow(engine, x + random.nextGaussian() * 1.5, y, z + random.nextGaussian() * 1.5,
                random.nextGaussian() * 0.02, 0.2 + 0.5 * intensity, random.nextGaussian() * 0.02);
        if (p != null) p.axis(x, z).hot(10).size(3.0F + random.nextFloat() * 2.0F, 4.0F, 360)
                .shade(0.3F + random.nextFloat() * 0.15F, 1.08F, 1.0F, 0.9F);
    }

    private static void emitFountain(ParticleEngine engine, VolcanoSyncPayload.Entry e, VolcanoKind kind, double dist, RandomSource random, long time) {
        double x = e.x() + 0.5, y = e.y() + 1.2, z = e.z() + 0.5;
        float scale = emberScale(dist);
        int sparks;
        double minUp, extraUp;
        if (kind == VolcanoKind.SHIELD) {
            sparks = 6 + Math.round(14 * e.intensity());
            minUp = 1.2;
            extraUp = 0.9 * e.intensity();
        } else {
            sparks = time % 40 == 0 ? 15 + Math.round(20 * e.intensity()) : 0;
            minUp = 0.7;
            extraUp = 0.6;
        }
        if (dist > 400) sparks = (sparks + 1) / 2;
        for (int i = 0; i < sparks; i++) {
            ember(engine, x + random.nextGaussian() * 0.8, y, z + random.nextGaussian() * 0.8, random.nextGaussian() * 0.1,
                    minUp + random.nextDouble() * extraUp, random.nextGaussian() * 0.1, scale * (1.0F + random.nextFloat() * 1.5F), 100 + random.nextInt(50));
        }
        if (dist < 200 && random.nextInt(3) == 0) {
            engine.createParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    private static void ashFall(ClientLevel level, Player player, float gloom, RandomSource random) {
        int count = Math.round(20 * gloom);
        for (int i = 0; i < count; i++) {
            ParticleOptions ash = random.nextInt(4) == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH;
            level.addParticle(ash, player.getX() + random.nextGaussian() * 10, player.getY() + 4 + random.nextDouble() * 8,
                    player.getZ() + random.nextGaussian() * 10, 0.0, -0.05, 0.0);
        }
    }

    private static void playRumbles(Minecraft mc, Player player, VolcanoSyncPayload.Entry e, VolcanoPhase phase,
                                    double dx, double dz, double dist, RandomSource random) {
        if (phase != VolcanoPhase.UNREST && phase != VolcanoPhase.ERUPTING) return;
        double hearing = phase == VolcanoPhase.ERUPTING ? 900.0 : 600.0;
        if (dist > hearing || random.nextInt(phase == VolcanoPhase.ERUPTING ? 50 : 70) != 0) return;
        float volume = (float) Mth.clamp((1.0 - dist / hearing) * 1.6, 0.15, 1.0);
        boolean roar = phase == VolcanoPhase.ERUPTING && dist < 250 && random.nextBoolean();
        SoundEvent sound = roar ? SoundEvents.BLAZE_SHOOT : SoundEvents.LIGHTNING_BOLT_THUNDER;
        playToward(mc, player, dx, dz, dist, sound, volume, roar ? 0.5F + random.nextFloat() * 0.1F : 0.3F + random.nextFloat() * 0.15F, random);
    }

    private static void playToward(Minecraft mc, Player player, double dx, double dz, double dist, SoundEvent sound, float volume, float pitch, RandomSource random) {
        double nx = dist < 1.0 ? 0.0 : dx / dist, nz = dist < 1.0 ? 0.0 : dz / dist;
        double sx = player.getX() + nx * 8.0, sy = player.getY() + 2.0, sz = player.getZ() + nz * 8.0;
        mc.getSoundManager().play(new SimpleSoundInstance(sound, SoundSource.AMBIENT, volume, pitch, random, sx, sy, sz));
    }

    @Nullable
    private static VolcanicPlumeParticle billow(ParticleEngine engine, double x, double y, double z, double vx, double vy, double vz) {
        return engine.createParticle(GCParticleTypes.VOLCANIC_PLUME, x, y, z, vx, vy, vz) instanceof VolcanicPlumeParticle p ? p : null;
    }

    private static void ember(ParticleEngine engine, double x, double y, double z, double vx, double vy, double vz, float scale, int life) {
        if (engine.createParticle(GCParticleTypes.VOLCANIC_EMBER, x, y, z, vx, vy, vz) instanceof VolcanicEmberParticle p) {
            p.life(life).scale(scale);
        }
    }

    private static float emberScale(double dist) {
        return (float) Mth.clamp(dist / 45.0, 1.0, 10.0);
    }

    public static float gloom(float partialTick) {
        return Mth.lerp(partialTick, prevGloom, gloom);
    }

    public static void applyTremor(PoseStack pose, float partialTick) {
        if (!Galacticraft.CONFIG.volcanoCameraShake()) return;
        float t = Mth.lerp(partialTick, prevTremor, tremor);
        float k = Mth.lerp(partialTick, prevKick, kick);
        if (t < 0.005F && k < 0.005F) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double time = mc.level.getGameTime() + partialTick;
        float roll = (float) (Math.sin(time * 1.9) * 0.6 + Math.sin(time * 4.3 + 1.3) * 0.4);
        float pitch = (float) (Math.sin(time * 2.7 + 0.4) * 0.5 + Math.sin(time * 5.1) * 0.25);
        float jolt = (float) Math.sin(time * 11.3) * k;
        pose.mulPose(Axis.ZP.rotationDegrees(roll * t * 1.4F + jolt * 2.5F));
        pose.mulPose(Axis.XP.rotationDegrees(pitch * t + (float) Math.sin(time * 9.1 + 0.7) * k * 1.5F));
    }
}

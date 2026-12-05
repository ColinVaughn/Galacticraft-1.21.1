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

package dev.galacticraft.mod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class VolcanicPlumeParticle extends TextureSheetParticle {
    public static final double WIND = 0.0015;
    private static final float[] HOT = {1.0F, 0.52F, 0.22F};

    private float startSize;
    private float endSize;
    private double axisX;
    private double axisZ;
    private int hotTicks;
    private float shadeR, shadeG, shadeB;
    private float opacity = 0.85F;
    private double spreadSpeed = 0.0012;

    protected VolcanicPlumeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.friction = 0.99F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = 220 + this.random.nextInt(160);
        this.axisX = x;
        this.axisZ = z;
        this.startSize = 2.5F + this.random.nextFloat() * 2.0F;
        this.endSize = this.startSize * (3.0F + this.random.nextFloat() * 1.5F);
        shade(0.22F + this.random.nextFloat() * 0.12F, 1.12F, 1.0F, 0.9F);
        this.alpha = 0.0F;
        this.pickSprite(sprites);
    }

    public VolcanicPlumeParticle shade(float shade, float r, float g, float b) {
        this.shadeR = Math.min(1.0F, shade * r);
        this.shadeG = Math.min(1.0F, shade * g);
        this.shadeB = Math.min(1.0F, shade * b);
        this.rCol = this.shadeR;
        this.gCol = this.shadeG;
        this.bCol = this.shadeB;
        return this;
    }

    public VolcanicPlumeParticle axis(double x, double z) {
        this.axisX = x;
        this.axisZ = z;
        return this;
    }

    public VolcanicPlumeParticle hot(int ticks) {
        this.hotTicks = ticks;
        if (ticks > 0) {
            this.rCol = HOT[0];
            this.gCol = HOT[1];
            this.bCol = HOT[2];
        }
        return this;
    }

    public VolcanicPlumeParticle size(float start, float growth, int lifetime) {
        this.startSize = start;
        this.endSize = start * growth;
        this.lifetime = lifetime;
        return this;
    }

    public VolcanicPlumeParticle spread(double speed, float drag, float opacity) {
        this.spreadSpeed = speed;
        this.friction = drag;
        this.opacity = opacity;
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        float life = (float) this.age / this.lifetime;
        this.alpha = Math.min(1.0F, life * 10.0F) * (1.0F - life * life) * this.opacity;
        double ox = this.x - this.axisX, oz = this.z - this.axisZ;
        double r = Math.sqrt(ox * ox + oz * oz);
        if (r < 0.05) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            ox = Math.cos(a);
            oz = Math.sin(a);
            r = 1.0;
        }
        if (this.yd > 0.08) {
            this.xd += ox / r * this.spreadSpeed;
            this.zd += oz / r * this.spreadSpeed;
        } else {
            if (this.spreadSpeed > 0.0) {
                this.yd *= 0.92;
                this.xd += ox / r * this.spreadSpeed * 3.0;
                this.zd += oz / r * this.spreadSpeed * 3.0;
            }
            this.xd += WIND;
        }
        if (this.age < this.hotTicks) {
            float cool = (float) this.age / this.hotTicks;
            cool *= cool;
            this.rCol = HOT[0] + (this.shadeR - HOT[0]) * cool;
            this.gCol = HOT[1] + (this.shadeG - HOT[1]) * cool;
            this.bCol = HOT[2] + (this.shadeB - HOT[2]) * cool;
        } else {
            this.rCol = this.shadeR;
            this.gCol = this.shadeG;
            this.bCol = this.shadeB;
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        int base = super.getLightColor(partialTick);
        if (this.age >= this.hotTicks) return base;
        float glow = 1.0F - (this.age + partialTick) / Math.max(1, this.hotTicks);
        int block = Math.max(base & 0xFFFF, (int) (glow * 15.0F) << 4);
        int sky = Math.max(base >> 16 & 0xFFFF, (int) (glow * 15.0F) << 4);
        return sky << 16 | block;
    }

    @Override
    public float getQuadSize(float partialTick) {
        float life = Math.min(1.0F, (this.age + partialTick) / this.lifetime);
        return this.startSize + (this.endSize - this.startSize) * (float) Math.sqrt(life);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new VolcanicPlumeParticle(level, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}

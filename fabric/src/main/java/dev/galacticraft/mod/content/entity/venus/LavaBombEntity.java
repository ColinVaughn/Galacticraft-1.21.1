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

package dev.galacticraft.mod.content.entity.venus;

import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.particle.GCParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LavaBombEntity extends ThrowableProjectile {
    public static final double GRAVITY = LavaBombBallistics.GRAVITY;
    private static final double DRAG = LavaBombBallistics.DRAG;
    private static final float MAX_BREAKABLE_RESISTANCE = 3.0F;
    private static final ExplosionDamageCalculator WEAK_BLOCKS_ONLY = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
            return state.getBlock().getExplosionResistance() <= MAX_BREAKABLE_RESISTANCE && super.shouldBlockExplode(explosion, level, pos, state, power);
        }
    };

    public LavaBombEntity(EntityType<? extends LavaBombEntity> type, Level level) {
        super(type, level);
    }

    public static LavaBombEntity launch(ServerLevel level, Vec3 from, Vec3 target, double elevationRadians) {
        LavaBombEntity bomb = new LavaBombEntity(GCEntityTypes.LAVA_BOMB, level);
        bomb.setPos(from);
        bomb.setDeltaMovement(LavaBombBallistics.solveLaunch(from, target, elevationRadians));
        level.addFreshEntity(bomb);
        return bomb;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return GRAVITY;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.level();
        if (level.isClientSide) {
            Vec3 p = this.position();
            level.addParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.3, p.z, 0.0, 0.02, 0.0);
            level.addParticle(GCParticleTypes.VOLCANIC_EMBER, p.x, p.y + 0.3, p.z,
                    (this.random.nextDouble() - 0.5) * 0.1, 0.05, (this.random.nextDouble() - 0.5) * 0.1);
            if (this.tickCount % 3 == 0) warnLanding(level);
        } else if (this.tickCount > 600 || this.isInLava() && this.tickCount > 5) {
            this.discard();
        }
    }

    private void warnLanding(Level level) {
        double x = this.getX(), y = this.getY(), z = this.getZ();
        Vec3 v = this.getDeltaMovement();
        double vx = v.x, vy = v.y, vz = v.z;
        for (int tick = 1; tick <= 20; tick++) {
            x += vx;
            y += vy;
            z += vz;
            vx *= DRAG;
            vz *= DRAG;
            vy = vy * DRAG - GRAVITY;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
            if (vy < 0 && y <= ground) {
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI * 2.0 / 10.0 + this.tickCount * 0.2;
                    level.addParticle(ParticleTypes.FLAME, x + Math.cos(a) * 1.8, ground + 0.1, z + Math.sin(a) * 1.8, 0.0, 0.01, 0.0);
                }
                return;
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        target.hurt(this.damageSources().thrown(this, null), 8.0F);
        target.igniteForSeconds(5.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
            impact(level);
            this.discard();
        }
    }

    private void impact(ServerLevel level) {
        boolean griefing = Galacticraft.CONFIG.volcanoBlockDamage() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        Vec3 p = this.position();
        level.explode(this, null, griefing ? WEAK_BLOCKS_ONLY : null, p.x, p.y, p.z, 1.6F, griefing,
                griefing ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
        level.playSound(null, p.x, p.y, p.z, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.5F, 0.6F);
        level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.2, p.z, 8, 0.4, 0.2, 0.4, 0.0);
        if (this.random.nextBoolean()) {
            BlockPos.MutableBlockPos m = BlockPos.containing(p).mutable();
            for (int i = 0; i < 4 && level.getBlockState(m).canBeReplaced() && m.getY() > level.getMinBuildHeight(); i++) {
                m.move(0, -1, 0);
            }
            m.move(0, 1, 0);
            if (level.getBlockState(m).canBeReplaced() && level.getFluidState(m).isEmpty()
                    && level.getBlockState(m.below()).isFaceSturdy(level, m.below(), net.minecraft.core.Direction.UP)) {
                level.setBlockAndUpdate(m, GCBlocks.LAVA_BOMB_CORE.defaultBlockState());
            }
        }
    }
}

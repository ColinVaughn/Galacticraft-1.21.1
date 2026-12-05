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

package dev.galacticraft.mod.content.entity.mercury;

import dev.galacticraft.api.entity.attribute.GcApiEntityAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class MagmaEelEntity extends Monster {
    static final double SENSE_RANGE = 14.0;
    static final double LUNGE_RANGE = 7.0;
    static final int LUNGE_COOLDOWN = 60;
    static final int STRANDED_LIMIT = 80;

    private Vec3 wanderTarget;
    private int lungeCooldown;
    private int stranded;
    private int attackAnim = -100;
    private boolean bitThisLunge;

    public MagmaEelEntity(EntityType<? extends MagmaEelEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.LAVA, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.FOLLOW_RANGE, SENSE_RANGE)
                .add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0);
    }

    @Override
    public boolean canStandOnFluid(net.minecraft.world.level.material.FluidState fluid) {
        return false;
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    public int attackAnim() {
        return this.attackAnim;
    }

    @Override
    public void tick() {
        super.tick();
        boolean inLava = this.isInLava();
        if (inLava) {
            this.setNoGravity(true);
            this.stranded = 0;
        } else {
            this.setNoGravity(false);
            if (!this.level().isClientSide && ++this.stranded > STRANDED_LIMIT && this.tickCount % 20 == 0) {
                this.hurt(this.damageSources().dryOut(), 4.0F);
            }
        }
        LivingEntity target = this.getTarget();
        if (!this.level().isClientSide && target != null && !this.bitThisLunge && this.tickCount - this.attackAnim < 20
                && this.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
            this.bitThisLunge = true;
            if (this.doHurtTarget(target)) target.igniteForSeconds(4.0F);
        }
        if (this.level().isClientSide && inLava && this.random.nextInt(6) == 0) {
            this.level().addParticle(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        if (!this.isInLava()) return;
        Player prey = this.level().getNearestPlayer(this, SENSE_RANGE);
        if (prey != null && (prey.isCreative() || prey.isSpectator())) prey = null;
        if (prey != null) this.setTarget(prey);
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.distanceTo(target) < SENSE_RANGE) {
            if (this.lungeCooldown == 0 && this.distanceTo(target) < LUNGE_RANGE) {
                lunge(target);
            } else {
                Vec3 below = new Vec3(target.getX(), Math.min(target.getY() - 1.5, surfaceAbove() - 1.0), target.getZ());
                swimToward(below, 0.09);
            }
            this.getLookControl().setLookAt(target);
        } else {
            if (this.wanderTarget == null || this.position().distanceToSqr(this.wanderTarget) < 4.0 || this.random.nextInt(120) == 0) {
                this.wanderTarget = pickLavaSpot();
            }
            if (this.wanderTarget != null) swimToward(this.wanderTarget, 0.05);
        }
    }

    private void lunge(LivingEntity target) {
        Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(this.position());
        double horizontal = Math.sqrt(to.x * to.x + to.z * to.z);
        Vec3 push = new Vec3(to.x / Math.max(1.0, horizontal) * 0.9, Mth.clamp(0.45 + to.y * 0.12, 0.35, 0.9), to.z / Math.max(1.0, horizontal) * 0.9);
        this.setDeltaMovement(push);
        this.lungeCooldown = LUNGE_COOLDOWN;
        this.attackAnim = this.tickCount;
        this.bitThisLunge = false;
        this.level().broadcastEntityEvent(this, (byte) 4);
        this.playSound(SoundEvents.LAVA_POP, 1.5F, 0.6F);
    }

    private void swimToward(Vec3 goal, double speed) {
        Vec3 d = goal.subtract(this.position());
        double length = d.length();
        if (length < 0.01) return;
        Vec3 v = this.getDeltaMovement().scale(0.8).add(d.scale(speed / length));
        this.setDeltaMovement(v);
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.rotLerp(0.2F, this.getYRot(), yaw));
        this.yBodyRot = this.getYRot();
    }

    private double surfaceAbove() {
        BlockPos.MutableBlockPos m = this.blockPosition().mutable();
        for (int i = 0; i < 12 && this.level().getFluidState(m).is(FluidTags.LAVA); i++) m.move(0, 1, 0);
        return m.getY();
    }

    private Vec3 pickLavaSpot() {
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos at = this.blockPosition().offset(this.random.nextInt(17) - 8, this.random.nextInt(7) - 3, this.random.nextInt(17) - 8);
            if (this.level().getFluidState(at).is(FluidTags.LAVA) && this.level().getFluidState(at.above()).is(FluidTags.LAVA)) {
                return Vec3.atCenterOf(at);
            }
        }
        return null;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) this.attackAnim = this.tickCount;
        else super.handleEntityEvent(id);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isInLava() && this.isEffectiveAi()) {
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    @Override
    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 96.0 * 96.0;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.MAGMA_CUBE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.MAGMA_CUBE_DEATH;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
}

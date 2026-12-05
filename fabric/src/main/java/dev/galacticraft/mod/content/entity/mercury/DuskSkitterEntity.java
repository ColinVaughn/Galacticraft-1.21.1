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
import dev.galacticraft.mod.world.dimension.mercury.MercurySun;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DuskSkitterEntity extends Monster {
    public static final int SURFACE = 0, BURROWING = 1, BURIED = 2, EMERGING = 3;
    public static final int DIG_TICKS = 20;
    public static final double DIG_IN_SUN = 0.25;
    static final double COME_UP_SUN = 0.18;
    static final double AMBUSH_RANGE = 2.5;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(DuskSkitterEntity.class, EntityDataSerializers.INT);
    private int stateTicks;

    public DuskSkitterEntity(EntityType<? extends DuskSkitterEntity> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, SURFACE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int burrowState() {
        return this.entityData.get(STATE);
    }

    public int stateTicks() {
        return this.stateTicks;
    }

    public boolean isUnderground() {
        int state = burrowState();
        return state == BURIED || state == BURROWING && this.stateTicks > DIG_TICKS / 2;
    }

    private void setBurrowState(int state) {
        this.entityData.set(STATE, state);
        this.stateTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) this.stateTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.stateTicks++;
        int state = burrowState();
        if (state == BURROWING || state == EMERGING) {
            if (this.level().isClientSide) dustBurst(2);
            if (this.stateTicks >= DIG_TICKS && !this.level().isClientSide) setBurrowState(state == BURROWING ? BURIED : SURFACE);
        } else if (state == BURIED && this.level().isClientSide && this.random.nextInt(40) == 0) {
            dustBurst(1);
        }
        if (state != SURFACE) {
            this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
            this.getNavigation().stop();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        int state = burrowState();
        boolean scorching = shouldHide();
        if (state == SURFACE && scorching && this.getTarget() == null && this.onGround()) {
            setBurrowState(BURROWING);
        } else if (state == BURIED) {
            Player near = this.level().getNearestPlayer(this, AMBUSH_RANGE);
            if (!scorching || near != null && !near.isCreative() && !near.isSpectator()) {
                setBurrowState(EMERGING);
                if (near != null) this.setTarget(near);
            }
        }
    }

    private boolean shouldHide() {
        Level level = this.level();
        if (!MercurySun.isMercury(level)) return false;
        double sun = MercurySun.sunHeight(level);
        boolean exposed = level.canSeeSky(this.blockPosition().above());
        if (!exposed) return false;
        return this.burrowState() == BURIED ? sun > COME_UP_SUN : sun > DIG_IN_SUN;
    }

    private void dustBurst(int count) {
        BlockState ground = this.level().getBlockState(this.blockPosition().below());
        if (ground.isAir()) return;
        for (int i = 0; i < count; i++) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getX() + (this.random.nextDouble() - 0.5) * 1.2, this.getY() + 0.1,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 1.2, 0.0, 0.15, 0.0);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (isUnderground() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean isPickable() {
        return !isUnderground() && super.isPickable();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isUnderground() && super.canBeSeenAsEnemy();
    }

    @Override
    public boolean isPushable() {
        return !isUnderground() && super.isPushable();
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (burrowState() != SURFACE) return false;
        this.level().broadcastEntityEvent(this, (byte) 4);
        return super.doHurtTarget(target);
    }

    private int attackAnim;

    public int attackAnim() {
        return this.attackAnim;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) this.attackAnim = this.tickCount;
        else super.handleEntityEvent(id);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Burrow", burrowState() == BURROWING ? BURIED : burrowState() == EMERGING ? SURFACE : burrowState());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(STATE, tag.getInt("Burrow"));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return burrowState() != BURIED && super.removeWhenFarAway(distance);
    }

    public void emergeNow(net.minecraft.world.entity.LivingEntity target) {
        this.entityData.set(STATE, EMERGING);
        this.stateTicks = 0;
        if (target != null) this.setTarget(target);
    }

    public void spawnBuried() {
        this.entityData.set(STATE, BURIED);
    }

    public static boolean canSpawnAt(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid() && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isUnderground() ? null : SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + this.random.nextFloat() * 0.2F;
    }
}

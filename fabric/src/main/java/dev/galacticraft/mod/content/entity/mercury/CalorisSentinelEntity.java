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
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.boss.AbstractBossEntity;
import dev.galacticraft.mod.content.item.GCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class CalorisSentinelEntity extends AbstractBossEntity {
    public static final int DORMANT = 0, AWAKEN = 1, IDLE = 2, SLAM = 3, BEAM_CHARGE = 4, BEAM = 5, VENT = 6;
    public static final int AWAKEN_TICKS = 40, SLAM_TICKS = 24, SLAM_HIT = 14, CHARGE_TICKS = 30, BEAM_TICKS = 50, VENT_TICKS = 60;
    static final double WAKE_RANGE = 14.0;
    static final double SLAM_RANGE = 5.0;
    static final double SLAM_RADIUS = 6.5;
    static final double BEAM_RANGE = 36.0;
    static final float VENT_DAMAGE_MULTIPLIER = 1.75F;

    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(CalorisSentinelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> BEAM_END = SynchedEntityData.defineId(CalorisSentinelEntity.class, EntityDataSerializers.VECTOR3);

    private int actionTicks;
    private int cooldown = 40;
    private Vec3 aim;

    public CalorisSentinelEntity(EntityType<? extends CalorisSentinelEntity> type, Level level) {
        super(type, level);
        this.xpReward = 120;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, DORMANT);
        builder.define(BEAM_END, new Vector3f());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, true));
    }

    public int action() {
        return this.entityData.get(ACTION);
    }

    public int actionTicks() {
        return this.actionTicks;
    }

    public Vec3 beamEnd() {
        Vector3f v = this.entityData.get(BEAM_END);
        return new Vec3(v.x, v.y, v.z);
    }

    public boolean isEnraged() {
        return this.getHealth() < this.getMaxHealth() * 0.5F;
    }

    public Vec3 corePosition() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        // The model's core bone pivot: 35 px up, 7.5 px forward.
        return this.position().add(-Mth.sin(yaw) * 0.47, 35.0 / 16.0, Mth.cos(yaw) * 0.47);
    }

    private void setAction(int action) {
        this.entityData.set(ACTION, action);
        this.actionTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION.equals(key)) this.actionTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.actionTicks++;
        if (this.level().isClientSide) clientEffects();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target != null && shouldDropTarget(target)) {
            this.setTarget(null);
            target = null;
        }
        int action = action();
        if (action != IDLE) this.getNavigation().stop();
        switch (action) {
            case DORMANT -> wakeIfPlayerNear();
            case AWAKEN -> {
                if (this.actionTicks >= AWAKEN_TICKS) setAction(IDLE);
            }
            case IDLE -> idle(target);
            case SLAM -> {
                if (this.actionTicks == SLAM_HIT) slam();
                if (this.actionTicks >= SLAM_TICKS) endAttack(30);
            }
            case BEAM_CHARGE -> chargeBeam(target);
            case BEAM -> sustainBeam(target);
            case VENT -> {
                if (this.actionTicks >= VENT_TICKS) endAttack(20);
            }
            default -> setAction(IDLE);
        }
    }

    private static boolean shouldDropTarget(LivingEntity target) {
        return !target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator());
    }

    private void wakeIfPlayerNear() {
        Player near = this.level().getNearestPlayer(this, WAKE_RANGE);
        if (near != null && !near.isCreative() && !near.isSpectator()) {
            this.setTarget(near);
            setAction(AWAKEN);
            this.playSound(SoundEvents.WARDEN_EMERGE, 3.0F, 0.6F);
        }
    }

    private void chargeBeam(LivingEntity target) {
        if (target != null) {
            this.getLookControl().setLookAt(target);
            if (this.aim == null) this.aim = target.getEyePosition();
        }
        if (this.actionTicks == 1 && isEnraged()) summonSkitters();
        if (this.actionTicks >= CHARGE_TICKS) {
            setAction(BEAM);
            this.playSound(SoundEvents.BEACON_ACTIVATE, 3.0F, 1.6F);
        }
    }

    private void sustainBeam(LivingEntity target) {
        fireBeam(target);
        if (this.actionTicks >= BEAM_TICKS) {
            setAction(VENT);
            this.aim = null;
            this.entityData.set(BEAM_END, new Vector3f());
            this.playSound(SoundEvents.FIRE_EXTINGUISH, 3.0F, 0.5F);
        }
    }

    private void idle(LivingEntity target) {
        if (target == null) {
            this.getNavigation().stop();
            return;
        }
        this.getLookControl().setLookAt(target);
        double distance = this.distanceTo(target);
        if (distance > SLAM_RANGE - 1.0) this.getNavigation().moveTo(target, 1.0);
        else this.getNavigation().stop();
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        if (distance < SLAM_RANGE) {
            setAction(SLAM);
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 3.0F, 0.5F);
        } else if (this.hasLineOfSight(target)) {
            setAction(BEAM_CHARGE);
            this.aim = target.getEyePosition();
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 3.0F, 0.6F);
        }
    }

    private void endAttack(int rest) {
        this.cooldown = isEnraged() ? rest / 2 : rest;
        setAction(IDLE);
    }

    private void slam() {
        ServerLevel level = (ServerLevel) this.level();
        Vec3 at = this.position();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5F, 0.6F);
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2.0 / 48.0;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x + Math.cos(a) * 2.5, at.y + 0.2, at.z + Math.sin(a) * 2.5, 0,
                    Math.cos(a) * 0.4, 0.02, Math.sin(a) * 0.4, 1.0);
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.blockPosition()).inflate(SLAM_RADIUS, 3.0, SLAM_RADIUS))) {
            if (victim == this || victim instanceof DuskSkitterEntity) continue;
            double distance = victim.distanceTo(this);
            if (distance > SLAM_RADIUS || !victim.onGround() && victim.getY() > at.y + 2.0) continue;
            float falloff = (float) (1.0 - distance / SLAM_RADIUS);
            victim.hurt(this.damageSources().mobAttack(this), 6.0F + 10.0F * falloff);
            Vec3 push = victim.position().subtract(at).multiply(1, 0, 1).normalize().scale(1.2 * falloff + 0.3);
            victim.push(push.x, 0.55 * falloff + 0.2, push.z);
            victim.hurtMarked = true;
        }
    }

    private void fireBeam(LivingEntity target) {
        Vec3 from = corePosition();
        if (this.aim == null) this.aim = target != null ? target.getEyePosition() : from.add(this.getLookAngle().scale(10));
        if (target != null) {
            double follow = isEnraged() ? 0.14 : 0.08;
            this.aim = this.aim.lerp(target.getEyePosition(), follow);
            this.getLookControl().setLookAt(this.aim.x, this.aim.y, this.aim.z);
        }
        Vec3 dir = this.aim.subtract(from).normalize();
        Vec3 far = from.add(dir.scale(BEAM_RANGE));
        HitResult hit = this.level().clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getType() == HitResult.Type.MISS ? far : hit.getLocation();
        ServerLevel level = (ServerLevel) this.level();
        LivingEntity struck = null;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(1.0))) {
            if (victim == this || victim instanceof DuskSkitterEntity) continue;
            var entry = victim.getBoundingBox().inflate(0.3).clip(from, end);
            if (entry.isPresent() && entry.get().distanceToSqr(from) < end.distanceToSqr(from)) {
                end = entry.get();
                struck = victim;
            }
        }
        this.entityData.set(BEAM_END, new Vector3f((float) end.x, (float) end.y, (float) end.z));
        if (this.actionTicks % 4 != 0) return;
        if (struck != null) {
            struck.hurt(this.damageSources().indirectMagic(this, this), 5.0F);
            struck.igniteForSeconds(3.0F);
            return;
        }
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos block = BlockPos.containing(end.subtract(dir.scale(0.05)));
            BlockPos front = BlockPos.containing(end.subtract(dir.scale(0.5)));
            if (level.getBlockState(block).ignitedByLava() && level.getBlockState(front).isAir()) {
                level.setBlockAndUpdate(front, Blocks.FIRE.defaultBlockState());
            }
            level.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 1, 0.1, 0.1, 0.1, 0.0);
        }
    }

    private void summonSkitters() {
        ServerLevel level = (ServerLevel) this.level();
        RandomSource random = this.random;
        for (int i = 0; i < 3; i++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            BlockPos at = BlockPos.containing(this.getX() + Math.cos(a) * 5.0, this.getY(), this.getZ() + Math.sin(a) * 5.0);
            if (!DuskSkitterEntity.canSpawnAt(level, at)) continue;
            DuskSkitterEntity skitter = GCEntityTypes.DUSK_SKITTER.create(level);
            if (skitter == null) continue;
            skitter.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            skitter.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null);
            skitter.emergeNow(this.getTarget());
            level.addFreshEntity(skitter);
        }
    }

    private void clientEffects() {
        int action = action();
        Vec3 core = corePosition();
        if (action == BEAM_CHARGE) {
            for (int i = 0; i < 3; i++) {
                Vec3 off = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).normalize().scale(1.4);
                this.level().addParticle(ParticleTypes.END_ROD, core.x + off.x, core.y + off.y, core.z + off.z, -off.x * 0.08, -off.y * 0.08, -off.z * 0.08);
            }
        } else if (action == BEAM) {
            Vec3 end = beamEnd();
            if (end.lengthSqr() > 0.0) {
                this.level().addParticle(ParticleTypes.FLAME, end.x, end.y, end.z, 0.0, 0.05, 0.0);
                this.level().addParticle(ParticleTypes.SMOKE, end.x, end.y, end.z, 0.0, 0.05, 0.0);
            }
        } else if (action == VENT && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.CLOUD, this.getX() + this.random.nextGaussian() * 0.6, this.getY() + this.getBbHeight() * 0.8,
                    this.getZ() + this.random.nextGaussian() * 0.6, 0.0, 0.12, 0.0);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int action = action();
        if ((action == DORMANT || action == AWAKEN) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (action == DORMANT && source.getEntity() instanceof Player player && !player.isCreative()) {
                this.setTarget(player);
                setAction(AWAKEN);
            }
            return false;
        }
        if (action == VENT) amount *= VENT_DAMAGE_MULTIPLIER;
        return super.hurt(source, amount);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Awake", action() != DORMANT);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(ACTION, tag.getBoolean("Awake") ? IDLE : DORMANT);
    }

    @Override
    public List<ItemStack> getGuaranteedLoot(RandomSource rand) {
        return List.of(new ItemStack(GCItems.REFLECTIVE_COATING, 4), new ItemStack(GCItems.MERCURY_CRYSTAL_SHARD, 12));
    }

    @Override
    public int getChestTier() {
        return 3;
    }

    @Override
    public BossEvent.BossBarColor getHealthBarColor() {
        return BossEvent.BossBarColor.YELLOW;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }
}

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

package dev.galacticraft.mod.content.entity.mars;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.api.entity.attribute.GcApiEntityAttributes;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.GCSounds;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.network.s2c.OpenSlimelingScreenPayload;
import dev.galacticraft.mod.screen.SlimelingMenu;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;

public class SlimelingEntity extends TamableAnimal {
    public static final int MAX_GROWTH = 100_000;
    public static final float MAX_ATTACK_POWER = 1.0F;
    public static final int RED = 0xFF0000, BLUE = 0x0000FF, YELLOW = 0xFFFF00;

    /** Entity events: 4 plays the attack lunge, 101 the happy bounce after a feeding. */
    public static final byte EVENT_ATTACK = 4, EVENT_HAPPY = 101;

    public static final byte ACTION_SIT = 0, ACTION_RENAME = 1, ACTION_GROW = 2, ACTION_BREED = 3,
            ACTION_STRENGTHEN = 4, ACTION_HEAL = 5, ACTION_OPEN_INVENTORY = 6;

    public static final List<Item> FAVORITE_FOODS = List.of(Items.GOLD_INGOT, Items.FLINT_AND_STEEL, Items.BAKED_POTATO,
            Items.STONE_SWORD, Items.GUNPOWDER, Items.WOODEN_HOE, Items.EMERALD, Items.COD, Items.REPEATER, Items.OAK_BOAT);

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GROWTH = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> FAVORITE_FOOD = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> ATTACK_POWER = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> KILLS = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> HAS_BAG = SynchedEntityData.defineId(SlimelingEntity.class, EntityDataSerializers.BOOLEAN);

    private final SlimelingInventory inventory = new SlimelingInventory(this);
    private int growth;
    private boolean fed;
    private int wrongOwnerCooldown;

    // Client-side animation clocks, in ticks of tickCount.
    public int attackAnimStart = -100, happyAnimStart = -100;

    public SlimelingEntity(EntityType<? extends SlimelingEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            this.setColor(switch (this.random.nextInt(3)) {
                case 0 -> RED;
                case 1 -> BLUE;
                default -> YELLOW;
            });
            this.rollFavoriteFood();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        this.goalSelector.addGoal(6, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, SludgelingEntity.class, false, null));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR, RED);
        builder.define(GROWTH, 0);
        builder.define(FAVORITE_FOOD, new ItemStack(Items.GOLD_INGOT));
        builder.define(ATTACK_POWER, 0.05F);
        builder.define(KILLS, 0);
        builder.define(OWNER_NAME, "");
        builder.define(HAS_BAG, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (GROWTH.equals(accessor)) this.refreshDimensions();
    }


    public int getGrowth() {
        return this.entityData.get(GROWTH);
    }

    public void setGrowth(int growth) {
        this.growth = Mth.clamp(growth, 0, MAX_GROWTH);
        this.entityData.set(GROWTH, this.growth);
        this.updateMaxHealth();
    }

    /** Fraction of full size, 0.5 at hatching to 1.0 when fully grown. */
    public float getSizeScale() {
        return 0.5F + 0.5F * this.getGrowth() / (float) MAX_GROWTH;
    }

    @Override
    public float getAgeScale() {
        return this.getSizeScale();
    }

    @Override
    public boolean isBaby() {
        return this.getGrowth() / (float) MAX_GROWTH < 0.33F;
    }

    @Override
    public void setBaby(boolean baby) {
        // Size comes from growth, not the vanilla age clock.
    }

    public int getColor() {
        return this.entityData.get(COLOR);
    }

    public void setColor(int rgb) {
        this.entityData.set(COLOR, rgb & 0xFFFFFF);
    }

    public Item getFavoriteFood() {
        return this.entityData.get(FAVORITE_FOOD).getItem();
    }

    private void rollFavoriteFood() {
        this.entityData.set(FAVORITE_FOOD, new ItemStack(FAVORITE_FOODS.get(this.random.nextInt(FAVORITE_FOODS.size()))));
    }

    public float getAttackPower() {
        return this.entityData.get(ATTACK_POWER);
    }

    public void setAttackPower(float power) {
        this.entityData.set(ATTACK_POWER, Mth.clamp(power, 0.0F, MAX_ATTACK_POWER));
    }

    public float getDamage() {
        return (this.isTame() ? 5 : 2) * this.getAttackPower();
    }

    public int getKills() {
        return this.entityData.get(KILLS);
    }

    public String getOwnerName() {
        return this.entityData.get(OWNER_NAME);
    }

    public void setOwnerName(String name) {
        this.entityData.set(OWNER_NAME, name);
    }

    public boolean hasBag() {
        return this.entityData.get(HAS_BAG);
    }

    void setHasBag(boolean bag) {
        this.entityData.set(HAS_BAG, bag);
    }

    public SlimelingInventory getInventory() {
        return this.inventory;
    }

    private double maxHealthFor() {
        return this.isTame() ? 20.001D + 30.0D * this.growth / (double) MAX_GROWTH : 8.0D;
    }

    private void updateMaxHealth() {
        var attribute = this.getAttribute(Attributes.MAX_HEALTH);
        double target = this.maxHealthFor();
        if (attribute != null && Math.abs(attribute.getBaseValue() - target) > 1.0E-3) attribute.setBaseValue(target);
    }

    @Override
    public void setTame(boolean tame, boolean applySideEffects) {
        super.setTame(tame, applySideEffects);
        this.updateMaxHealth();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (this.tickCount % 2 == 0 && this.growth < MAX_GROWTH) {
            this.growth++;
            // Growth only shows to a tenth of a percent, so resync about once a second.
            if (this.tickCount % 20 == 0 || this.growth == MAX_GROWTH) this.setGrowth(this.growth);
        }
        if (this.wrongOwnerCooldown > 0) this.wrongOwnerCooldown--;
        if (this.getOwnerName().isEmpty() && this.getOwner() instanceof Player owner) {
            this.setOwnerName(owner.getGameProfile().getName());
        }
    }


    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.NAME_TAG) || held.is(Items.LEAD)) return super.mobInteract(player, hand);

        if (this.isTame()) {
            if (this.level().isClientSide) return InteractionResult.SUCCESS;
            return this.interactTamed((ServerPlayer) player, held);
        }

        if (held.is(Items.SLIME_BALL)) {
            held.consume(1, player);
            if (!this.level().isClientSide) {
                if (this.random.nextInt(3) == 0) {
                    this.tame(player);
                    this.navigation.stop();
                    this.setTarget(null);
                    this.setOrderedToSit(true);
                    this.setHealth(20.0F);
                    this.setOwnerName(player.getGameProfile().getName());
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private InteractionResult interactTamed(ServerPlayer player, ItemStack held) {
        if (!held.isEmpty() && held.is(this.getFavoriteFood())) {
            if (!this.isOwnedBy(player)) {
                if (this.wrongOwnerCooldown == 0) {
                    player.sendSystemMessage(Component.translatable(Translations.Slimeling.WRONG_PLAYER));
                    this.wrongOwnerCooldown = 100;
                }
                return InteractionResult.CONSUME;
            }
            if (!this.fed) held.consume(1, player);
            this.fed = true;
            if (this.random.nextInt(3) == 0) this.rollFavoriteFood();
            NetworkManager.sendToPlayer(player, new OpenSlimelingScreenPayload(this.getId(), OpenSlimelingScreenPayload.FEED));
            return InteractionResult.CONSUME;
        }
        NetworkManager.sendToPlayer(player, new OpenSlimelingScreenPayload(this.getId(), OpenSlimelingScreenPayload.MAIN));
        return InteractionResult.CONSUME;
    }

    public void handleAction(ServerPlayer player, byte action, String text) {
        if (!this.isAlive() || !this.isOwnedBy(player) || player.distanceToSqr(this) > 64.0D) return;
        switch (action) {
            case ACTION_SIT -> {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.setInSittingPose(this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
            case ACTION_RENAME -> {
                String name = StringUtil.filterText(text);
                if (name.length() > 30) name = name.substring(0, 30);
                this.setCustomName(name.isBlank() ? null : Component.literal(name));
            }
            case ACTION_OPEN_INVENTORY -> SlimelingMenu.open(player, this);
            case ACTION_GROW, ACTION_BREED, ACTION_STRENGTHEN, ACTION_HEAL -> {
                if (!this.fed) return;
                this.fed = false;
                switch (action) {
                    case ACTION_GROW -> this.setGrowth(this.growth + 5000);
                    case ACTION_BREED -> {
                        if (!this.isInLove() && !this.isBaby()) this.setInLove(player);
                    }
                    case ACTION_STRENGTHEN -> this.setAttackPower(this.getAttackPower() + 0.1F);
                    default -> this.heal(5.0F);
                }
                this.level().broadcastEntityEvent(this, EVENT_HAPPY);
            }
            default -> { }
        }
    }


    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        if (!this.level().isClientSide) this.setOrderedToSit(false);
        Entity attacker = source.getEntity();
        if (attacker != null && !(attacker instanceof Player)) amount = (amount + 1.0F) / 2.0F;
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = target.hurt(this.damageSources().mobAttack(this), this.getDamage());
        if (hit) this.level().broadcastEntityEvent(this, EVENT_ATTACK);
        return hit;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        this.entityData.set(KILLS, this.getKills() + 1);
        return super.killedEntity(level, victim);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast) return false;
        if (target instanceof SlimelingEntity other && other.isTame() && other.getOwner() == owner) return false;
        if (target instanceof Player victim && owner instanceof Player player && !player.canHarmPlayer(victim)) return false;
        return !(target instanceof AbstractHorse horse) || !horse.isTamed();
    }

    @Override
    public void handleEntityEvent(byte event) {
        switch (event) {
            case EVENT_ATTACK -> this.attackAnimStart = this.tickCount;
            case EVENT_HAPPY -> this.happyAnimStart = this.tickCount;
            case 7 -> {
                this.happyAnimStart = this.tickCount;
                super.handleEntityEvent(event);
            }
            default -> super.handleEntityEvent(event);
        }
    }


    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canMate(Animal other) {
        if (other == this || !this.isTame() || !(other instanceof SlimelingEntity slimeling)) return false;
        return slimeling.isTame() && !slimeling.isInSittingPose() && this.isInLove() && slimeling.isInLove();
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        if (!(partner instanceof SlimelingEntity other)) return null;
        SlimelingEntity baby = GCEntityTypes.SLIMELING.create(level);
        if (baby == null) return null;
        baby.setColor(mixColors(this.getColor(), other.getColor()));
        UUID owner = this.getOwnerUUID();
        if (owner != null) {
            baby.setOwnerUUID(owner);
            baby.setTame(true, true);
            baby.setOwnerName(this.getOwnerName());
        }
        return baby;
    }

    /** Averages the two hues around the color wheel at full saturation. */
    public static int mixColors(int a, int b) {
        double hueA = hue(a), hueB = hue(b);
        if (hueA - hueB > 180.0D) hueB += 360.0D;
        if (hueB - hueA > 180.0D) hueA += 360.0D;
        double hue = (hueA + hueB) / 2.0D;
        if (hue >= 360.0D) hue -= 360.0D;
        return Mth.hsvToRgb((float) (hue / 360.0D), 1.0F, 1.0F) & 0xFFFFFF;
    }

    private static double hue(int rgb) {
        float r = (rgb >> 16 & 255) / 255.0F, g = (rgb >> 8 & 255) / 255.0F, b = (rgb & 255) / 255.0F;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max - min < 1.0E-6F) return 0.0D;
        double h;
        if (max == r) h = (g - b) / (max - min);
        else if (max == g) h = 2.0D + (b - r) / (max - min);
        else h = 4.0D + (r - g) / (max - min);
        h *= 60.0D;
        return h < 0 ? h + 360.0D : h;
    }


    @Override
    protected void playHurtSound(DamageSource source) {
        this.playSound(SoundEvents.SLIME_BLOCK_STEP, this.getSoundVolume(), 1.1F);
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_BLOCK_STEP;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return GCSounds.SLIMELING_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.8F;
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
            ItemStack stack = this.inventory.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) this.spawnAtLocation(stack, 0.5F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("SlimelingInventory", ContainerHelper.saveAllItems(new CompoundTag(), this.inventory.getItems(), this.registryAccess()));
        tag.putInt("Color", this.getColor());
        tag.putInt("Growth", this.growth);
        tag.putString("FavoriteFood", BuiltInRegistries.ITEM.getKey(this.getFavoriteFood()).toString());
        tag.putFloat("AttackPower", this.getAttackPower());
        tag.putInt("Kills", this.getKills());
        tag.putString("OwnerName", this.getOwnerName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NonNullList<ItemStack> items = NonNullList.withSize(this.inventory.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("SlimelingInventory"), items, this.registryAccess());
        this.inventory.load(items);
        if (tag.contains("Color")) this.setColor(tag.getInt("Color"));
        this.setGrowth(tag.getInt("Growth"));
        ResourceLocation food = ResourceLocation.tryParse(tag.getString("FavoriteFood"));
        if (food != null && BuiltInRegistries.ITEM.containsKey(food)) {
            this.entityData.set(FAVORITE_FOOD, new ItemStack(BuiltInRegistries.ITEM.get(food)));
        }
        if (tag.contains("AttackPower")) this.setAttackPower(tag.getFloat("AttackPower"));
        this.entityData.set(KILLS, tag.getInt("Kills"));
        this.setOwnerName(tag.getString("OwnerName"));
        this.updateMaxHealth();
    }

    /** Twenty-eight slots: the Inventory Bag, then 27 that only exist while the bag is in place. */
    public static class SlimelingInventory extends SimpleContainer {
        public static final int BAG_SLOT = 0, STORAGE_SLOTS = 27;
        private final SlimelingEntity owner;

        SlimelingInventory(SlimelingEntity owner) {
            super(1 + STORAGE_SLOTS);
            this.owner = owner;
        }

        void load(NonNullList<ItemStack> items) {
            for (int i = 0; i < items.size(); i++) this.getItems().set(i, items.get(i));
            this.owner.setHasBag(isBag(this.getItem(BAG_SLOT)));
        }

        public static boolean isBag(ItemStack stack) {
            return stack.is(GCItems.SLIMELING_INVENTORY_BAG);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot == BAG_SLOT ? isBag(stack) : this.owner.hasBag();
        }

        @Override
        public void setChanged() {
            super.setChanged();
            boolean bag = isBag(this.getItem(BAG_SLOT));
            if (this.owner.level().isClientSide) return;
            this.owner.setHasBag(bag);
            if (!bag) for (int slot = 1; slot <= STORAGE_SLOTS; slot++) {
                ItemStack stack = this.getItems().get(slot);
                if (!stack.isEmpty()) {
                    this.getItems().set(slot, ItemStack.EMPTY);
                    this.owner.spawnAtLocation(stack, 0.5F);
                }
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return this.owner.isAlive() && player.distanceToSqr(this.owner) <= 64.0D;
        }
    }
}

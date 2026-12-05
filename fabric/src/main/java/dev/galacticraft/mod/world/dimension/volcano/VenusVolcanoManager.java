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

package dev.galacticraft.mod.world.dimension.volcano;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.api.config.Config;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.entity.venus.LavaBombEntity;
import dev.galacticraft.mod.network.s2c.VolcanoBlastPayload;
import dev.galacticraft.mod.network.s2c.VolcanoSyncPayload;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.gen.volcano.VolcanoField;
import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import dev.galacticraft.mod.world.gen.volcano.VolcanoSite;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Nothing here needs the vent's chunk loaded; only placed blocks and bombs wait for their chunks. */
public final class VenusVolcanoManager {
    public static final double ACTIVE_RANGE = 768.0;
    public static final double SYNC_RANGE = 1200.0;
    private static final int REFRESH_TICKS = 20;
    private static final int COOL_PER_TICK = 24;

    private static final Map<ServerLevel, Long2ObjectOpenHashMap<VolcanoSite>> ACTIVE = new WeakHashMap<>();
    /** Volcanoes an operator forced, kept simulated until the stored game time even with nobody near. */
    private static final Map<ServerLevel, it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap> PINNED = new WeakHashMap<>();
    private static final long PIN_TICKS = 24000L;

    private VenusVolcanoManager() {
    }

    public static boolean isVenus(ServerLevel level) {
        return level.dimension() == GCDimensions.VENUS;
    }

    public static void tick(ServerLevel level) {
        if (!isVenus(level)) return;
        Config config = Galacticraft.CONFIG;
        VenusVolcanoState state = VenusVolcanoState.get(level);
        VolcanoField field = VolcanoField.forLevel(level);
        Long2ObjectOpenHashMap<VolcanoSite> active = ACTIVE.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>());
        long time = level.getGameTime();
        boolean changed = false;

        if (time % REFRESH_TICKS == 0) {
            refresh(level, state, field, active, config);
        }
        if (!config.volcanoEruptionsEnabled()) {
            // Still finish cooling what is already out there.
            for (VolcanoEruption eruption : state.eruptions.values()) coolSome(level, eruption, COOL_PER_TICK);
            if (time % REFRESH_TICKS == 0) sync(level, state, active, false);
            return;
        }

        RandomSource random = level.random;
        for (VolcanoSite site : active.values()) {
            VolcanoEruption eruption = state.eruptions.get(site.id);
            if (eruption == null) continue;
            if (eruption.tick(random, config.volcanoIntervalScale())) {
                changed = true;
                state.setDirty();
            }
            drive(level, site, eruption, random, config);
        }
        if (time % 200 == 0) state.setDirty();
        if (changed || time % REFRESH_TICKS == 0) sync(level, state, active, true);
    }

    private static void refresh(ServerLevel level, VenusVolcanoState state, VolcanoField field,
                                Long2ObjectOpenHashMap<VolcanoSite> active, Config config) {
        active.clear();
        var pinned = PINNED.get(level);
        if (pinned != null) {
            long now = level.getGameTime();
            pinned.long2LongEntrySet().removeIf(e -> e.getLongValue() < now);
            for (long id : pinned.keySet()) {
                VolcanoSite site = field.siteById(id);
                if (site != null && state.eruptions.containsKey(id)) active.put(id, site);
            }
        }
        for (ServerPlayer player : level.players()) {
            for (VolcanoSite site : field.eruptiveSitesNear(player.getX(), player.getZ(), ACTIVE_RANGE)) {
                active.put(site.id, site);
                if (!state.eruptions.containsKey(site.id)) {
                    state.eruptions.put(site.id, VolcanoEruption.fresh(site.id, site.kind, level.random, config.volcanoIntervalScale()));
                    state.setDirty();
                }
            }
        }
        var it = state.eruptions.long2ObjectEntrySet().fastIterator();
        while (it.hasNext()) {
            var entry = it.next();
            VolcanoEruption eruption = entry.getValue();
            if (active.containsKey(entry.getLongKey())) continue;
            if (eruption.pendingLava() > 0) {
                coolSome(level, eruption, COOL_PER_TICK * REFRESH_TICKS);
            } else if (eruption.phase() == VolcanoPhase.DORMANT) {
                it.remove();
                state.setDirty();
            }
        }
    }

    private static void drive(ServerLevel level, VolcanoSite site, VolcanoEruption eruption, RandomSource random, Config config) {
        switch (eruption.phase()) {
            case DORMANT -> coolSome(level, eruption, COOL_PER_TICK);
            case UNREST -> {
            }
            case ERUPTING -> {
                float intensity = eruption.intensity();
                advanceChannels(level, site, eruption, intensity);
                BlockPos vent = site.ventPos();
                boolean live = level.isPositionEntityTicking(vent);
                if (eruption.blastIn < 0) {
                    // The opening blast clears the throat; an eruption picked up mid-way just waits for its next one.
                    if (eruption.ticksIntoPhase() < 40) blast(level, site, Math.max(1.0F, eruption.intensity() + 0.6F), random, live);
                    eruption.blastIn = nextBlast(site.kind, intensity, random);
                } else if (--eruption.blastIn <= 0) {
                    blast(level, site, Math.max(0.4F, intensity * (0.6F + random.nextFloat() * 0.6F)), random, live);
                    eruption.blastIn = nextBlast(site.kind, intensity, random);
                }
                if (live) {
                    float rate = (site.kind == VolcanoKind.SHIELD ? 0.05F : 0.04F) * intensity;
                    if (random.nextFloat() < rate) launchBomb(level, site, random, intensity);
                    if (site.kind == VolcanoKind.STRATO && random.nextFloat() < 0.004F * intensity) strikeLightning(level, site, random);
                    if (level.getGameTime() % 10 == 0) scorchVent(level, vent, 5.0);
                }
            }
            case WANING -> coolSome(level, eruption, Math.max(2, (int) (eruption.pendingLava() / Math.max(1, eruption.ticksLeft() / 2.0))));
        }
    }

    private static void advanceChannels(ServerLevel level, VolcanoSite site, VolcanoEruption eruption, float intensity) {
        double length = site.channelEndRadius() - site.channelStartRadius();
        double speed = (site.kind == VolcanoKind.SHIELD ? 0.18 : 0.22) * Math.max(0.3, intensity);
        for (int c = 0; c < Math.min(site.channels.length, VolcanoEruption.CHANNELS); c++) {
            int target = (int) Math.min(length, speed * eruption.ticksIntoPhase());
            while (eruption.channelProgress[c] < target) {
                double r = site.channelStartRadius() + eruption.channelProgress[c];
                pourAt(level, site, site.channels[c], r, eruption.lava);
                eruption.channelProgress[c]++;
            }
        }
    }

    private static void pourAt(ServerLevel level, VolcanoSite site, int gully, double r, LongArrayList placed) {
        double[] p = site.gullyPoint(gully, r);
        double[] q = site.gullyPoint(gully, r + 1.0);
        double tx = q[0] - p[0], tz = q[1] - p[1];
        double len = Math.max(1.0E-4, Math.sqrt(tx * tx + tz * tz));
        double nx = -tz / len, nz = tx / len;
        int half = 1;
        for (int w = -half; w <= half; w++) {
            int x = (int) Math.floor(p[0] + nx * w);
            int z = (int) Math.floor(p[1] + nz * w);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            BlockPos at = lavaSpot(level, x, z);
            if (at == null) continue;
            level.setBlockAndUpdate(at, Blocks.LAVA.defaultBlockState());
            placed.add(at.asLong());
        }
    }

    /**
     * Where a flow pours: on top of the channel floor, or into the crust of the last flow so repeated
     * eruptions keep the channel the same depth instead of filling it in.
     */
    @Nullable
    private static BlockPos lavaSpot(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
        while (m.getY() > level.getMinBuildHeight() && !level.getFluidState(m).isEmpty()) m.move(0, -1, 0);
        BlockState ground = level.getBlockState(m);
        if (ground.is(GCBlocks.HOT_LAVA_ROCK) || ground.is(GCBlocks.FRESH_VOLCANIC_ROCK)) return m.immutable();
        BlockPos above = m.above();
        BlockState there = level.getBlockState(above);
        if (there.isAir() || there.canBeReplaced() && !there.getFluidState().is(Fluids.LAVA)) return above;
        return null;
    }

    static void coolSome(ServerLevel level, VolcanoEruption eruption, int budget) {
        LongArrayList lava = eruption.lava;
        LongArrayList deferred = null;
        while (budget-- > 0 && !lava.isEmpty()) {
            long packed = lava.removeLong(lava.size() - 1);
            BlockPos pos = BlockPos.of(packed);
            if (!level.hasChunkAt(pos)) {
                if (deferred == null) deferred = new LongArrayList();
                deferred.add(packed);
                continue;
            }
            if (level.getFluidState(pos).isSourceOfType(Fluids.LAVA)) {
                level.setBlockAndUpdate(pos, GCBlocks.HOT_LAVA_ROCK.defaultBlockState());
            }
        }
        if (deferred != null) lava.addAll(0, deferred);
    }

    private static void launchBomb(ServerLevel level, VolcanoSite site, RandomSource random, float intensity) {
        BlockPos vent = site.ventPos();
        Vec3 from = Vec3.atCenterOf(vent).add(0.0, 2.0, 0.0);
        double reach = site.bombRange() * (0.25 + 0.75 * intensity);
        double distance = reach * (0.12 + 0.88 * Math.sqrt(random.nextDouble()));
        double angle = random.nextDouble() * Math.PI * 2.0;
        double tx = from.x + Math.cos(angle) * distance;
        double tz = from.z + Math.sin(angle) * distance;
        BlockPos column = BlockPos.containing(tx, 0, tz);
        double ty = level.hasChunkAt(column) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ()) : from.y - distance * 0.5;
        double elevation = Math.toRadians(52 + random.nextInt(22));
        LavaBombEntity.launch(level, from, new Vec3(tx, ty, tz), elevation);
    }

    private static void scorchVent(ServerLevel level, BlockPos vent, double reach) {
        AABB area = new AABB(vent).inflate(reach, reach + 3.0, reach);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            entity.igniteForSeconds(5.0F);
            entity.hurt(level.damageSources().lava(), 3.0F);
        }
    }

    private static int nextBlast(VolcanoKind kind, float intensity, RandomSource random) {
        int base = kind == VolcanoKind.SHIELD ? 360 + random.nextInt(400) : 200 + random.nextInt(400);
        return Math.max(100, Math.round(base / (0.5F + intensity)));
    }

    private static void blast(ServerLevel level, VolcanoSite site, float power, RandomSource random, boolean live) {
        BlockPos vent = site.ventPos();
        VolcanoBlastPayload payload = new VolcanoBlastPayload(vent.getX(), vent.getY(), vent.getZ(),
                (byte) site.kind.ordinal(), power, (float) site.radius);
        for (ServerPlayer player : level.players()) {
            if (Math.hypot(site.cx - player.getX(), site.cz - player.getZ()) <= SYNC_RANGE) NetworkManager.sendToPlayer(player, payload);
        }
        if (!live) return;
        boolean strato = site.kind == VolcanoKind.STRATO;
        int bombs = Math.round((strato ? 4 : 2) + (strato ? 6 : 3) * power);
        for (int i = 0; i < bombs; i++) launchBomb(level, site, random, Math.min(1.0F, power));
        scorchVent(level, vent, 8.0);
        float lightning = (strato ? 0.8F : 0.25F) * power;
        while (random.nextFloat() < lightning) {
            strikeLightning(level, site, random);
            lightning -= 0.6F;
        }
    }

    private static void strikeLightning(ServerLevel level, VolcanoSite site, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        double r = site.rimR + 4.0 + random.nextDouble() * 30.0;
        int x = (int) Math.floor(site.cx + Math.cos(angle) * r);
        int z = (int) Math.floor(site.cz + Math.sin(angle) * r);
        BlockPos column = new BlockPos(x, 0, z);
        if (!level.isPositionEntityTicking(column)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.setVisualOnly(true);
        bolt.moveTo(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z + 0.5);
        level.addFreshEntity(bolt);
    }

    @Nullable
    public static VolcanoEruption eruptionAt(ServerLevel level, BlockPos pos) {
        if (!isVenus(level)) return null;
        VenusVolcanoState state = VenusVolcanoState.get(level);
        VolcanoField field = VolcanoField.forLevel(level);
        for (VolcanoSite site : field.eruptiveSitesNear(pos.getX() + 0.5, pos.getZ() + 0.5, 0.0)) {
            if (site.t(pos.getX() + 0.5, pos.getZ() + 0.5) < 1.0) {
                VolcanoEruption eruption = state.get(site.id);
                if (eruption != null) return eruption;
            }
        }
        return null;
    }

    public static float geothermalMultiplier(ServerLevel level, BlockPos pos) {
        VolcanoEruption eruption = eruptionAt(level, pos);
        if (eruption == null) return 1.0F;
        return switch (eruption.phase()) {
            case UNREST -> 1.5F;
            case ERUPTING -> 3.0F;
            case WANING -> 1.5F;
            default -> 1.0F;
        };
    }

    @Nullable
    public static VolcanoSite force(ServerLevel level, Vec3 near, VolcanoPhase phase) {
        VolcanoField field = VolcanoField.forLevel(level);
        VolcanoSite best = nearest(field, near, ACTIVE_RANGE);
        if (best == null) return null;
        VenusVolcanoState state = VenusVolcanoState.get(level);
        VolcanoEruption eruption = state.eruptions.computeIfAbsent(best.id,
                id -> VolcanoEruption.fresh(id, best.kind, level.random, Galacticraft.CONFIG.volcanoIntervalScale()));
        eruption.force(phase, level.random, Galacticraft.CONFIG.volcanoIntervalScale());
        state.setDirty();
        Long2ObjectOpenHashMap<VolcanoSite> active = ACTIVE.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>());
        active.put(best.id, best);
        PINNED.computeIfAbsent(level, l -> new it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap()).put(best.id, level.getGameTime() + PIN_TICKS);
        sync(level, state, active, true);
        return best;
    }

    @Nullable
    public static VolcanoSite nearest(VolcanoField field, Vec3 near, double range) {
        VolcanoSite best = null;
        double bestD = Double.MAX_VALUE;
        for (VolcanoSite site : field.eruptiveSitesNear(near.x, near.z, range)) {
            double d = Math.hypot(site.cx - near.x, site.cz - near.z);
            if (d < bestD) {
                bestD = d;
                best = site;
            }
        }
        return best;
    }

    private static void sync(ServerLevel level, VenusVolcanoState state, Long2ObjectOpenHashMap<VolcanoSite> active, boolean enabled) {
        for (ServerPlayer player : level.players()) {
            List<VolcanoSyncPayload.Entry> entries = new ArrayList<>();
            for (VolcanoSite site : active.values()) {
                if (Math.hypot(site.cx - player.getX(), site.cz - player.getZ()) > SYNC_RANGE) continue;
                VolcanoEruption eruption = state.get(site.id);
                VolcanoPhase phase = eruption == null || !enabled ? VolcanoPhase.DORMANT : eruption.phase();
                float intensity = eruption == null || !enabled ? 0.0F : eruption.intensity();
                BlockPos vent = site.ventPos();
                entries.add(new VolcanoSyncPayload.Entry(site.id, vent.getX(), vent.getY(), vent.getZ(),
                        (byte) site.kind.ordinal(), phase.id(), intensity, (float) site.radius));
            }
            NetworkManager.sendToPlayer(player, new VolcanoSyncPayload(entries));
        }
    }
}

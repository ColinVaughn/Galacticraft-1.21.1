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

import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class VolcanoEruption {
    public static final int CHANNELS = 3;

    public final long siteId;
    public final VolcanoKind kind;
    private VolcanoPhase phase = VolcanoPhase.DORMANT;
    private int ticksIntoPhase;
    private int phaseDuration;
    private float peak;
    final int[] channelProgress = new int[CHANNELS];
    /** Packed lava sources still to cool; tracked here so flows cool after their chunks unload. */
    final LongArrayList lava = new LongArrayList();
    /** Ticks until the next explosive blast; negative until the manager first sees this eruption. Not saved. */
    int blastIn = -1;

    VolcanoEruption(long siteId, VolcanoKind kind) {
        this.siteId = siteId;
        this.kind = kind;
    }

    /** Starts part-way through its quiet spell so neighbors don't erupt in lockstep. */
    static VolcanoEruption fresh(long siteId, VolcanoKind kind, RandomSource random, float intervalScale) {
        VolcanoEruption eruption = new VolcanoEruption(siteId, kind);
        eruption.phaseDuration = Math.max(200, (int) (dormantTicks(kind, random, intervalScale) * (0.1F + random.nextFloat() * 0.9F)));
        return eruption;
    }

    static int dormantTicks(VolcanoKind kind, RandomSource random, float intervalScale) {
        int base = kind == VolcanoKind.SHIELD ? 24000 + random.nextInt(24000) : 12000 + random.nextInt(12000);
        return Math.max(200, Math.round(base * Math.max(0.01F, intervalScale)));
    }

    /** @return true when the phase changed. */
    boolean tick(RandomSource random, float intervalScale) {
        if (++this.ticksIntoPhase < this.phaseDuration) return false;
        advance(random, intervalScale);
        return true;
    }

    void advance(RandomSource random, float intervalScale) {
        switch (this.phase) {
            case DORMANT -> set(VolcanoPhase.UNREST, 2400 + random.nextInt(1200));
            case UNREST -> {
                set(VolcanoPhase.ERUPTING, 2400 + random.nextInt(2400));
                this.peak = 0.7F + random.nextFloat() * 0.3F;
                java.util.Arrays.fill(this.channelProgress, 0);
            }
            case ERUPTING -> set(VolcanoPhase.WANING, 2400 + random.nextInt(2400));
            case WANING -> set(VolcanoPhase.DORMANT, dormantTicks(this.kind, random, intervalScale));
        }
    }

    void force(VolcanoPhase phase, RandomSource random, float intervalScale) {
        switch (phase) {
            case DORMANT -> set(VolcanoPhase.DORMANT, dormantTicks(this.kind, random, intervalScale));
            case UNREST -> set(VolcanoPhase.UNREST, 2400 + random.nextInt(1200));
            case ERUPTING -> {
                set(VolcanoPhase.ERUPTING, 2400 + random.nextInt(2400));
                this.peak = 0.7F + random.nextFloat() * 0.3F;
                java.util.Arrays.fill(this.channelProgress, 0);
            }
            case WANING -> set(VolcanoPhase.WANING, 2400 + random.nextInt(2400));
        }
    }

    private void set(VolcanoPhase phase, int duration) {
        this.phase = phase;
        this.blastIn = -1;
        this.ticksIntoPhase = 0;
        this.phaseDuration = Math.max(1, duration);
    }

    public VolcanoPhase phase() {
        return this.phase;
    }

    public int ticksIntoPhase() {
        return this.ticksIntoPhase;
    }

    public float progress() {
        return Mth.clamp((float) this.ticksIntoPhase / this.phaseDuration, 0.0F, 1.0F);
    }

    public int ticksLeft() {
        return Math.max(0, this.phaseDuration - this.ticksIntoPhase);
    }

    public float intensity() {
        float p = progress();
        return switch (this.phase) {
            case DORMANT -> 0.0F;
            case UNREST -> 0.15F * p;
            case ERUPTING -> this.peak * Math.min(1.0F, 0.2F + p / 0.15F);
            case WANING -> this.peak * (1.0F - p) * 0.6F;
        };
    }

    public int pendingLava() {
        return this.lava.size();
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("id", this.siteId);
        tag.putByte("kind", (byte) this.kind.ordinal());
        tag.putByte("phase", this.phase.id());
        tag.putInt("ticks", this.ticksIntoPhase);
        tag.putInt("duration", this.phaseDuration);
        tag.putFloat("peak", this.peak);
        tag.putIntArray("channels", this.channelProgress);
        tag.putLongArray("lava", this.lava.toLongArray());
        return tag;
    }

    static VolcanoEruption load(CompoundTag tag) {
        VolcanoEruption eruption = new VolcanoEruption(tag.getLong("id"), VolcanoKind.byId(tag.getByte("kind")));
        eruption.phase = VolcanoPhase.byId(tag.getByte("phase"));
        eruption.ticksIntoPhase = tag.getInt("ticks");
        eruption.phaseDuration = Math.max(1, tag.getInt("duration"));
        eruption.peak = tag.getFloat("peak");
        int[] channels = tag.getIntArray("channels");
        System.arraycopy(channels, 0, eruption.channelProgress, 0, Math.min(channels.length, CHANNELS));
        eruption.lava.addElements(0, tag.getLongArray("lava"));
        return eruption;
    }
}

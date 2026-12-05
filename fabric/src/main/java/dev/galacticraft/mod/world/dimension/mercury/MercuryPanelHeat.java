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

package dev.galacticraft.mod.world.dimension.mercury;

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.dimension.solarflare.MercurySolarFlareManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class MercuryPanelHeat {
    public static final double SOLAR_BOOST = 5.0;
    public static final float HOT = 0.6F;
    static final float CUT_OUT = 1.0F;
    static final float RESTART = 0.55F;
    static final int TRIP_TICKS = 1200;
    static final float FLARE_TRIP_INTENSITY = 0.6F;
    static final int ARRESTOR_RANGE = 6;
    /** In ticks of full cooling. */
    static final float ICE_LIFE = 12000.0F;

    private static final Direction[] COOLING_SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};

    private float heat;
    private boolean overheated;
    private int tripped;
    private float iceWear;
    private int arrestorCheck;
    private boolean guarded;

    public float heat() {
        return this.heat;
    }

    public boolean overheated() {
        return this.overheated;
    }

    public boolean tripped() {
        return this.tripped > 0;
    }

    public float efficiency() {
        if (this.heat <= HOT) return 1.0F;
        return 1.0F - 0.4F * (this.heat - HOT) / (CUT_OUT - HOT);
    }

    /** @return true when saved state changed. */
    public boolean tick(ServerLevel level, BlockPos pos, int blocked) {
        float before = this.heat;
        int trippedBefore = this.tripped;
        double sun = MercurySun.sunHeight(level);
        boolean exposed = blocked < 9;

        float gain = exposed && sun > 0.0 ? heatingRate(MercurySun.sunlitCelsius(sun)) * (9 - blocked) / 9.0F : 0.0F;
        float loss = sun > 0.0 ? 0.0004F : 0.002F;
        float iceCooling = 0.0F;
        BlockPos melting = null;
        for (Direction side : COOLING_SIDES) {
            BlockPos at = pos.relative(side);
            BlockState state = level.getBlockState(at);
            float c = coolingOf(state);
            if (c <= 0.0F) continue;
            loss += c;
            if (!state.is(GCBlocks.HEAT_SINK)) {
                iceCooling += c;
                melting = at;
            }
        }
        this.heat = clamp01(this.heat + gain - loss);
        if (this.heat >= CUT_OUT) this.overheated = true;
        else if (this.heat <= RESTART) this.overheated = false;

        if (melting != null && gain > 0.0F) {
            this.iceWear += iceCooling / 0.0006F;
            if (this.iceWear >= ICE_LIFE) {
                this.iceWear = 0.0F;
                level.setBlockAndUpdate(melting, Blocks.AIR.defaultBlockState());
                level.sendParticles(ParticleTypes.CLOUD, melting.getX() + 0.5, melting.getY() + 0.7, melting.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.02);
            }
        }
        if (this.overheated && level.random.nextInt(10) == 0) {
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 2.4, pos.getZ() + 0.5, 2, 0.8, 0.1, 0.8, 0.01);
        }

        if (this.tripped > 0) this.tripped--;
        if (--this.arrestorCheck <= 0) {
            this.arrestorCheck = 40;
            this.guarded = hasArrestorNear(level, pos);
        }
        if (exposed && !this.guarded && this.tripped == 0 && MercurySolarFlareManager.currentIntensity(level) > FLARE_TRIP_INTENSITY) {
            this.tripped = TRIP_TICKS;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 2.2, pos.getZ() + 0.5, 30, 1.0, 0.3, 1.0, 0.3);
            level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.6F, 1.6F);
        }
        return this.heat != before || this.tripped != trippedBefore && (this.tripped == 0 || trippedBefore == 0);
    }

    /** Zero below 180 °C; full noon sun reaches cut-out in about 40 s. */
    static float heatingRate(int celsius) {
        return Math.max(0.0F, (celsius - 180) / 250.0F) * 0.0012F;
    }

    static float coolingOf(BlockState state) {
        if (state.is(GCBlocks.HEAT_SINK)) return 0.0007F;
        if (state.is(GCBlocks.POLAR_ICE)) return 0.0009F;
        if (state.is(BlockTags.ICE)) return 0.0005F;
        return 0.0F;
    }

    private static boolean hasArrestorNear(ServerLevel level, BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-ARRESTOR_RANGE, -2, -ARRESTOR_RANGE), pos.offset(ARRESTOR_RANGE, 4, ARRESTOR_RANGE))) {
            if (level.getBlockState(at).is(GCBlocks.SURGE_ARRESTOR)) return true;
        }
        return false;
    }

    public void save(CompoundTag tag) {
        if (this.heat > 0.0F) tag.putFloat("MercuryHeat", this.heat);
        if (this.overheated) tag.putBoolean("Overheated", true);
        if (this.tripped > 0) tag.putInt("FlareTripped", this.tripped);
        if (this.iceWear > 0.0F) tag.putFloat("IceWear", this.iceWear);
    }

    public void load(CompoundTag tag) {
        this.heat = tag.getFloat("MercuryHeat");
        this.overheated = tag.getBoolean("Overheated");
        this.tripped = tag.getInt("FlareTripped");
        this.iceWear = tag.getFloat("IceWear");
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(1.0F, v);
    }
}

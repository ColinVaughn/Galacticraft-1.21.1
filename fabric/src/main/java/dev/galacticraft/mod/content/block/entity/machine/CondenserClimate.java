/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.content.block.entity.machine;

import dev.galacticraft.api.gas.Gases;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluid;

public final class CondenserClimate {
    /** mB per second in Earth air under clear skies in a temperate biome. */
    public static final int BASE_RATE = 12;
    private static final double EARTH_VAPOR_PPM = 25_000;
    /** Sealed habitats stay faintly humid even on planets without water vapor. */
    private static final double HABITAT_VAPOR = 0.25;
    private static final ResourceKey<Fluid> WATER_VAPOR = ResourceKey.create(Registries.FLUID, Gases.WATER_VAPOR_ID);

    public record Sample(boolean blocked, int humidityPercent, int millibucketsPerSecond) {
        public static final Sample BLOCKED = new Sample(true, 0, 0);
    }

    private CondenserClimate() {}

    public static Sample sample(ServerLevel level, BlockPos pos) {
        BlockPos intake = pos.above();
        if (!level.getBlockState(intake).getCollisionShape(level, intake).isEmpty()) return Sample.BLOCKED;
        if (level.dimensionType().ultraWarm()) return new Sample(false, 0, 0);

        double vapor = vaporRelativeToEarth(level);
        double climate;
        if (vapor > 0) {
            climate = biomeFactor(level.getBiome(pos).value(), pos);
            if (level.isRainingAt(intake)) climate *= 2;
        } else if (level.isBreathable(intake)) {
            vapor = HABITAT_VAPOR;
            climate = 1;
        } else {
            return new Sample(false, 0, 0);
        }
        return of(vapor * climate);
    }

    /** {@code moisture} is 1 for Earth air in a temperate biome under clear skies. */
    public static Sample of(double moisture) {
        int humidity = (int) Math.round(Mth.clamp(moisture / 2.5, 0, 1) * 100);
        return new Sample(false, humidity, (int) Math.round(BASE_RATE * moisture));
    }

    static double vaporRelativeToEarth(Level level) {
        if (level.dimension() == Level.OVERWORLD) return 1;
        var body = level.galacticraft$getCelestialBody();
        if (body == null) return 0;
        var atmosphere = body.value().atmosphere();
        return Math.max(0, atmosphere.composition().getDouble(WATER_VAPOR) / EARTH_VAPOR_PPM * atmosphere.pressure());
    }

    static double biomeFactor(Biome biome, BlockPos pos) {
        return switch (biome.getPrecipitationAt(pos)) {
            case NONE -> 0.25;
            case SNOW -> 0.5;
            case RAIN -> biome.getBaseTemperature() >= 0.95F ? 1.25 : 1;
        };
    }
}

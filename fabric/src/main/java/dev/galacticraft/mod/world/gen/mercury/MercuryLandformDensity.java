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

package dev.galacticraft.mod.world.gen.mercury;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.galacticraft.mod.Constant;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Mercury's landforms as a density function ({@code galacticraft:mercury_landforms}). {@code solid} is the landform's
 * own ground (positive below its target height), {@code weight} is how much it overrides the normal terrain (0 to 1),
 * and the final density lerps between the two. {@code biome_signal} is added to the biome-only weirdness so the
 * cold-trap, Caloris and chaotic-terrain biomes line up with the shapes.
 */
public final class MercuryLandformDensity implements DensityFunction.SimpleFunction {
    public static final double COLD_TRAP_SIGNAL = 10.0;
    public static final double CALORIS_SIGNAL = 16.0;
    public static final double CHAOS_SIGNAL = 22.0;

    public static final MapCodec<MercuryLandformDensity> DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NoiseHolder.CODEC.fieldOf("seed_noise").forGetter(MercuryLandformDensity::seedNoise),
            Mode.CODEC.fieldOf("mode").forGetter(MercuryLandformDensity::mode)
    ).apply(instance, MercuryLandformDensity::new));
    public static final KeyDispatchDataCodec<MercuryLandformDensity> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);

    private final NoiseHolder seedNoise;
    private final Mode mode;
    @Nullable
    private final MercuryLandforms field;

    public MercuryLandformDensity(NoiseHolder seedNoise, Mode mode) {
        this.seedNoise = seedNoise;
        this.mode = mode;
        NormalNoise noise = seedNoise.noise();
        this.field = noise == null ? null : MercuryLandforms.forNoise(noise);
    }

    public static void register() {
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Constant.id("mercury_landforms"), DATA_CODEC);
    }

    public NoiseHolder seedNoise() {
        return this.seedNoise;
    }

    public Mode mode() {
        return this.mode;
    }

    @Override
    public double compute(FunctionContext context) {
        if (this.field == null) return this.mode.neutral;
        MercuryLandforms.Column column = this.field.column(context.blockX(), context.blockZ());
        return switch (this.mode) {
            case SOLID -> column.weight > 0.0 ? Math.max(-1.0, Math.min(1.0, (column.height - context.blockY()) / 4.0)) : -1.0;
            case WEIGHT -> column.weight;
            case BIOME_SIGNAL -> switch (column.zone) {
                case MercuryLandforms.COLD_TRAP -> COLD_TRAP_SIGNAL;
                case MercuryLandforms.CALORIS -> CALORIS_SIGNAL;
                case MercuryLandforms.CHAOS -> CHAOS_SIGNAL;
                default -> 0.0;
            };
        };
    }

    @Override
    public @NotNull DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new MercuryLandformDensity(visitor.visitNoise(this.seedNoise), this.mode));
    }

    @Override
    public double minValue() {
        return this.mode == Mode.SOLID ? -1.0 : 0.0;
    }

    @Override
    public double maxValue() {
        return switch (this.mode) {
            case SOLID, WEIGHT -> 1.0;
            case BIOME_SIGNAL -> CHAOS_SIGNAL;
        };
    }

    @Override
    public @NotNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    public enum Mode implements StringRepresentable {
        SOLID("solid", -1.0),
        WEIGHT("weight", 0.0),
        BIOME_SIGNAL("biome_signal", 0.0);

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        private final String name;
        final double neutral;

        Mode(String name, double neutral) {
            this.name = name;
            this.neutral = neutral;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }
    }
}

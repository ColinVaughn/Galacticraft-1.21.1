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

package dev.galacticraft.mod.world.gen.volcano;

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
 * Venus volcano terrain: {@code solid} is max-ed with the normal terrain, {@code carve} (lava tubes and skylights) is
 * min-ed over everything, and {@code biome_signal} is added to the biome-only weirdness.
 * The {@code seed_noise} holder is how the function learns the world seed: the router's noise wiring swaps in
 * the seeded noise, and {@link VolcanoField#forNoise} folds that into the field seed.
 */
public final class VenusVolcanoDensity implements DensityFunction.SimpleFunction {
    public static final double FLANK_SIGNAL = 10.0;
    public static final double CALDERA_SIGNAL = 16.0;

    public static final MapCodec<VenusVolcanoDensity> DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NoiseHolder.CODEC.fieldOf("seed_noise").forGetter(VenusVolcanoDensity::seedNoise),
            Mode.CODEC.fieldOf("mode").forGetter(VenusVolcanoDensity::mode)
    ).apply(instance, VenusVolcanoDensity::new));
    public static final KeyDispatchDataCodec<VenusVolcanoDensity> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);

    private final NoiseHolder seedNoise;
    private final Mode mode;
    @Nullable
    private final VolcanoField field;

    public VenusVolcanoDensity(NoiseHolder seedNoise, Mode mode) {
        this.seedNoise = seedNoise;
        this.mode = mode;
        NormalNoise noise = seedNoise.noise();
        this.field = noise == null ? null : VolcanoField.forNoise(noise);
    }

    public static void register() {
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Constant.id("venus_volcanoes"), DATA_CODEC);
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
        VolcanoColumn column = this.field.column(context.blockX(), context.blockZ());
        return switch (this.mode) {
            case SOLID -> column.hasVolcano() ? Math.max(-1.0, Math.min(1.0, (column.height - context.blockY()) / 4.0)) : -1.0;
            case CARVE -> column.hasCavities() ? column.carve(context.blockY() + 0.5) : 1.0;
            case BIOME_SIGNAL -> switch (column.zone) {
                case VolcanoField.CALDERA_ZONE -> CALDERA_SIGNAL;
                case VolcanoField.FLANK_ZONE -> FLANK_SIGNAL;
                default -> 0.0;
            };
        };
    }

    @Override
    public @NotNull DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new VenusVolcanoDensity(visitor.visitNoise(this.seedNoise), this.mode));
    }

    @Override
    public double minValue() {
        return this.mode == Mode.BIOME_SIGNAL ? 0.0 : -1.0;
    }

    @Override
    public double maxValue() {
        return this.mode == Mode.BIOME_SIGNAL ? CALDERA_SIGNAL : 1.0;
    }

    @Override
    public @NotNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    public enum Mode implements StringRepresentable {
        SOLID("solid", -1.0),
        CARVE("carve", 1.0),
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

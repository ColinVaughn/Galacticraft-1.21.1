/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.world.gen;

import dev.galacticraft.mod.Constant;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class GCNoiseData {
    public static final ResourceKey<NormalNoise.NoiseParameters> MOON_SURFACE_PATCHES = createKey("moon/surface_patches");
    public static final ResourceKey<NormalNoise.NoiseParameters> MOON_SURFACE_DETAIL = createKey("moon/surface_detail");
    public static final ResourceKey<NormalNoise.NoiseParameters> VENUS_SURFACE_PATCHES = createKey("venus/surface_patches");
    public static final ResourceKey<NormalNoise.NoiseParameters> VENUS_SURFACE_DETAIL = createKey("venus/surface_detail");
    /** Only sampled to derive the per-world volcano layout seed (see VolcanoField.forNoise). */
    public static final ResourceKey<NormalNoise.NoiseParameters> VENUS_VOLCANO_SEED = createKey("venus/volcano_seed");
    public static final ResourceKey<NormalNoise.NoiseParameters> MERCURY_LANDFORM_SEED = createKey("mercury/landform_seed");
    public static final ResourceKey<NormalNoise.NoiseParameters> MERCURY_SURFACE_PATCHES = createKey("mercury/surface_patches");
    public static final ResourceKey<NormalNoise.NoiseParameters> MERCURY_SURFACE_DETAIL = createKey("mercury/surface_detail");
    public static final ResourceKey<NormalNoise.NoiseParameters> EROSION = createKey("moon/erosion");
    public static final ResourceKey<NormalNoise.NoiseParameters> BASALT_MARE = createKey("moon/basalt_mare");
    public static final ResourceKey<NormalNoise.NoiseParameters> BASALT_MARE_HEIGHT = createKey("moon/basalt_mare_height");

    private static ResourceKey<NormalNoise.NoiseParameters> createKey(String id) {
        return ResourceKey.create(Registries.NOISE, Constant.id(id));
    }

    public static void bootstrapRegistries(BootstrapContext<NormalNoise.NoiseParameters> context) {
        register(context, MOON_SURFACE_PATCHES, -5, 1.0, 0.5);
        register(context, MOON_SURFACE_DETAIL, -3, 1.0, 0.5);
        register(context, VENUS_SURFACE_PATCHES, -4, 1.0, 0.5);
        register(context, VENUS_SURFACE_DETAIL, -3, 1.0, 0.5);
        register(context, VENUS_VOLCANO_SEED, 0, 1.0);
        register(context, MERCURY_LANDFORM_SEED, 0, 1.0);
        register(context, MERCURY_SURFACE_PATCHES, -5, 1.0, 0.5);
        register(context, MERCURY_SURFACE_DETAIL, -3, 1.0, 0.5);
//        register(context, EROSION, -11, 1, 1, 0, 1, 1);
//        register(context, BASALT_MARE, 5, 0, 0.1, 0.2, 0.1, 0, 0, 0, 0);
//        register(context, BASALT_MARE_HEIGHT, -12, 0.3);
    }

    private static void register(
            BootstrapContext<NormalNoise.NoiseParameters> context,
            ResourceKey<NormalNoise.NoiseParameters> key,
            int firstOctave,
            double amplitude,
            double... otherAmplitudes
    ) {
        context.register(key, new NormalNoise.NoiseParameters(firstOctave, amplitude, otherAmplitudes));
    }
}

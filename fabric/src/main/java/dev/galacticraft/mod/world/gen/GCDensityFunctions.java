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

import dev.galacticraft.mod.world.gen.volcano.VenusVolcanoDensity;
import dev.galacticraft.mod.world.gen.mercury.MercuryLandformDensity;

import dev.galacticraft.mod.Constant;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;

public class GCDensityFunctions {
    public static final ResourceKey<DensityFunction> NOODLES = createKey("caves/noodles");

    public static final class Moon {
        public static final ResourceKey<DensityFunction> EROSION = createKey("moon/erosion");
        public static final ResourceKey<DensityFunction> FINAL_DENSITY = createKey("moon/final_density");
    }

    public static final class Venus {
        public static final ResourceKey<DensityFunction> SLOPED_CHEESE = createKey("venus/sloped_cheese");
        public static final ResourceKey<DensityFunction> FINAL_DENSITY = createKey("venus/final_density");
        public static final ResourceKey<DensityFunction> VOLCANO_SOLID = createKey("venus/volcano_solid");
        public static final ResourceKey<DensityFunction> VOLCANO_CARVE = createKey("venus/volcano_carve");
        public static final ResourceKey<DensityFunction> VOLCANO_BIOME_SIGNAL = createKey("venus/volcano_biome_signal");
    }

    public static final class Mercury {
        public static final ResourceKey<DensityFunction> SLOPED_CHEESE = createKey("mercury/sloped_cheese");
        public static final ResourceKey<DensityFunction> FINAL_DENSITY = createKey("mercury/final_density");
        public static final ResourceKey<DensityFunction> LANDFORM_SOLID = createKey("mercury/landform_solid");
        public static final ResourceKey<DensityFunction> LANDFORM_WEIGHT = createKey("mercury/landform_weight");
        public static final ResourceKey<DensityFunction> LANDFORM_BIOME_SIGNAL = createKey("mercury/landform_biome_signal");
    }

    public static final class Asteroid {
        public static final ResourceKey<DensityFunction> FINAL_DENSITY = createKey("asteroid/final_density");
    }

    private static ResourceKey<DensityFunction> createKey(String id) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Constant.id(id));
    }

    public static void bootstrapRegistries(BootstrapContext<DensityFunction> context) {
        var vanillaRegistry = context.lookup(Registries.DENSITY_FUNCTION);
        var noiseRegistry = context.lookup(Registries.NOISE);
        DensityFunction shiftX = getFunction(vanillaRegistry, NoiseRouterData.SHIFT_X);
        DensityFunction shiftZ = getFunction(vanillaRegistry, NoiseRouterData.SHIFT_Z);
        DensityFunction y = getFunction(vanillaRegistry, NoiseRouterData.Y);

//        DensityFunction noodles = registerAndWrap(context, NOODLES, DensityFunctions.rangeChoice(
//                DensityFunctions.interpolated(
//                        DensityFunctions.rangeChoice(
//                                y, -25, 45,
//                                DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE), 1, 1),
//                                DensityFunctions.constant(-1)
//                        )
//                ),
//                -1000000, 0, DensityFunctions.constant(64),
//                DensityFunctions.add(
//                        DensityFunctions.interpolated(
//                                DensityFunctions.rangeChoice(
//                                        y, -25, 45,
//                                        DensityFunctions.add(
//                                                DensityFunctions.constant(-0.07500000000000001),
//                                                DensityFunctions.mul(
//                                                        DensityFunctions.constant(-0.025),
//                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_THICKNESS), 1, 1)
//                                                )
//                                        ),
//                                        DensityFunctions.constant(0)
//                                )
//                        ),
//                        DensityFunctions.mul(
//                                DensityFunctions.constant(1.5),
//                                DensityFunctions.max(
//                                        DensityFunctions.interpolated(
//                                                DensityFunctions.rangeChoice(
//                                                        y, -25, 45,
//                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_RIDGE_A), 2.6666666666666665, 2.6666666666666665),
//                                                        DensityFunctions.zero()
//                                                )
//                                        ).abs(),
//                                        DensityFunctions.interpolated(
//                                                DensityFunctions.rangeChoice(
//                                                        y, -25, 45,
//                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_RIDGE_B), 2.6666666666666665, 2.6666666666666665),
//                                                        DensityFunctions.zero()
//                                                    )
//                                        ).abs()
//                                )
//                        )
//                )
//        ));
//        DensityFunction erosion = registerAndWrap(context, Moon.EROSION, DensityFunctions.flatCache(
//              DensityFunctions.shiftedNoise2d(
//                      shiftX, shiftZ, 1.0, noiseRegistry.getOrThrow(GCNoiseData.EROSION)
//              )
//        ));
//        context.register(Moon.FINAL_DENSITY, DensityFunctions.min(
//                DensityFunctions.add(
//                        DensityFunctions.interpolated(
//                                DensityFunctions.blendDensity(
//                                        DensityFunctions.rangeChoice(
//                                                erosion, 0.05, 2.000000000000001,
//                                                DensityFunctions.yClampedGradient(-64, 190, 1, -1),
//                                                DensityFunctions.yClampedGradient(-64, 200, 1, -1)
//                                        )
//                                )
//                        ),
//                        DensityFunctions.add(
//                                DensityFunctions.noise(noiseRegistry.getOrThrow(GCNoiseData.BASALT_MARE), 0.00005, 0.0007),
//                                DensityFunctions.noise(noiseRegistry.getOrThrow(GCNoiseData.BASALT_MARE_HEIGHT), 0, 0)
//                        )
//                ),
//                noodles
//            )
//        );

        // Reuse the overworld sloped-cheese chain for Venus terrain.
        DensityFunction venusDepth = getFunction(vanillaRegistry, NoiseRouterData.DEPTH);
        DensityFunction venusFactor = getFunction(vanillaRegistry, NoiseRouterData.FACTOR);
        DensityFunction venusJaggedness = getFunction(vanillaRegistry, NoiseRouterData.JAGGEDNESS);
        DensityFunction venusBase3d = BlendedNoise.createUnseeded(0.25, 0.375, 80.0, 160.0, 8.0);
        DensityFunction venusJaggedNoise = DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
        DensityFunction venusSlopedCheese = registerAndWrap(context, Venus.SLOPED_CHEESE, DensityFunctions.add(
                DensityFunctions.mul(
                        DensityFunctions.constant(4.0),
                        DensityFunctions.mul(
                                DensityFunctions.add(venusDepth, DensityFunctions.mul(venusJaggedness, venusJaggedNoise.halfNegative())),
                                venusFactor
                        ).quarterNegative()
                ),
                venusBase3d.squeeze().clamp(-0.2, 0.2)
        ));
        // Neither volcanoes nor lava tubes are interpolated, so tubes and crater walls keep block-level detail.
        DensityFunction.NoiseHolder volcanoSeed = new DensityFunction.NoiseHolder(noiseRegistry.getOrThrow(GCNoiseData.VENUS_VOLCANO_SEED));
        DensityFunction volcanoSolid = registerAndWrap(context, Venus.VOLCANO_SOLID, new VenusVolcanoDensity(volcanoSeed, VenusVolcanoDensity.Mode.SOLID));
        DensityFunction volcanoCarve = registerAndWrap(context, Venus.VOLCANO_CARVE, new VenusVolcanoDensity(volcanoSeed, VenusVolcanoDensity.Mode.CARVE));
        context.register(Venus.VOLCANO_BIOME_SIGNAL, new VenusVolcanoDensity(volcanoSeed, VenusVolcanoDensity.Mode.BIOME_SIGNAL));
        context.register(Venus.FINAL_DENSITY, DensityFunctions.min(
                DensityFunctions.max(DensityFunctions.interpolated(DensityFunctions.blendDensity(venusSlopedCheese)), volcanoSolid),
                volcanoCarve));

        // Mercury uses the same chain with stronger jaggedness for scarps and ridges.
        DensityFunction mercuryDepth = getFunction(vanillaRegistry, NoiseRouterData.DEPTH);
        DensityFunction mercuryFactor = getFunction(vanillaRegistry, NoiseRouterData.FACTOR);
        DensityFunction mercuryJaggedness = getFunction(vanillaRegistry, NoiseRouterData.JAGGEDNESS);
        DensityFunction mercuryBase3d = BlendedNoise.createUnseeded(0.25, 0.375, 80.0, 160.0, 8.0);
        DensityFunction mercuryJaggedNoise = DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
        DensityFunction mercurySlopedCheese = registerAndWrap(context, Mercury.SLOPED_CHEESE, DensityFunctions.add(
                DensityFunctions.mul(
                        DensityFunctions.constant(4.0),
                        DensityFunctions.mul(
                                DensityFunctions.add(mercuryDepth, DensityFunctions.mul(
                                        DensityFunctions.mul(mercuryJaggedness, DensityFunctions.constant(1.8)),
                                        mercuryJaggedNoise.halfNegative()
                                )),
                                mercuryFactor
                        ).quarterNegative()
                ),
                mercuryBase3d.squeeze().clamp(-0.22, 0.22)
        ));
        // Inline the vanilla noodle cave function so Mercury stays self-contained.
        DensityFunction mercuryNoodles = DensityFunctions.rangeChoice(
                DensityFunctions.interpolated(
                        DensityFunctions.rangeChoice(
                                y, -25, 45,
                                DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE), 1, 1),
                                DensityFunctions.constant(-1)
                        )
                ),
                -1000000, 0, DensityFunctions.constant(64),
                DensityFunctions.add(
                        DensityFunctions.interpolated(
                                DensityFunctions.rangeChoice(
                                        y, -25, 45,
                                        DensityFunctions.add(
                                                DensityFunctions.constant(-0.07500000000000001),
                                                DensityFunctions.mul(
                                                        DensityFunctions.constant(-0.025),
                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_THICKNESS), 1, 1)
                                                )
                                        ),
                                        DensityFunctions.constant(0)
                                )
                        ),
                        DensityFunctions.mul(
                                DensityFunctions.constant(1.5),
                                DensityFunctions.max(
                                        DensityFunctions.interpolated(
                                                DensityFunctions.rangeChoice(
                                                        y, -25, 45,
                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_RIDGE_A), 2.6666666666666665, 2.6666666666666665),
                                                        DensityFunctions.zero()
                                                )
                                        ).abs(),
                                        DensityFunctions.interpolated(
                                                DensityFunctions.rangeChoice(
                                                        y, -25, 45,
                                                        DensityFunctions.noise(noiseRegistry.getOrThrow(Noises.NOODLE_RIDGE_B), 2.6666666666666665, 2.6666666666666665),
                                                        DensityFunctions.zero()
                                                )
                                        ).abs()
                                )
                        )
                )
        );
        // Carve out the deep interior so the aquifer can form a lava sea below y = -8.
        DensityFunction mercuryDeepSea = DensityFunctions.mul(
                DensityFunctions.constant(-8.0),
                DensityFunctions.min(
                        DensityFunctions.yClampedGradient(-26, -22, 0.0, 1.0), // solid below -26 (floor/bedrock)
                        DensityFunctions.yClampedGradient(-12, -6, 1.0, 0.0)   // solid crust above -6
                )
        );
        // Landforms (cold-trap craters, Caloris Basin, chaotic terrain) override the terrain by weight, per block so
        // crater walls stay crisp; the lava-sea hollow applies under them too.
        DensityFunction.NoiseHolder landformSeed = new DensityFunction.NoiseHolder(noiseRegistry.getOrThrow(GCNoiseData.MERCURY_LANDFORM_SEED));
        DensityFunction landformSolid = registerAndWrap(context, Mercury.LANDFORM_SOLID, new MercuryLandformDensity(landformSeed, MercuryLandformDensity.Mode.SOLID));
        DensityFunction landformWeight = registerAndWrap(context, Mercury.LANDFORM_WEIGHT, new MercuryLandformDensity(landformSeed, MercuryLandformDensity.Mode.WEIGHT));
        context.register(Mercury.LANDFORM_BIOME_SIGNAL, new MercuryLandformDensity(landformSeed, MercuryLandformDensity.Mode.BIOME_SIGNAL));
        DensityFunction mercuryBase = DensityFunctions.interpolated(DensityFunctions.blendDensity(
                DensityFunctions.add(mercurySlopedCheese, mercuryDeepSea)));
        DensityFunction mercuryLandform = DensityFunctions.add(landformSolid, mercuryDeepSea);
        context.register(Mercury.FINAL_DENSITY, DensityFunctions.min(
                DensityFunctions.add(mercuryBase, DensityFunctions.mul(landformWeight,
                        DensityFunctions.add(mercuryLandform, DensityFunctions.mul(DensityFunctions.constant(-1.0), mercuryBase)))),
                mercuryNoodles));

        context.register(Asteroid.FINAL_DENSITY, DensityFunctions.add(
                DensityFunctions.yClampedGradient(0, 90, 1, -1),
                BlendedNoise.createUnseeded(0.25, 0.375, 80.0, 160.0, 8.0)
        ));
    }

    private static DensityFunction registerAndWrap(BootstrapContext<DensityFunction> context, ResourceKey<DensityFunction> key, DensityFunction densityFunction) {
        return new DensityFunctions.HolderHolder(context.register(key, densityFunction));
    }

    public static DensityFunction getFunction(HolderGetter<DensityFunction> densityFunctions, ResourceKey<DensityFunction> key) {
        return new DensityFunctions.HolderHolder(densityFunctions.getOrThrow(key));
    }
}

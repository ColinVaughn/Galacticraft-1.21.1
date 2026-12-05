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

package dev.galacticraft.mod.world.biome.source;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.mixin.MultiNoiseBiomeSourceParameterListPresetAccessor;
import dev.galacticraft.mod.world.biome.GCBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.Climate.Parameter;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Function;

public class GCMultiNoiseBiomeSourceParameterLists {
    private static final Parameter FULL_RANGE = Parameter.span(-1.0F, 1.0F);

    private static final Parameter RIVER_CONTINENTALNESS = Parameter.span(-0.11F, 0.55F);
    private static final Parameter SHORE_CONTINENTALNESS = Parameter.span(-0.19F, -0.11F);
    private static final Parameter NEAR_INLAND_CONTINENTALNESS = Parameter.span(-0.11F, 0.03F);
    private static final Parameter MID_INLAND_CONTINENTALNESS = Parameter.span(0.03F, 0.3F);
    private static final Parameter FAR_INLAND_CONTINENTALNESS = Parameter.span(0.3F, 1.0F);

    private static final Parameter DRY = Parameter.span(-1.0F, -0.35F);
    private static final Parameter SOMEWHAT_DRY = Parameter.span(-0.35F, -0.1F);
    private static final Parameter DEFAULT_HUMIDITY = Parameter.span(-0.1F, 0.1F);
    private static final Parameter SOMEWHAT_HUMID = Parameter.span(0.1F, 0.3F);
    private static final Parameter HUMID = Parameter.span(0.3F, 1.0F);

    private static final Parameter COLD = Parameter.span(-1.0F, -0.45F);
    private static final Parameter COOL = Parameter.span(-0.45F, -0.15F);
    private static final Parameter DEFAULT_TEMPERATURE = Parameter.span(-0.15F, 0.2F);
    private static final Parameter WARM = Parameter.span(0.2F, 0.55F);
    private static final Parameter HOT = Parameter.span(0.55F, 1.0F);


    private static final Parameter MAX_EROSION = Parameter.span(-1.0F, -0.78F); //todo better names
    private static final Parameter ERODED = Parameter.span(-0.78F, -0.375F);
    private static final Parameter MOSTLY_ERODED = Parameter.span(-0.375F, -0.2225F);
    private static final Parameter MED_EROSION = Parameter.span(-0.2225F, 0.05F);
    private static final Parameter SOMEWHAT_ERODED = Parameter.span(0.05F, 0.45F);
    private static final Parameter NOT_VERY_ERODED = Parameter.span(0.45F, 0.55F);
    private static final Parameter MIN_EROSION = Parameter.span(0.55F, 1.0F);

    private static final Parameter CAVE_DEPTH = Parameter.span(0.2F, 0.9F);

    private static final Parameter WEIRDNESS_L_MOUNTAINS = Parameter.span(-0.7666667F, -0.56666666F);
    private static final Parameter WEIRDNESS_L_PLAINS = Parameter.span(-0.56666666F, -0.4F);
    private static final Parameter WEIRDNESS_L_MIXED = Parameter.span(-0.4F, -0.26666668F);
    private static final Parameter WEIRDNESS_L_ADJ_RIVER = Parameter.span(-0.26666668F, -0.05F);
    private static final Parameter WEIRDNESS_RIVER = Parameter.span(-0.05F, 0.05F);
    private static final Parameter WEIRDNESS_H_ADJ_RIVER = Parameter.span(0.05F, 0.26666668F);
    private static final Parameter WEIRDNESS_H_MIXED = Parameter.span(0.26666668F, 0.4F);
    private static final Parameter WEIRDNESS_H_PLAINS = Parameter.span(0.4F, 0.56666666F);
    private static final Parameter WEIRDNESS_H_MOUNTAINS = Parameter.span(0.56666666F, 0.7666667F);

    public static final ResourceLocation MOON_PRESET_ID = Constant.id("moon");
    public static final ResourceLocation VENUS_PRESET_ID = Constant.id("venus");
    public static final ResourceLocation MERCURY_PRESET_ID = Constant.id("mercury");
    public static final ResourceLocation ASTEROID_PRESET_ID = Constant.id("asteroid");
    public static final MultiNoiseBiomeSourceParameterList.Preset MOON_PRESET = new MultiNoiseBiomeSourceParameterList.Preset(
            MOON_PRESET_ID, GCMultiNoiseBiomeSourceParameterLists::generateMoon
    );
    public static final MultiNoiseBiomeSourceParameterList.Preset VENUS_PRESET = new MultiNoiseBiomeSourceParameterList.Preset(
            VENUS_PRESET_ID, GCMultiNoiseBiomeSourceParameterLists::generateVenus
    );
    public static final MultiNoiseBiomeSourceParameterList.Preset MERCURY_PRESET = new MultiNoiseBiomeSourceParameterList.Preset(
            MERCURY_PRESET_ID, GCMultiNoiseBiomeSourceParameterLists::generateMercury
    );
    public static final MultiNoiseBiomeSourceParameterList.Preset ASTEROID_PRESET = new MultiNoiseBiomeSourceParameterList.Preset(
            ASTEROID_PRESET_ID, GCMultiNoiseBiomeSourceParameterLists::generateAsteroid
    );

    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> MOON = Constant.key(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, "moon");
    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> VENUS = Constant.key(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, "venus");
    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> MERCURY = Constant.key(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, "mercury");
    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> ASTEROID = Constant.key(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, "asteroid");

      // Moon placement varies only by continentalness and weirdness.
    private static final Parameter MOON_C_LOW = Parameter.span(-1.05F, -0.11F); // ocean/coast-equivalent basins
    private static final Parameter MOON_C_MID = Parameter.span(-0.11F, 0.3F);   // near/mid inland
    private static final Parameter MOON_C_HIGH = Parameter.span(0.3F, 1.0F);    // far inland uplands
    private static final Parameter MOON_W_LOW = Parameter.span(-1.0F, 0.0F);    // smoother terrain
    private static final Parameter MOON_W_HIGH = Parameter.span(0.0F, 1.0F);    // ridged/rugged terrain

    @Contract("_ -> new")
    private static <T> Climate.@NotNull ParameterList<T> generateMoon(Function<ResourceKey<Biome>, T> biomeRegistry) {
        ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
          writeMoon(builder::add, MOON_C_LOW, MOON_W_LOW, biomeRegistry.apply(GCBiomes.Moon.BASALTIC_MARE));
          writeMoon(builder::add, MOON_C_LOW, MOON_W_HIGH, biomeRegistry.apply(GCBiomes.Moon.COMET_TUNDRA));
          writeMoon(builder::add, MOON_C_MID, MOON_W_LOW, biomeRegistry.apply(GCBiomes.Moon.LUNAR_LOWLANDS));
          writeMoon(builder::add, MOON_C_MID, MOON_W_HIGH, biomeRegistry.apply(GCBiomes.Moon.RAY_CRATER_FIELD));
          writeMoon(builder::add, MOON_C_HIGH, MOON_W_LOW, biomeRegistry.apply(GCBiomes.Moon.LUNAR_HIGHLANDS));
          writeMoon(builder::add, MOON_C_HIGH, MOON_W_HIGH, biomeRegistry.apply(GCBiomes.Moon.OLIVINE_SPIKES));
          // Reserve the extreme low-continentalness corner for the cheese grove.
        writeBiomeParameters(builder::add,
                FULL_RANGE, FULL_RANGE, Parameter.span(-1.2F, -1.05F), FULL_RANGE, FULL_RANGE,
                0.0F, biomeRegistry.apply(GCBiomes.Moon.CHEESE_GROVE));

        return new Climate.ParameterList<>(builder.build());
    }

      /** Moon biome placement uses only continentalness and weirdness. */
    private static <T> void writeMoon(Consumer<Pair<Climate.ParameterPoint, T>> parameters,
                                      Parameter continentalness, Parameter weirdness, T biome) {
        writeBiomeParameters(parameters, FULL_RANGE, FULL_RANGE, continentalness, FULL_RANGE, weirdness, 0.0F, biome);
    }

    @Contract("_ -> new")
    private static <T> Climate.@NotNull ParameterList<T> generateVenus(Function<ResourceKey<Biome>, T> biomeRegistry) {
        ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
          // Venus stays hot/dry; placement varies by continentalness, erosion, and weirdness.
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                Parameter.span(NEAR_INLAND_CONTINENTALNESS, MID_INLAND_CONTINENTALNESS),
                MIN_EROSION,
                WEIRDNESS_L_MIXED,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_VOLCANIC_PLAINS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                FAR_INLAND_CONTINENTALNESS,
                MIN_EROSION,
                WEIRDNESS_H_MIXED,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_HIGHLANDS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                Parameter.span(SHORE_CONTINENTALNESS, MID_INLAND_CONTINENTALNESS),
                MED_EROSION,
                WEIRDNESS_RIVER,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_LAVA_CHANNELS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                FAR_INLAND_CONTINENTALNESS,
                MIN_EROSION,
                WEIRDNESS_H_MOUNTAINS,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_HIGHLANDS));
          // Reached only through VenusVolcanoDensity's weirdness offset (+10 flanks, +16 calderas), far past any
          // ordinary climate point.
          writeBiomeParameters(builder::add,
                FULL_RANGE,
                FULL_RANGE,
                FULL_RANGE,
                FULL_RANGE,
                Parameter.span(8.5F, 13.0F),
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_SHIELD_VOLCANO));
          writeBiomeParameters(builder::add,
                FULL_RANGE,
                FULL_RANGE,
                FULL_RANGE,
                FULL_RANGE,
                Parameter.span(13.0F, 18.5F),
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_CALDERA));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                Parameter.span(SHORE_CONTINENTALNESS, NEAR_INLAND_CONTINENTALNESS),
                SOMEWHAT_ERODED,
                WEIRDNESS_L_PLAINS,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_SULFUR_FLATS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                SHORE_CONTINENTALNESS,
                ERODED,
                WEIRDNESS_L_MOUNTAINS,
                0.0F,
                biomeRegistry.apply(GCBiomes.Venus.VENUS_LAVA_SEA));

        return new Climate.ParameterList<>(builder.build());
    }

    @Contract("_ -> new")
    private static <T> Climate.@NotNull ParameterList<T> generateMercury(Function<ResourceKey<Biome>, T> biomeRegistry) {
        ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
          // Mercury stays hot/dry; placement varies by continentalness, erosion, and weirdness.
          // Reached only through MercuryLandformDensity's weirdness offset (+10 cold trap, +16 Caloris, +22 chaotic).
          writeBiomeParameters(builder::add, FULL_RANGE, FULL_RANGE, FULL_RANGE, FULL_RANGE,
                Parameter.span(8.5F, 13.0F), 0.0F, biomeRegistry.apply(GCBiomes.Mercury.MERCURY_COLD_TRAP));
          writeBiomeParameters(builder::add, FULL_RANGE, FULL_RANGE, FULL_RANGE, FULL_RANGE,
                Parameter.span(13.0F, 19.0F), 0.0F, biomeRegistry.apply(GCBiomes.Mercury.MERCURY_CALORIS_BASIN));
          writeBiomeParameters(builder::add, FULL_RANGE, FULL_RANGE, FULL_RANGE, FULL_RANGE,
                Parameter.span(19.0F, 25.0F), 0.0F, biomeRegistry.apply(GCBiomes.Mercury.MERCURY_CHAOTIC_TERRAIN));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                Parameter.span(NEAR_INLAND_CONTINENTALNESS, MID_INLAND_CONTINENTALNESS),
                MIN_EROSION,
                WEIRDNESS_L_MIXED,
                0.0F,
                biomeRegistry.apply(GCBiomes.Mercury.MERCURY_PLAINS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                FAR_INLAND_CONTINENTALNESS,
                MIN_EROSION,
                WEIRDNESS_H_MOUNTAINS,
                0.0F,
                biomeRegistry.apply(GCBiomes.Mercury.MERCURY_HIGHLANDS));
          writeBiomeParameters(builder::add,
                HOT,
                DRY,
                SHORE_CONTINENTALNESS,
                ERODED,
                WEIRDNESS_L_MOUNTAINS,
                0.0F,
                biomeRegistry.apply(GCBiomes.Mercury.MERCURY_BASIN));

        return new Climate.ParameterList<>(builder.build());
    }

    @Contract("_ -> new")
    private static <T> Climate.@NotNull ParameterList<T> generateAsteroid(Function<ResourceKey<Biome>, T> biomeRegistry) {
        ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
        // The custom generator does not use climate to shape terrain, so continentalness and
        // weirdness form broad, stable material regions. All other axes are covered explicitly.
        writeAsteroid(builder::add, Parameter.span(-1.0F, -0.2F), Parameter.span(-1.0F, 0.0F),
                biomeRegistry.apply(GCBiomes.Asteroid.FROZEN_CLUSTER));
        writeAsteroid(builder::add, Parameter.span(-1.0F, -0.2F), Parameter.span(0.0F, 1.0F),
                biomeRegistry.apply(GCBiomes.Asteroid.ASTEROID_FIELD));
        writeAsteroid(builder::add, Parameter.span(-0.2F, 1.0F), Parameter.span(-1.0F, 0.0F),
                biomeRegistry.apply(GCBiomes.Asteroid.CARBONACEOUS_FIELD));
        writeAsteroid(builder::add, Parameter.span(-0.2F, 1.0F), Parameter.span(0.0F, 1.0F),
                biomeRegistry.apply(GCBiomes.Asteroid.METALLIC_BELT));

        return new Climate.ParameterList<>(builder.build());
    }

    private static <T> void writeAsteroid(Consumer<Pair<Climate.ParameterPoint, T>> parameters,
                                          Parameter continentalness, Parameter weirdness, T biome) {
        writeBiomeParameters(parameters, FULL_RANGE, FULL_RANGE, continentalness, FULL_RANGE, weirdness, 0.0F, biome);
    }

    private static <T> void writeBiomeParameters(
            Consumer<Pair<Climate.ParameterPoint, T>> parameters,
            Parameter temperature,
            Parameter humidity,
            Parameter continentalness,
            Parameter erosion,
            Parameter weirdness,
            float offset,
            T biome
    ) {
        parameters.accept(
                Pair.of(
                        Climate.parameters(temperature, humidity, continentalness, erosion, Parameter.point(0.0F), weirdness, offset),
                        biome
                )
        );
        parameters.accept(
                Pair.of(
                        Climate.parameters(temperature, humidity, continentalness, erosion, Parameter.point(1.0F), weirdness, offset),
                        biome
                )
        );
    }

    public static void register() {
        MultiNoiseBiomeSourceParameterListPresetAccessor.getByName().put(MOON_PRESET_ID, MOON_PRESET);
        MultiNoiseBiomeSourceParameterListPresetAccessor.getByName().put(VENUS_PRESET_ID, VENUS_PRESET);
        MultiNoiseBiomeSourceParameterListPresetAccessor.getByName().put(MERCURY_PRESET_ID, MERCURY_PRESET);
        MultiNoiseBiomeSourceParameterListPresetAccessor.getByName().put(ASTEROID_PRESET_ID, ASTEROID_PRESET);
    }

    public static void bootstrapRegistries(BootstrapContext<MultiNoiseBiomeSourceParameterList> context) {
        HolderGetter<Biome> lookup = context.lookup(Registries.BIOME);
        context.register(MOON, new MultiNoiseBiomeSourceParameterList(MOON_PRESET, lookup));
        context.register(VENUS, new MultiNoiseBiomeSourceParameterList(VENUS_PRESET, lookup));
        context.register(MERCURY, new MultiNoiseBiomeSourceParameterList(MERCURY_PRESET, lookup));
        context.register(ASTEROID, new MultiNoiseBiomeSourceParameterList(ASTEROID_PRESET, lookup));
    }
}


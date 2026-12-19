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

package dev.galacticraft.mod.world.gen.feature;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;

public class GCConfiguredFeature {
    public static final ResourceKey<ConfiguredFeature<?, ?>> OIL_LAKE = ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id("oil_lake"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SULFURIC_ACID_LAKE = ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id("sulfuric_acid_lake"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> VENUS_VAPOR_SPOUT = ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id("venus_vapor_spout"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_SLIMELING_EGG = ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id("mars_slimeling_egg"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_SLUDGE_POOL = ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id("mars_sludge_pool"));

    // Mars surface decoration
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_BOULDER = key("mars_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_HEMATITE_DEPOSIT = key("mars_hematite_deposit");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_ICE_SPIKE = key("mars_ice_spike");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_ICE_BOULDER = key("mars_ice_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_FROZEN_BRINE = key("mars_frozen_brine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARS_FROZEN_LAKE = key("mars_frozen_lake");

    // Venus surface decoration
    public static final ResourceKey<ConfiguredFeature<?, ?>> VENUS_VOLCANIC_BOULDER = key("venus_volcanic_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VENUS_PUMICE_BOULDER = key("venus_pumice_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VENUS_VOLCANO_DETAIL = key("venus_volcano_detail");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MERCURY_HOLLOW = key("mercury_hollow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CALORIS_VAULT = key("caloris_vault");

    // Mercury underground decoration
    public static final ResourceKey<ConfiguredFeature<?, ?>> MERCURY_LAVA_LAKE = key("mercury_lava_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MERCURY_CRYSTAL_SCATTER = key("mercury_crystal_scatter");

    // Jupiter lower atmosphere
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_HYDROSULFIDE_CRYSTALS = key("jupiter_hydrosulfide_crystals");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_CHARGED_CONDENSATE = key("jupiter_charged_condensate");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_SURVEY_WRECK = key("jupiter_survey_wreck");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_STORM_HARVESTER = key("jupiter_storm_harvester");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STORMHEART_CITADEL = key("stormheart_citadel");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_WEATHER_STATION = key("jupiter_weather_station");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUPITER_RESEARCH_FACILITY = key("jupiter_research_facility");

    // Moon surface decoration
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_BOULDER = key("moon_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_OLIVINE_SPIRE = key("moon_olivine_spire");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_ICE_PATCH = key("moon_ice_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_ICE_BOULDER = key("moon_ice_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_FALLEN_METEOR = key("moon_fallen_meteor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_CHEESE_TREE = key("moon_cheese_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_CHEESE_FLORA = key("moon_cheese_flora");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_CAVE_LANDMARK = key("moon_cave_landmark");

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_CAVE_DECORATIONS = key("moon_cave_decorations");

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOON_BURROWER_DEN = key("moon_burrower_den");

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String id) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Constant.id(id));
    }

    public static void bootstrapRegistries(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(MOON_CAVE_DECORATIONS, new ConfiguredFeature<>(GCFeatures.MOON_CAVE_DECORATIONS, NoneFeatureConfiguration.INSTANCE));
        context.register(MOON_BURROWER_DEN, new ConfiguredFeature<>(GCFeatures.MOON_BURROWER_DEN, NoneFeatureConfiguration.INSTANCE));
        context.register(OIL_LAKE, new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(GCBlocks.CRUDE_OIL), BlockStateProvider.simple(Blocks.STONE))));
        context.register(SULFURIC_ACID_LAKE, new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(GCBlocks.SULFURIC_ACID), BlockStateProvider.simple(GCBlocks.HARD_VENUS_ROCK))));
        context.register(VENUS_VAPOR_SPOUT, new ConfiguredFeature<>(GCFeatures.VAPOR_SPOUT, NoneFeatureConfiguration.INSTANCE));
        context.register(MARS_SLIMELING_EGG, new ConfiguredFeature<>(GCFeatures.SLIMELING_EGG, NoneFeatureConfiguration.INSTANCE));
        context.register(MARS_SLUDGE_POOL, new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(GCBlocks.BACTERIAL_SLUDGE), BlockStateProvider.simple(GCBlocks.MARS_STONE))));

        // Mars
        context.register(MARS_BOULDER, new ConfiguredFeature<>(GCFeatures.MARS_BOULDER,
                new BlockStateConfiguration(GCBlocks.MARS_WEATHERED_BASALT.defaultBlockState())));
        context.register(MARS_HEMATITE_DEPOSIT, new ConfiguredFeature<>(GCFeatures.MARS_BOULDER,
                new BlockStateConfiguration(Blocks.RAW_IRON_BLOCK.defaultBlockState())));
        // Vanilla's ice spike only stands on snow blocks, which Mars has none of.
        context.register(MARS_ICE_SPIKE, new ConfiguredFeature<>(GCFeatures.MARS_ICE_SPIRE,
                new BlockStateConfiguration(GCBlocks.MARS_WATER_ICE.defaultBlockState())));
        context.register(MARS_ICE_BOULDER, new ConfiguredFeature<>(GCFeatures.MARS_BOULDER,
                new BlockStateConfiguration(GCBlocks.MARS_LAYERED_ICE.defaultBlockState())));
        context.register(MARS_FROZEN_BRINE, new ConfiguredFeature<>(GCFeatures.MARS_BOULDER,
                new BlockStateConfiguration(GCBlocks.MARS_FROZEN_BRINE.defaultBlockState())));
        context.register(MARS_FROZEN_LAKE, new ConfiguredFeature<>(Feature.DISK,
                new DiskConfiguration(
                        RuleBasedBlockStateProvider.simple(BlockStateProvider.simple(GCBlocks.MARS_WATER_ICE)),
                        BlockPredicate.matchesBlocks(List.of(
                                GCBlocks.MARS_SURFACE_ROCK, GCBlocks.MARS_SUB_SURFACE_ROCK, GCBlocks.MARS_STONE,
                                GCBlocks.MARS_ROCKY_REGOLITH, GCBlocks.MARS_BASALTIC_SAND, GCBlocks.MARS_WEATHERED_BASALT, GCBlocks.MARS_SEDIMENTARY_ROCK,
                                Blocks.RED_SAND, GCBlocks.MARS_WATER_ICE, GCBlocks.MARS_LAYERED_ICE, GCBlocks.MARS_DRY_ICE)),
                        UniformInt.of(6, 8),
                        2)));

        // Venus
        context.register(VENUS_VOLCANIC_BOULDER, new ConfiguredFeature<>(Feature.FOREST_ROCK,
                new BlockStateConfiguration(GCBlocks.VOLCANIC_ROCK.defaultBlockState())));
        context.register(VENUS_PUMICE_BOULDER, new ConfiguredFeature<>(Feature.FOREST_ROCK,
                new BlockStateConfiguration(GCBlocks.PUMICE.defaultBlockState())));
        context.register(VENUS_VOLCANO_DETAIL, new ConfiguredFeature<>(GCFeatures.VOLCANO_DETAIL, NoneFeatureConfiguration.INSTANCE));
        context.register(MERCURY_HOLLOW, new ConfiguredFeature<>(GCFeatures.MERCURY_HOLLOW, NoneFeatureConfiguration.INSTANCE));
        context.register(CALORIS_VAULT, new ConfiguredFeature<>(GCFeatures.CALORIS_VAULT, NoneFeatureConfiguration.INSTANCE));

        // Mercury
        context.register(MERCURY_LAVA_LAKE, new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(Blocks.LAVA), BlockStateProvider.simple(GCBlocks.MERCURY_SCARP_ROCK))));
        context.register(MERCURY_CRYSTAL_SCATTER, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(GCBlocks.MERCURY_CRYSTAL_CLUSTER))));

        // Jupiter
        context.register(JUPITER_HYDROSULFIDE_CRYSTALS, new ConfiguredFeature<>(GCFeatures.JUPITER_HYDROSULFIDE_CRYSTALS, NoneFeatureConfiguration.INSTANCE));
        context.register(JUPITER_CHARGED_CONDENSATE, new ConfiguredFeature<>(GCFeatures.JUPITER_CHARGED_CONDENSATE, NoneFeatureConfiguration.INSTANCE));
        context.register(JUPITER_SURVEY_WRECK, new ConfiguredFeature<>(GCFeatures.JUPITER_SURVEY_WRECK, NoneFeatureConfiguration.INSTANCE));
        context.register(JUPITER_STORM_HARVESTER, new ConfiguredFeature<>(GCFeatures.JUPITER_STORM_HARVESTER, NoneFeatureConfiguration.INSTANCE));
        context.register(STORMHEART_CITADEL, new ConfiguredFeature<>(GCFeatures.STORMHEART_CITADEL, NoneFeatureConfiguration.INSTANCE));
        context.register(JUPITER_WEATHER_STATION, new ConfiguredFeature<>(GCFeatures.JUPITER_WEATHER_STATION, NoneFeatureConfiguration.INSTANCE));
        context.register(JUPITER_RESEARCH_FACILITY, new ConfiguredFeature<>(GCFeatures.JUPITER_RESEARCH_FACILITY, NoneFeatureConfiguration.INSTANCE));

        // Moon
        context.register(MOON_BOULDER, new ConfiguredFeature<>(GCFeatures.MOON_BOULDER,
                new BlockStateConfiguration(GCBlocks.MOON_IMPACT_BRECCIA.defaultBlockState())));
        context.register(MOON_OLIVINE_SPIRE, new ConfiguredFeature<>(GCFeatures.OLIVINE_SPIRE, NoneFeatureConfiguration.INSTANCE));
        context.register(MOON_ICE_PATCH, new ConfiguredFeature<>(Feature.DISK,
                new DiskConfiguration(
                        RuleBasedBlockStateProvider.simple(BlockStateProvider.simple(GCBlocks.MOON_ICY_REGOLITH)),
                        BlockPredicate.matchesBlocks(List.of(
                                GCBlocks.MOON_TURF, GCBlocks.MOON_DIRT, GCBlocks.MOON_ROCK, GCBlocks.MOON_BASALT,
                                GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH, GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA,
                                GCBlocks.DENSE_ICE, GCBlocks.MOON_ICY_REGOLITH)),
                        UniformInt.of(4, 7),
                        2)));
        context.register(MOON_ICE_BOULDER, new ConfiguredFeature<>(GCFeatures.MOON_BOULDER,
                new BlockStateConfiguration(GCBlocks.DENSE_ICE.defaultBlockState())));
        context.register(MOON_FALLEN_METEOR, new ConfiguredFeature<>(GCFeatures.MOON_BOULDER,
                new BlockStateConfiguration(GCBlocks.FALLEN_METEOR.defaultBlockState())));
        context.register(MOON_CHEESE_TREE, new ConfiguredFeature<>(GCFeatures.CHEESE_TREE, NoneFeatureConfiguration.INSTANCE));
        context.register(MOON_CHEESE_FLORA, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(
                        SimpleWeightedRandomList.<BlockState>builder()
                                .add(GCBlocks.MOON_SHRUBS.defaultBlockState(), 3)
                                .add(GCBlocks.MOON_WEED.defaultBlockState(), 2)
                                .add(GCBlocks.MOON_TANGLE.defaultBlockState(), 2)
                                .build()))));
        context.register(MOON_CAVE_LANDMARK,
                new ConfiguredFeature<>(GCFeatures.LUNAR_CAVE_LANDMARK, NoneFeatureConfiguration.INSTANCE));
    }
}

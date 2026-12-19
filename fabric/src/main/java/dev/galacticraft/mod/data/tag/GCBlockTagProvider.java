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

package dev.galacticraft.mod.data.tag;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCRegistry;
import dev.galacticraft.mod.tag.GCBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class GCBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public GCBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    public static final Map<DyeColor, TagKey<Block>> DYED_BLOCK_TAGS = Util.make(new EnumMap<>(DyeColor.class), map -> {
        map.put(DyeColor.WHITE, ConventionalBlockTags.WHITE_DYED);
        map.put(DyeColor.ORANGE, ConventionalBlockTags.ORANGE_DYED);
        map.put(DyeColor.MAGENTA, ConventionalBlockTags.MAGENTA_DYED);
        map.put(DyeColor.LIGHT_BLUE, ConventionalBlockTags.LIGHT_BLUE_DYED);
        map.put(DyeColor.YELLOW, ConventionalBlockTags.YELLOW_DYED);
        map.put(DyeColor.LIME, ConventionalBlockTags.LIME_DYED);
        map.put(DyeColor.PINK, ConventionalBlockTags.PINK_DYED);
        map.put(DyeColor.GRAY, ConventionalBlockTags.GRAY_DYED);
        map.put(DyeColor.LIGHT_GRAY, ConventionalBlockTags.LIGHT_GRAY_DYED);
        map.put(DyeColor.CYAN, ConventionalBlockTags.CYAN_DYED);
        map.put(DyeColor.PURPLE, ConventionalBlockTags.PURPLE_DYED);
        map.put(DyeColor.BLUE, ConventionalBlockTags.BLUE_DYED);
        map.put(DyeColor.BROWN, ConventionalBlockTags.BROWN_DYED);
        map.put(DyeColor.GREEN, ConventionalBlockTags.GREEN_DYED);
        map.put(DyeColor.RED, ConventionalBlockTags.RED_DYED);
        map.put(DyeColor.BLACK, ConventionalBlockTags.BLACK_DYED);
    });

    protected<T extends Block> void addColorSet(GCRegistry.ColorSet<T> set, @Nullable TagKey<Block> blockTag) {
        for (Map.Entry<DyeColor, TagKey<Block>> entry : DYED_BLOCK_TAGS.entrySet()) {
            this.tag(entry.getValue()).add(set.get(entry.getKey()));
            if (blockTag != null) {
                this.tag(blockTag).add(set.get(entry.getKey()));
            }
        }
    }

    protected<T extends Block> void addColorSet(GCRegistry.ColorSet<T> set) {
        this.addColorSet(set, null);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(GCBlocks.DENSE_CLOUD, GCBlocks.PACKED_CLOUD, GCBlocks.AMMONIA_FROST, GCBlocks.MOON_ICY_REGOLITH, GCBlocks.HOLLOW_DEPOSIT);
        this.tag(GCBlockTags.MOON_CAVE_SUBSTRATE).add(GCBlocks.MOON_ROCK, GCBlocks.MOON_SURFACE_ROCK,
                GCBlocks.MOON_BASALT, GCBlocks.LUNASLATE, GCBlocks.COBBLED_MOON_ROCK, GCBlocks.COBBLED_LUNASLATE,
                GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA, GCBlocks.VESICULAR_LUNAR_BASALT,
                GCBlocks.ICE_BEARING_BRECCIA, GCBlocks.DENSE_ICE);
        this.tag(GCBlockTags.MOON_CAVE_FORMATIONS).add(GCBlocks.LUNAR_BREAKDOWN_RUBBLE, GCBlocks.LUNAR_SCATTERED_FRAGMENTS, GCBlocks.LUNAR_FALLEN_ROOF_SLAB, GCBlocks.LUNAR_FRACTURED_OUTCROP, GCBlocks.LUNAR_BASALT_WALL_SHELF, GCBlocks.LUNAR_CEILING_BREAKDOWN, GCBlocks.LUNAR_BASALT_BREAKDOWN_RUBBLE, GCBlocks.LUNAR_FROSTED_BREAKDOWN_RUBBLE, GCBlocks.ABANDONED_SURVEY_BEACON, GCBlocks.HELION_NODULES, GCBlocks.HELION_WALL_CRUST, GCBlocks.HELIUM_3_VENT, GCBlocks.BURROWER_EGG_CLUSTER, GCBlocks.BURROWER_BROKEN_EGGSHELL, GCBlocks.BURROWER_EXCAVATED_TAILINGS, GCBlocks.BURROWER_DEN_SCRAPS);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(GCBlocks.VESICULAR_LUNAR_BASALT, GCBlocks.ICE_BEARING_BRECCIA, GCBlocks.LUNAR_BREAKDOWN_RUBBLE, GCBlocks.LUNAR_SCATTERED_FRAGMENTS, GCBlocks.LUNAR_FALLEN_ROOF_SLAB, GCBlocks.LUNAR_FRACTURED_OUTCROP, GCBlocks.LUNAR_BASALT_WALL_SHELF, GCBlocks.LUNAR_CEILING_BREAKDOWN, GCBlocks.LUNAR_BASALT_BREAKDOWN_RUBBLE, GCBlocks.LUNAR_FROSTED_BREAKDOWN_RUBBLE, GCBlocks.ABANDONED_SURVEY_BEACON, GCBlocks.HELION_NODULES, GCBlocks.HELION_WALL_CRUST, GCBlocks.HELIUM_3_VENT, GCBlocks.BURROWER_DEN_SCRAPS);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.NAMES.keySet().stream()
                .filter(block -> dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.VARIANT_BASES.get(block) != GCBlocks.PACKED_CLOUD)
                .toArray(Block[]::new));
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PACKED_CLOUD_STAIRS,
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PACKED_CLOUD_SLAB);
        dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.VARIANT_BASES.keySet().forEach(block ->
                this.tag(block instanceof net.minecraft.world.level.block.StairBlock ? BlockTags.STAIRS : BlockTags.SLABS).add(block));
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(GCBlocks.BURROWER_EXCAVATED_TAILINGS);
        this.tag(GCBlockTags.MOON_BASALT_ORE_REPLACEABLES).add(GCBlocks.VESICULAR_LUNAR_BASALT);

        // Required entries, so another mod's pane in the datagen run must not end up here.
        Block[] glassPanes = BuiltInRegistries.BLOCK.stream()
                .filter(block -> block instanceof IronBarsBlock && block != Blocks.IRON_BARS)
                .filter(block -> Set.of("minecraft", Constant.MOD_ID).contains(BuiltInRegistries.BLOCK.getKey(block).getNamespace()))
                .toArray(Block[]::new);
        this.tag(GCBlockTags.SEALABLE)
                .add(GCBlocks.AIR_LOCK_SEAL)
                .add(GCBlocks.ROCKET_WORKBENCH)
                .add(GCBlocks.CRYOGENIC_CHAMBER)
                .add(GCBlocks.CRYOGENIC_CHAMBER_PART)
                // Glass panes fill their block cell but aren't face-sturdy, so the sealer
                // flood fill leaks through them unless they're explicitly marked sealable.
                // Listed by name too: a required #c:glass_panes that another mod breaks would drop this whole tag.
                .add(glassPanes)
                .addOptionalTag(ConventionalBlockTags.GLASS_PANES);
        this.tag(GCBlockTags.SEALABLE_PARTITIONS)
                .addTag(BlockTags.WALLS)
                .add(glassPanes)
                .addOptionalTag(ConventionalBlockTags.GLASS_PANES);
        this.tag(GCBlockTags.PRESSURE_RATED).add(
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.REINFORCED_AEROSTAT_HULL,
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PRESSURE_GLASS,
                dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.SEALED_HATCH);

        this.tag(GCBlockTags.UNSEALABLE)
                .forceAddTag(BlockTags.LEAVES)
                .add(Blocks.MANGROVE_ROOTS)
                .add(Blocks.COPPER_GRATE)
                .add(Blocks.EXPOSED_COPPER_GRATE)
                .add(Blocks.WEATHERED_COPPER_GRATE)
                .add(Blocks.OXIDIZED_COPPER_GRATE)
                .add(Blocks.WAXED_COPPER_GRATE)
                .add(Blocks.WAXED_EXPOSED_COPPER_GRATE)
                .add(Blocks.WAXED_WEATHERED_COPPER_GRATE)
                .add(Blocks.WAXED_OXIDIZED_COPPER_GRATE)
                .add(Blocks.SPAWNER)
                .add(Blocks.TRIAL_SPAWNER)
                .add(Blocks.VAULT)
                .add(GCBlocks.BOSS_SPAWNER)
                .add(GCBlocks.MOON_CHEESE_LEAVES);

        this.tag(GCBlockTags.FOOTPRINTS).add(GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH)
                .add(GCBlocks.MERCURY_ROCKY_REGOLITH, GCBlocks.MERCURY_DARK_REGOLITH)
                .add(GCBlocks.MOON_TURF);

        this.tag(GCBlockTags.SENSOR_GLASSES_DETECTABLE)
                // The six vanilla resources in Legacy's default detectable-block list.
                .add(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE)
                .add(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE)
                .add(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE)
                .add(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE)
                .add(Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE)
                .add(Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE)
                // Modern equivalents of every GC block whose Legacy state was an IDetectableResource.
                .add(GCBlocks.MOON_COPPER_ORE, GCBlocks.LUNASLATE_COPPER_ORE,
                        GCBlocks.MARS_COPPER_ORE, GCBlocks.VENUS_COPPER_ORE,
                        GCBlocks.MARS_IRON_ORE, GCBlocks.ASTEROID_IRON_ORE)
                .addTag(GCBlockTags.SILICON_ORES)
                .addTag(GCBlockTags.TIN_ORES)
                .addTag(GCBlockTags.ALUMINUM_ORES)
                .addTag(GCBlockTags.CHEESE_ORES)
                .addTag(GCBlockTags.LUNAR_SAPPHIRE_ORES)
                .addTag(GCBlockTags.OLIVINE_ORES)
                .addTag(GCBlockTags.DESH_ORES)
                .addTag(GCBlockTags.TITANIUM_ORES)
                .addTag(GCBlockTags.LEAD_ORES)
                .addTag(GCBlockTags.SOLAR_ORES);

        this.tag(GCBlockTags.INFINIBURN_MOON)
                .add(GCBlocks.MOON_BASALT_BRICK);
        this.tag(GCBlockTags.INFINIBURN_MARS)
                .add(GCBlocks.MARS_COBBLESTONE);
        this.tag(GCBlockTags.INFINIBURN_MERCURY)
                .add(GCBlocks.MERCURY_STONE);
        this.tag(GCBlockTags.BASE_STONE_MOON)
                .add(GCBlocks.MOON_ROCK);
        this.tag(GCBlockTags.MOON_CARVER_REPLACEABLES)
                .add(GCBlocks.OLIVINE_BASALT)
                .add(GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH, GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA)
                .add(GCBlocks.MOON_ROCK)
                .add(GCBlocks.MOON_SURFACE_ROCK)
                .add(GCBlocks.MOON_BASALT)
                .add(GCBlocks.MOON_DIRT)
                .add(GCBlocks.MOON_TURF)
                .add(GCBlocks.LUNASLATE);
        this.tag(GCBlockTags.OLIVINE_CAVE_REPLACEABLES)
                .add(GCBlocks.LUNASLATE)
                .add(GCBlocks.MOON_ROCK);
        this.tag(GCBlockTags.OLIVINE_CAVE_INTERNALS)
                .add(GCBlocks.OLIVINE_BLOCK)
                .add(GCBlocks.OLIVINE_CLUSTER)
                .add(GCBlocks.BUDDING_OLIVINE);
        this.tag(GCBlockTags.MOON_CRATER_CARVER_REPLACEABLES)
                .add(GCBlocks.OLIVINE_BASALT)
                .add(GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH, GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA)
                .add(GCBlocks.MOON_ROCK)
                .add(GCBlocks.MOON_SURFACE_ROCK)
                .add(GCBlocks.MOON_BASALT)
                .add(GCBlocks.MOON_DIRT)
                .add(GCBlocks.MOON_TURF)
                .add(GCBlocks.DENSE_ICE, GCBlocks.MOON_ICY_REGOLITH)
                .add(GCBlocks.LUNASLATE);

        this.tag(GCBlockTags.MARS_CARVER_REPLACEABLES)
                .add(GCBlocks.MARS_ROCKY_REGOLITH, GCBlocks.MARS_BASALTIC_SAND, GCBlocks.MARS_WEATHERED_BASALT, GCBlocks.MARS_SEDIMENTARY_ROCK)
                .add(GCBlocks.MARS_STONE)
                .add(GCBlocks.MARS_SURFACE_ROCK)
                .add(GCBlocks.MARS_SUB_SURFACE_ROCK)
                .add(GCBlocks.MARS_COBBLESTONE)
                .add(Blocks.RED_SAND)
                .add(Blocks.RED_SANDSTONE)
                .add(Blocks.BASALT)
                .add(Blocks.SMOOTH_BASALT)
                .add(Blocks.BLACKSTONE);
        this.tag(GCBlockTags.MARS_CRATER_CARVER_REPLACEABLES)
                .addTag(GCBlockTags.MARS_CARVER_REPLACEABLES);

        this.tag(GCBlockTags.VENUS_CARVER_REPLACEABLES)
                .add(GCBlocks.HARD_VENUS_ROCK)
                .add(GCBlocks.SOFT_VENUS_ROCK)
                .add(GCBlocks.SCORCHED_VENUS_ROCK)
                .add(GCBlocks.VENUS_PLAINS_BASALT, GCBlocks.VENUS_TESSERA_ROCK, GCBlocks.VENUS_FLOW_BASALT)
                .add(GCBlocks.VENUS_STONY_REGOLITH)
                .add(GCBlocks.VOLCANIC_ROCK)
                .add(GCBlocks.PUMICE)
                .add(GCBlocks.FRESH_VOLCANIC_ROCK)
                .add(Blocks.BASALT)
                .add(Blocks.BLACKSTONE)
                .add(Blocks.MAGMA_BLOCK);
        this.tag(GCBlockTags.VENUS_CRATER_CARVER_REPLACEABLES)
                .addTag(GCBlockTags.VENUS_CARVER_REPLACEABLES);

        this.tag(GCBlockTags.MERCURY_CARVER_REPLACEABLES)
                .add(GCBlocks.MERCURY_ROCKY_REGOLITH, GCBlocks.MERCURY_PLAINS_ROCK,
                        GCBlocks.MERCURY_IMPACT_BRECCIA, GCBlocks.MERCURY_DARK_REGOLITH)
                .add(GCBlocks.MERCURY_STONE)
                .add(GCBlocks.MERCURY_SURFACE_ROCK)
                .add(GCBlocks.MERCURY_SUB_SURFACE_ROCK)
                .add(GCBlocks.MERCURY_SCARP_ROCK)
                .add(Blocks.BASALT)
                .add(Blocks.BLACKSTONE)
                .add(Blocks.MAGMA_BLOCK);

        this.tag(GCBlockTags.MOON_STONE_ORE_REPLACEABLES)
                .add(GCBlocks.MOON_ROCK);
        this.tag(GCBlockTags.LUNASLATE_ORE_REPLACEABLES)
                .add(GCBlocks.LUNASLATE);
        this.tag(GCBlockTags.MOON_BASALT_ORE_REPLACEABLES)
                .add(GCBlocks.MOON_BASALT);
        this.tag(GCBlockTags.MARS_STONE_ORE_REPLACEABLES)
                .add(GCBlocks.MARS_STONE);
        this.tag(GCBlockTags.ASTEROID_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_ROCK_1)
                .add(GCBlocks.ASTEROID_ROCK_2);
        this.tag(GCBlockTags.SOFT_VENUS_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.SOFT_VENUS_ROCK);
        this.tag(GCBlockTags.HARD_VENUS_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.HARD_VENUS_ROCK);

        this.tag(GCBlockTags.ORE_BEARING_GROUND_MOON_STONE)
                .add(GCBlocks.MOON_ROCK);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_LUNASLATE)
                .add(GCBlocks.LUNASLATE);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_MOON_BASALT)
                .add(GCBlocks.MOON_BASALT);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_MARS_STONE)
                .add(GCBlocks.MARS_STONE);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_ROCK);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_SOFT_VENUS_ROCK)
                .add(GCBlocks.SOFT_VENUS_ROCK);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_HARD_VENUS_ROCK)
                .add(GCBlocks.HARD_VENUS_ROCK);
        this.tag(GCBlockTags.ORE_BEARING_GROUND_VENUS_ROCK)
                .addTag(GCBlockTags.ORE_BEARING_GROUND_SOFT_VENUS_ROCK)
                .addTag(GCBlockTags.ORE_BEARING_GROUND_HARD_VENUS_ROCK);

        this.tag(ConventionalBlockTags.ORES_IN_GROUND_STONE)
                .add(GCBlocks.SILICON_ORE)
                .add(GCBlocks.TIN_ORE)
                .add(GCBlocks.ALUMINUM_ORE);
        this.tag(ConventionalBlockTags.ORES_IN_GROUND_DEEPSLATE)
                .add(GCBlocks.DEEPSLATE_SILICON_ORE)
                .add(GCBlocks.DEEPSLATE_TIN_ORE)
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_MOON_STONE)
                .add(GCBlocks.MOON_COPPER_ORE)
                .add(GCBlocks.MOON_TIN_ORE)
                .add(GCBlocks.MOON_CHEESE_ORE)
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_LUNASLATE)
                .add(GCBlocks.LUNASLATE_COPPER_ORE)
                .add(GCBlocks.LUNASLATE_TIN_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_MOON_BASALT)
                .add(GCBlocks.OLIVINE_BASALT)
                .add(GCBlocks.RICH_OLIVINE_BASALT);
        this.tag(GCBlockTags.ORES_IN_GROUND_MARS_STONE)
                .add(GCBlocks.MARS_IRON_ORE)
                .add(GCBlocks.MARS_COPPER_ORE)
                .add(GCBlocks.MARS_TIN_ORE)
                .add(GCBlocks.DESH_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_IRON_ORE)
                .add(GCBlocks.ASTEROID_SILICON_ORE)
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE)
                .add(GCBlocks.ILMENITE_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_SOFT_VENUS_ROCK)
                .add(GCBlocks.VENUS_COPPER_ORE)
                .add(GCBlocks.VENUS_TIN_ORE)
                .add(GCBlocks.VENUS_ALUMINUM_ORE)
                .add(GCBlocks.SOLAR_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_HARD_VENUS_ROCK)
                .add(GCBlocks.GALENA_ORE);
        this.tag(GCBlockTags.ORES_IN_GROUND_VENUS_ROCK)
                .addTag(GCBlockTags.ORES_IN_GROUND_SOFT_VENUS_ROCK)
                .addTag(GCBlockTags.ORES_IN_GROUND_HARD_VENUS_ROCK);

        // Ores that drop more than one item on average without fortune
        this.tag(ConventionalBlockTags.ORE_RATES_DENSE)
                .add(GCBlocks.MOON_COPPER_ORE)
                .add(GCBlocks.LUNASLATE_COPPER_ORE)
                .add(GCBlocks.MARS_COPPER_ORE)
                .add(GCBlocks.VENUS_COPPER_ORE)
                .add(GCBlocks.SILICON_ORE)
                .add(GCBlocks.DEEPSLATE_SILICON_ORE)
                .add(GCBlocks.ASTEROID_SILICON_ORE)
                .add(GCBlocks.TIN_ORE)
                .add(GCBlocks.DEEPSLATE_TIN_ORE)
                .add(GCBlocks.MOON_TIN_ORE)
                .add(GCBlocks.LUNASLATE_TIN_ORE)
                .add(GCBlocks.MARS_TIN_ORE)
                .add(GCBlocks.VENUS_TIN_ORE)
                .add(GCBlocks.MOON_CHEESE_ORE)
                .add(GCBlocks.OLIVINE_BASALT);

        // Ores that drop one item on average without fortune
        this.tag(ConventionalBlockTags.ORE_RATES_SINGULAR)
                .add(GCBlocks.MARS_IRON_ORE)
                .add(GCBlocks.ASTEROID_IRON_ORE)
                .add(GCBlocks.ALUMINUM_ORE)
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE)
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE)
                .add(GCBlocks.VENUS_ALUMINUM_ORE)
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE)
                .add(GCBlocks.RICH_OLIVINE_BASALT)
                .add(GCBlocks.FALLEN_METEOR)
                .add(GCBlocks.DESH_ORE)
                .add(GCBlocks.ILMENITE_ORE)
                .add(GCBlocks.GALENA_ORE)
                .add(GCBlocks.SOLAR_ORE);

        // ORE TAGS
        this.tag(BlockTags.IRON_ORES)
                .add(GCBlocks.MARS_IRON_ORE)
                .add(GCBlocks.ASTEROID_IRON_ORE);
        this.tag(BlockTags.COPPER_ORES)
                .add(GCBlocks.MOON_COPPER_ORE)
                .add(GCBlocks.LUNASLATE_COPPER_ORE)
                .add(GCBlocks.MARS_COPPER_ORE)
                .add(GCBlocks.VENUS_COPPER_ORE);
        this.tag(GCBlockTags.SILICON_ORES)
                .add(GCBlocks.SILICON_ORE)
                .add(GCBlocks.DEEPSLATE_SILICON_ORE)
                .add(GCBlocks.ASTEROID_SILICON_ORE);
        this.tag(GCBlockTags.TIN_ORES)
                .add(GCBlocks.TIN_ORE)
                .add(GCBlocks.DEEPSLATE_TIN_ORE)
                .add(GCBlocks.MOON_TIN_ORE)
                .add(GCBlocks.LUNASLATE_TIN_ORE)
                .add(GCBlocks.MARS_TIN_ORE)
                .add(GCBlocks.VENUS_TIN_ORE);
        this.tag(GCBlockTags.ALUMINUM_ORES)
                .add(GCBlocks.ALUMINUM_ORE)
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE)
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE)
                .add(GCBlocks.VENUS_ALUMINUM_ORE);
        this.tag(GCBlockTags.CHEESE_ORES)
                .add(GCBlocks.MOON_CHEESE_ORE);
        this.tag(GCBlockTags.LUNAR_SAPPHIRE_ORES)
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE);
        this.tag(GCBlockTags.OLIVINE_ORES)
                .add(GCBlocks.OLIVINE_BASALT)
                .add(GCBlocks.RICH_OLIVINE_BASALT);
        this.tag(GCBlockTags.METEORIC_IRON_ORES)
                .add(GCBlocks.FALLEN_METEOR);
        this.tag(GCBlockTags.DESH_ORES)
                .add(GCBlocks.DESH_ORE);
        this.tag(GCBlockTags.TITANIUM_ORES)
                .add(GCBlocks.ILMENITE_ORE);
        this.tag(GCBlockTags.LEAD_ORES)
                .add(GCBlocks.GALENA_ORE);
        this.tag(GCBlockTags.SOLAR_ORES)
                .add(GCBlocks.SOLAR_ORE);
        this.tag(ConventionalBlockTags.ORES)
                .addTag(GCBlockTags.SILICON_ORES)
                .addTag(GCBlockTags.TIN_ORES)
                .addTag(GCBlockTags.ALUMINUM_ORES)
                .addTag(GCBlockTags.CHEESE_ORES)
                .addTag(GCBlockTags.LUNAR_SAPPHIRE_ORES)
                .addTag(GCBlockTags.OLIVINE_ORES)
                .addTag(GCBlockTags.METEORIC_IRON_ORES)
                .addTag(GCBlockTags.DESH_ORES)
                .addTag(GCBlockTags.TITANIUM_ORES)
                .addTag(GCBlockTags.LEAD_ORES)
                .addTag(GCBlockTags.SOLAR_ORES);

        // STORAGE BLOCK TAGS
        this.tag(GCBlockTags.TIN_BLOCKS)
                .add(GCBlocks.TIN_BLOCK);
        this.tag(GCBlockTags.ALUMINUM_BLOCKS)
                .add(GCBlocks.ALUMINUM_BLOCK);
        this.tag(GCBlockTags.METEORIC_IRON_BLOCKS)
                .add(GCBlocks.METEORIC_IRON_BLOCK);
        this.tag(GCBlockTags.DESH_BLOCKS)
                .add(GCBlocks.DESH_BLOCK);
        this.tag(GCBlockTags.TITANIUM_BLOCKS)
                .add(GCBlocks.TITANIUM_BLOCK);
        this.tag(GCBlockTags.LEAD_BLOCKS)
                .add(GCBlocks.LEAD_BLOCK);

        this.tag(GCBlockTags.SILICON_BLOCKS)
                .add(GCBlocks.SILICON_BLOCK);
        this.tag(GCBlockTags.CHEESE_BLOCKS)
                .add(GCBlocks.MOON_CHEESE_BLOCK);
        this.tag(GCBlockTags.LUNAR_SAPPHIRE_BLOCKS)
                .add(GCBlocks.LUNAR_SAPPHIRE_BLOCK);
        this.tag(GCBlockTags.OLIVINE_BLOCKS)
                .add(GCBlocks.OLIVINE_BLOCK)
                .add(GCBlocks.BUDDING_OLIVINE);

        this.tag(GCBlockTags.RAW_TIN_BLOCKS)
                .add(GCBlocks.RAW_TIN_BLOCK);
        this.tag(GCBlockTags.RAW_ALUMINUM_BLOCKS)
                .add(GCBlocks.RAW_ALUMINUM_BLOCK);
        this.tag(GCBlockTags.RAW_METEORIC_IRON_BLOCKS)
                .add(GCBlocks.RAW_METEORIC_IRON_BLOCK);
        this.tag(GCBlockTags.RAW_DESH_BLOCKS)
                .add(GCBlocks.RAW_DESH_BLOCK);
        this.tag(GCBlockTags.RAW_TITANIUM_BLOCKS)
                .add(GCBlocks.RAW_TITANIUM_BLOCK);
        this.tag(GCBlockTags.RAW_LEAD_BLOCKS)
                .add(GCBlocks.RAW_LEAD_BLOCK);

        this.tag(ConventionalBlockTags.STORAGE_BLOCKS)
                .addTag(GCBlockTags.TIN_BLOCKS)
                .addTag(GCBlockTags.ALUMINUM_BLOCKS)
                .addTag(GCBlockTags.METEORIC_IRON_BLOCKS)
                .addTag(GCBlockTags.DESH_BLOCKS)
                .addTag(GCBlockTags.TITANIUM_BLOCKS)
                .addTag(GCBlockTags.LEAD_BLOCKS)
                .addTag(GCBlockTags.SILICON_BLOCKS)
                .addTag(GCBlockTags.CHEESE_BLOCKS)
                .addTag(GCBlockTags.LUNAR_SAPPHIRE_BLOCKS)
                .addTag(GCBlockTags.OLIVINE_BLOCKS)
                .addTag(GCBlockTags.RAW_TIN_BLOCKS)
                .addTag(GCBlockTags.RAW_ALUMINUM_BLOCKS)
                .addTag(GCBlockTags.RAW_METEORIC_IRON_BLOCKS)
                .addTag(GCBlockTags.RAW_DESH_BLOCKS)
                .addTag(GCBlockTags.RAW_TITANIUM_BLOCKS)
                .addTag(GCBlockTags.RAW_LEAD_BLOCKS);

        this.tag(ConventionalBlockTags.STONES)
                .add(GCBlocks.MERCURY_PLAINS_ROCK, GCBlocks.MERCURY_IMPACT_BRECCIA)
                .add(GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA)
                .add(GCBlocks.MARS_WEATHERED_BASALT, GCBlocks.MARS_SEDIMENTARY_ROCK)
                .add(GCBlocks.VENUS_PLAINS_BASALT, GCBlocks.VENUS_TESSERA_ROCK, GCBlocks.VENUS_FLOW_BASALT)
                .add(GCBlocks.MOON_SURFACE_ROCK)
                .add(GCBlocks.MOON_ROCK)
                .add(GCBlocks.LUNASLATE)
                .add(GCBlocks.MARS_SURFACE_ROCK)
                .add(GCBlocks.MARS_SUB_SURFACE_ROCK)
                .add(GCBlocks.MARS_STONE)
                .add(GCBlocks.SOFT_VENUS_ROCK)
                .add(GCBlocks.HARD_VENUS_ROCK)
                .add(GCBlocks.MERCURY_SURFACE_ROCK)
                .add(GCBlocks.MERCURY_SUB_SURFACE_ROCK)
                .add(GCBlocks.MERCURY_STONE)
                .add(GCBlocks.MERCURY_SCARP_ROCK);

        this.tag(GCBlockTags.MOON_COBBLESTONES)
                .add(GCBlocks.COBBLED_MOON_ROCK);
        this.tag(GCBlockTags.LUNASLATE_COBBLESTONES)
                .add(GCBlocks.COBBLED_LUNASLATE);
        this.tag(GCBlockTags.MARS_COBBLESTONES)
                .add(GCBlocks.MARS_COBBLESTONE);
        this.tag(ConventionalBlockTags.COBBLESTONES)
                .addTag(GCBlockTags.MOON_COBBLESTONES)
                .addTag(GCBlockTags.LUNASLATE_COBBLESTONES)
                .addTag(GCBlockTags.MARS_COBBLESTONES);

        this.tag(GCBlockTags.ASTEROID_ROCKS)
                .add(GCBlocks.ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_ROCK_1)
                .add(GCBlocks.ASTEROID_ROCK_2);

        this.tag(BlockTags.ICE)
                .add(GCBlocks.DENSE_ICE)
                .add(GCBlocks.MARS_WATER_ICE, GCBlocks.MARS_LAYERED_ICE, GCBlocks.MARS_DRY_ICE, GCBlocks.MARS_FROZEN_BRINE);

        this.tag(ConventionalBlockTags.CLUSTERS)
                .add(GCBlocks.OLIVINE_CLUSTER);

        this.tag(GCBlockTags.MACHINES).add(
                GCBlocks.CIRCUIT_FABRICATOR,
                GCBlocks.COMPRESSOR,
                GCBlocks.ELECTRIC_COMPRESSOR,
                GCBlocks.COAL_GENERATOR,
                GCBlocks.TELEPAD_FRAME,
                GCBlocks.SHORT_RANGE_TELEPAD,
                GCBlocks.GEOTHERMAL_GENERATOR,
                GCBlocks.BASIC_SOLAR_PANEL,
                GCBlocks.ADVANCED_SOLAR_PANEL,
                GCBlocks.ENERGY_STORAGE_MODULE,
                GCBlocks.ENERGY_STORAGE_CLUSTER,
                GCBlocks.OXYGEN_DETECTOR,
                GCBlocks.ELECTRIC_FURNACE,
                GCBlocks.ELECTRIC_ARC_FURNACE,
                GCBlocks.REFINERY,
                GCBlocks.GAS_LIQUEFIER,
                GCBlocks.METHANE_SYNTHESIZER,
                GCBlocks.WATER_ELECTROLYZER,
                GCBlocks.WATER_PUMP,
                GCBlocks.MOISTURE_CONDENSER,
                GCBlocks.FUEL_LOADER,
                GCBlocks.CARGO_LOADER,
                GCBlocks.LAUNCH_CONTROLLER,
                GCBlocks.CARGO_UNLOADER,
                GCBlocks.ASTRO_MINER_BASE,
                GCBlocks.RADAR,
                GCBlocks.CANNON,
                GCBlocks.OXYGEN_COLLECTOR,
                GCBlocks.OXYGEN_SEALER,
                GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR,
                GCBlocks.TERRAFORMER,
                GCBlocks.OXYGEN_COMPRESSOR,
                GCBlocks.OXYGEN_STORAGE_MODULE,
                GCBlocks.FOOD_CANNER,
                GCBlocks.FLUID_TANK,
                GCBlocks.PAINTER,
                GCBlocks.DECONSTRUCTOR,
                GCBlocks.ROCKET_WORKBENCH
        );

        this.tag(GCBlockTags.TERRAFORMABLE).add(GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH).add(
                GCBlocks.MARS_ROCKY_REGOLITH,
                GCBlocks.MOON_TURF,
                GCBlocks.MARS_SURFACE_ROCK,
                GCBlocks.SOFT_VENUS_ROCK,
                GCBlocks.HARD_VENUS_ROCK,
                GCBlocks.VENUS_PLAINS_BASALT,
                GCBlocks.VENUS_TESSERA_ROCK,
                GCBlocks.VENUS_FLOW_BASALT,
                GCBlocks.VENUS_STONY_REGOLITH
        );

        this.tag(GCBlockTags.GLASS_FLUID_PIPES).add(GCBlocks.GLASS_FLUID_PIPE).addTag(GCBlockTags.STAINED_GLASS_FLUID_PIPES);
        for (Map.Entry<DyeColor, TagKey<Block>> entry : DYED_BLOCK_TAGS.entrySet()) {
            PipeColor color = PipeColor.fromDye(entry.getKey());
            Block pipe = GCBlocks.GLASS_FLUID_PIPES.get(color);
            this.tag(entry.getValue()).add(pipe);
            this.tag(GCBlockTags.STAINED_GLASS_FLUID_PIPES).add(pipe);
        }

        this.addColorSet(GCBlocks.FLAGS, GCBlockTags.FLAGS);

        this.tag(ConventionalBlockTags.VILLAGER_JOB_SITES)
                .add(GCBlocks.LUNAR_CARTOGRAPHY_TABLE);

        this.tag(BlockTags.CLIMBABLE)
                .add(GCBlocks.TIN_LADDER)
                .add(GCBlocks.CAVERNOUS_VINES)
                .add(GCBlocks.CAVERNOUS_VINES_PLANT);

        this.tag(BlockTags.WALL_POST_OVERRIDE)
                .add(GCBlocks.GLOWSTONE_TORCH)
                .add(GCBlocks.UNLIT_TORCH)
                .add(GCBlocks.UNLIT_SOUL_TORCH);

        this.tag(BlockTags.DRAGON_IMMUNE)
                .add(GCBlocks.AIR_LOCK_SEAL);

        this.tag(BlockTags.WITHER_IMMUNE)
                .add(GCBlocks.AIR_LOCK_SEAL);

        this.tag(BlockTags.ENDERMAN_HOLDABLE)
                .add(GCBlocks.MOON_TURF)
                .add(GCBlocks.FALLEN_METEOR);

        // Cheese Candle Tags
        this.tag(BlockTags.CANDLE_CAKES).add(
                GCBlocks.CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL,
                GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL
        );

        var stairs = new Block[] {
                GCBlocks.MOON_SURFACE_ROCK_STAIRS,
                GCBlocks.MOON_ROCK_STAIRS,
                GCBlocks.MOON_ROCK_BRICK_STAIRS,
                GCBlocks.CRACKED_MOON_ROCK_BRICK_STAIRS,
                GCBlocks.POLISHED_MOON_ROCK_STAIRS,
                GCBlocks.LUNASLATE_STAIRS,
                GCBlocks.COBBLED_MOON_ROCK_STAIRS,
                GCBlocks.COBBLED_LUNASLATE_STAIRS,
                GCBlocks.MOON_BASALT_STAIRS,
                GCBlocks.MOON_BASALT_BRICK_STAIRS,
                GCBlocks.CRACKED_MOON_BASALT_BRICK_STAIRS,
                GCBlocks.MARS_STONE_STAIRS,
                GCBlocks.MARS_COBBLESTONE_STAIRS
        };

        var slabs = new Block[] {
                GCBlocks.MOON_SURFACE_ROCK_SLAB,
                GCBlocks.MOON_ROCK_SLAB,
                GCBlocks.MOON_ROCK_BRICK_SLAB,
                GCBlocks.CRACKED_MOON_ROCK_BRICK_SLAB,
                GCBlocks.POLISHED_MOON_ROCK_SLAB,
                GCBlocks.LUNASLATE_SLAB,
                GCBlocks.COBBLED_MOON_ROCK_SLAB,
                GCBlocks.COBBLED_LUNASLATE_SLAB,
                GCBlocks.MOON_BASALT_SLAB,
                GCBlocks.MOON_BASALT_BRICK_SLAB,
                GCBlocks.CRACKED_MOON_BASALT_BRICK_SLAB,
                GCBlocks.MARS_STONE_SLAB,
                GCBlocks.MARS_COBBLESTONE_SLAB
        };

        var walls = new Block[] {
                GCBlocks.MOON_SURFACE_ROCK_WALL,
                GCBlocks.MOON_ROCK_WALL,
                GCBlocks.MOON_ROCK_BRICK_WALL,
                GCBlocks.CRACKED_MOON_ROCK_BRICK_WALL,
                GCBlocks.POLISHED_MOON_ROCK_WALL,
                GCBlocks.LUNASLATE_WALL,
                GCBlocks.COBBLED_MOON_ROCK_WALL,
                GCBlocks.COBBLED_LUNASLATE_WALL,
                GCBlocks.MOON_BASALT_WALL,
                GCBlocks.MOON_BASALT_BRICK_WALL,
                GCBlocks.CRACKED_MOON_BASALT_BRICK_WALL,
                GCBlocks.MARS_STONE_WALL,
                GCBlocks.MARS_COBBLESTONE_WALL
        };

        List<GCBlockRegistry.DecorationSet> decorations = GCBlocks.BLOCKS.getDecorations();

        Map<String, TagKey<Block>> decoTags = new HashMap<>();

        decoTags.put("aluminum_decoration", GCBlockTags.ALUMINUM_DECORATION_BLOCKS);
        decoTags.put("bronze_decoration", GCBlockTags.BRONZE_DECORATION_BLOCKS);
        decoTags.put("copper_decoration", GCBlockTags.COPPER_DECORATION_BLOCKS);
        decoTags.put("iron_decoration", GCBlockTags.IRON_DECORATION_BLOCKS);
        decoTags.put("meteoric_iron_decoration", GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS);
        decoTags.put("steel_decoration", GCBlockTags.STEEL_DECORATION_BLOCKS);
        decoTags.put("tin_decoration", GCBlockTags.TIN_DECORATION_BLOCKS);
        decoTags.put("titanium_decoration", GCBlockTags.TITANIUM_DECORATION_BLOCKS);
        decoTags.put("dark_decoration", GCBlockTags.DARK_DECORATION_BLOCKS);

        var stairsBuilder = this.tag(GCBlockTags.STAIRS).add(stairs);
        var slabBuilder = this.tag(GCBlockTags.SLABS).add(slabs);
        var wallBuilder = this.tag(GCBlockTags.WALLS).add(walls);

        String decoSetId;
        for (GCBlockRegistry.DecorationSet decorationSet : decorations) {
            stairsBuilder.add(decorationSet.stairs(), decorationSet.detailedStairs());
            slabBuilder.add(decorationSet.slab(), decorationSet.detailedSlab());
            wallBuilder.add(decorationSet.wall(), decorationSet.detailedWall());

            decoSetId = decorationSet.block().getDescriptionId();
            decoSetId = decoSetId.substring(decoSetId.lastIndexOf(".") + 1);
            this.tag(decoTags.get(decoSetId))
                    .add(decorationSet.block(), decorationSet.stairs(), decorationSet.slab(), decorationSet.wall())
                    .add(decorationSet.detailedBlock(), decorationSet.detailedStairs(), decorationSet.detailedSlab(), decorationSet.detailedWall());
        }

        this.tag(BlockTags.STAIRS).addTag(GCBlockTags.STAIRS);
        this.tag(BlockTags.SLABS).addTag(GCBlockTags.SLABS);
        this.tag(BlockTags.WALLS).addTag(GCBlockTags.WALLS);

        this.tag(GCBlockTags.DECORATION_BLOCKS)
                .addTag(GCBlockTags.ALUMINUM_DECORATION_BLOCKS)
                .addTag(GCBlockTags.BRONZE_DECORATION_BLOCKS)
                .addTag(GCBlockTags.COPPER_DECORATION_BLOCKS)
                .addTag(GCBlockTags.IRON_DECORATION_BLOCKS)
                .addTag(GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS)
                .addTag(GCBlockTags.STEEL_DECORATION_BLOCKS)
                .addTag(GCBlockTags.TIN_DECORATION_BLOCKS)
                .addTag(GCBlockTags.TITANIUM_DECORATION_BLOCKS)
                .addTag(GCBlockTags.DARK_DECORATION_BLOCKS);

        this.tag(GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS)
                .add(GCBlocks.METEORIC_IRON_DOOR);

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(GCBlocks.MARS_WATER_ICE, GCBlocks.MARS_LAYERED_ICE, GCBlocks.MARS_DRY_ICE, GCBlocks.MARS_FROZEN_BRINE)
                .add(GCBlocks.MERCURY_PLAINS_ROCK, GCBlocks.MERCURY_IMPACT_BRECCIA)
                .add(GCBlocks.MOON_ANORTHOSITE, GCBlocks.MOON_IMPACT_BRECCIA)
                .add(GCBlocks.MARS_WEATHERED_BASALT, GCBlocks.MARS_SEDIMENTARY_ROCK)
                .add(GCBlocks.VENUS_PLAINS_BASALT, GCBlocks.VENUS_TESSERA_ROCK, GCBlocks.VENUS_FLOW_BASALT)
                .forceAddTag(GCBlockTags.MACHINES)
                .addTag(GCBlockTags.DECORATION_BLOCKS)
                .add(stairs)
                .add(slabs)
                .add(walls)
                .add(Arrays.stream(PipeColor.byRainbowOrder()).map(GCBlocks.GLASS_FLUID_PIPES::get).toArray(Block[]::new))
                .add(GCBlocks.COLORED_ALUMINUM_WIRES.values().toArray(Block[]::new))
                .add(GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES.values().toArray(Block[]::new))
                .add(GCBlocks.FLAGS.colorMap().values().toArray(Block[]::new))
                .add(
                        GCBlocks.MARS_IRON_ORE,
                        GCBlocks.ASTEROID_IRON_ORE,
                        GCBlocks.MOON_COPPER_ORE,
                        GCBlocks.LUNASLATE_COPPER_ORE,
                        GCBlocks.MARS_COPPER_ORE,
                        GCBlocks.VENUS_COPPER_ORE,
                        GCBlocks.SILICON_ORE,
                        GCBlocks.DEEPSLATE_SILICON_ORE,
                        GCBlocks.ASTEROID_SILICON_ORE,
                        GCBlocks.TIN_ORE,
                        GCBlocks.DEEPSLATE_TIN_ORE,
                        GCBlocks.MOON_TIN_ORE,
                        GCBlocks.LUNASLATE_TIN_ORE,
                        GCBlocks.MARS_TIN_ORE, GCBlocks.VENUS_TIN_ORE,
                        GCBlocks.ALUMINUM_ORE,
                        GCBlocks.DEEPSLATE_ALUMINUM_ORE,
                        GCBlocks.ASTEROID_ALUMINUM_ORE,
                        GCBlocks.VENUS_ALUMINUM_ORE,
                        GCBlocks.MOON_CHEESE_ORE,
                        GCBlocks.LUNAR_SAPPHIRE_ORE,
                        GCBlocks.OLIVINE_BASALT,
                        GCBlocks.RICH_OLIVINE_BASALT,
                        GCBlocks.FALLEN_METEOR,
                        GCBlocks.DESH_ORE,
                        GCBlocks.ILMENITE_ORE,
                        GCBlocks.GALENA_ORE,
                        GCBlocks.SOLAR_ORE,

                        GCBlocks.OLIVINE_CLUSTER,
                        GCBlocks.MERCURY_CRYSTAL_CLUSTER,
                        GCBlocks.TIN_LADDER,
                        GCBlocks.FUELING_PAD,
                        GCBlocks.ROCKET_LAUNCH_PAD,
                        GCBlocks.GLOWSTONE_LANTERN,
                        GCBlocks.UNLIT_LANTERN,
                        GCBlocks.UNLIT_SOUL_LANTERN,
                        GCBlocks.IRON_GRATING,
                        GCBlocks.WALKWAY,
                        GCBlocks.WIRE_WALKWAY,
                        GCBlocks.HEAVY_WIRE_WALKWAY,
                        GCBlocks.FLUID_PIPE_WALKWAY,
                        GCBlocks.CRYOGENIC_CHAMBER,
                        GCBlocks.CRYOGENIC_CHAMBER_PART,
                        GCBlocks.SOLAR_PANEL_PART,
                        GCBlocks.AIR_LOCK_FRAME,
                        GCBlocks.AIR_LOCK_CONTROLLER,
                        GCBlocks.SEALABLE_ALUMINUM_WIRE,
                        GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE,

                        GCBlocks.SILICON_BLOCK,
                        GCBlocks.METEORIC_IRON_BLOCK,
                        GCBlocks.DESH_BLOCK,
                        GCBlocks.ALUMINUM_BLOCK,
                        GCBlocks.TIN_BLOCK,
                        GCBlocks.TITANIUM_BLOCK,
                        GCBlocks.LEAD_BLOCK,
                        GCBlocks.LUNAR_SAPPHIRE_BLOCK,
                        GCBlocks.OLIVINE_BLOCK,
                        GCBlocks.BUDDING_OLIVINE,
                        GCBlocks.RAW_METEORIC_IRON_BLOCK,
                        GCBlocks.RAW_DESH_BLOCK,
                        GCBlocks.RAW_ALUMINUM_BLOCK,
                        GCBlocks.RAW_TIN_BLOCK,
                        GCBlocks.RAW_TITANIUM_BLOCK,
                        GCBlocks.RAW_LEAD_BLOCK,

                        GCBlocks.MOON_TURF,
                        GCBlocks.MOON_DIRT,
                        GCBlocks.MOON_DIRT_PATH,
                        GCBlocks.MOON_SURFACE_ROCK,
                        GCBlocks.MOON_DUNGEON_BRICK,
                        GCBlocks.MARS_SURFACE_ROCK,
                        GCBlocks.MARS_SUB_SURFACE_ROCK,
                        GCBlocks.SOFT_VENUS_ROCK,
                        GCBlocks.HARD_VENUS_ROCK,
                        GCBlocks.SCORCHED_VENUS_ROCK,
                        GCBlocks.VENUS_PLAINS_BASALT,
                        GCBlocks.VENUS_TESSERA_ROCK,
                        GCBlocks.VENUS_FLOW_BASALT,
                        GCBlocks.VOLCANIC_ROCK,
                        GCBlocks.PUMICE,
                        GCBlocks.VAPOR_SPOUT,
                        GCBlocks.FUMAROLE,
                        GCBlocks.HOT_LAVA_ROCK,
                        GCBlocks.FRESH_VOLCANIC_ROCK,
                        GCBlocks.LAVA_BOMB_CORE,
                        GCBlocks.VOLCANIC_GLASS,
                        GCBlocks.POLAR_ICE,
                        GCBlocks.HEAT_SINK,
                        GCBlocks.SURGE_ARRESTOR,
                        GCBlocks.TELESCOPE,
                        GCBlocks.RED_SLIMELING_EGG,
                        GCBlocks.BLUE_SLIMELING_EGG,
                        GCBlocks.YELLOW_SLIMELING_EGG,
                        GCBlocks.CALORIS_VAULT_BRICKS,
                        GCBlocks.CHISELED_CALORIS_VAULT_BRICKS,
                        GCBlocks.CALORIS_VAULT_LAMP,
                        GCBlocks.ASTEROID_ROCK,
                        GCBlocks.ASTEROID_ROCK_1,
                        GCBlocks.ASTEROID_ROCK_2,
                        GCBlocks.DENSE_ICE,

                        GCBlocks.TIN_DECORATION.block(),
                        GCBlocks.COPPER_DECORATION.block(),
                        GCBlocks.BRONZE_DECORATION.block(),
                        GCBlocks.STEEL_DECORATION.block(),
                        GCBlocks.TITANIUM_DECORATION.block(),
                        GCBlocks.IRON_DECORATION.block(),
                        GCBlocks.ALUMINUM_DECORATION.block(),
                        GCBlocks.DARK_DECORATION.block(),
                        GCBlocks.METEORIC_IRON_DECORATION.block(),
                        GCBlocks.TIN_DECORATION.detailedBlock(),
                        GCBlocks.COPPER_DECORATION.detailedBlock(),
                        GCBlocks.BRONZE_DECORATION.detailedBlock(),
                        GCBlocks.STEEL_DECORATION.detailedBlock(),
                        GCBlocks.TITANIUM_DECORATION.detailedBlock(),
                        GCBlocks.IRON_DECORATION.detailedBlock(),
                        GCBlocks.ALUMINUM_DECORATION.detailedBlock(),
                        GCBlocks.METEORIC_IRON_DECORATION.detailedBlock(),
                        GCBlocks.DARK_DECORATION.detailedBlock(),
                        GCBlocks.MOON_ROCK,
                        GCBlocks.MOON_ROCK_BRICK,
                        GCBlocks.CRACKED_MOON_ROCK_BRICK,
                        GCBlocks.POLISHED_MOON_ROCK,
                        GCBlocks.CHISELED_MOON_ROCK_BRICK,
                        GCBlocks.MOON_ROCK_PILLAR,
                        GCBlocks.LUNASLATE,
                        GCBlocks.COBBLED_MOON_ROCK,
                        GCBlocks.COBBLED_LUNASLATE,
                        GCBlocks.MOON_BASALT,
                        GCBlocks.MOON_BASALT_BRICK,
                        GCBlocks.CRACKED_MOON_BASALT_BRICK,
                        GCBlocks.MARS_STONE,
                        GCBlocks.MARS_COBBLESTONE,

                        GCBlocks.MERCURY_SURFACE_ROCK,
                        GCBlocks.MERCURY_SUB_SURFACE_ROCK,
                        GCBlocks.MERCURY_STONE,
                        GCBlocks.MERCURY_SCARP_ROCK
                );

        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(GCBlocks.MOON_CHEESE_BLOCK)
                .add(GCBlocks.MOON_CHEESE_LOG)
                .add(GCBlocks.LUNAR_CARTOGRAPHY_TABLE)
                .add(GCBlocks.PARACHEST);

        this.tag(BlockTags.SAND).add(GCBlocks.MARS_BASALTIC_SAND);

        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(GCBlocks.MERCURY_ROCKY_REGOLITH, GCBlocks.MERCURY_DARK_REGOLITH)
                .add(GCBlocks.MOON_ROCKY_REGOLITH, GCBlocks.MOON_MARE_REGOLITH)
                .add(GCBlocks.MARS_ROCKY_REGOLITH, GCBlocks.MARS_BASALTIC_SAND)
                .add(GCBlocks.VENUS_STONY_REGOLITH)
                .add(GCBlocks.MOON_TURF)
                .add(GCBlocks.MOON_DIRT)
                .add(GCBlocks.MOON_DIRT_PATH);

        this.tag(BlockTags.MINEABLE_WITH_HOE)
                .add(GCBlocks.MOON_CHEESE_LEAVES)
                .add(GCBlocks.CAVERNOUS_VINES)
                .add(GCBlocks.CAVERNOUS_VINES_PLANT);

        this.tag(BlockTags.SWORD_EFFICIENT)
                .add(GCBlocks.CAVERNOUS_VINES)
                .add(GCBlocks.CAVERNOUS_VINES_PLANT);

        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .forceAddTag(GCBlockTags.MACHINES)
                .add(
                        GCBlocks.IRON_GRATING,
                        GCBlocks.WALKWAY,
                        GCBlocks.WIRE_WALKWAY,
                        GCBlocks.HEAVY_WIRE_WALKWAY,
                        GCBlocks.FLUID_PIPE_WALKWAY,
                        GCBlocks.MARS_IRON_ORE,
                        GCBlocks.ASTEROID_IRON_ORE,
                        GCBlocks.MOON_COPPER_ORE,
                        GCBlocks.LUNASLATE_COPPER_ORE,
                        GCBlocks.MARS_COPPER_ORE,
                        GCBlocks.VENUS_COPPER_ORE,
                        GCBlocks.TIN_ORE,
                        GCBlocks.DEEPSLATE_TIN_ORE,
                        GCBlocks.MOON_TIN_ORE,
                        GCBlocks.LUNASLATE_TIN_ORE,
                        GCBlocks.MARS_TIN_ORE,
                        GCBlocks.VENUS_TIN_ORE,
                        GCBlocks.ALUMINUM_ORE,
                        GCBlocks.DEEPSLATE_ALUMINUM_ORE,
                        GCBlocks.ASTEROID_ALUMINUM_ORE,
                        GCBlocks.VENUS_ALUMINUM_ORE,
                        GCBlocks.MOON_CHEESE_ORE,
                        GCBlocks.GALENA_ORE,
                        GCBlocks.SOLAR_ORE,
                        GCBlocks.RAW_TIN_BLOCK,
                        GCBlocks.TIN_BLOCK,
                        GCBlocks.RAW_ALUMINUM_BLOCK,
                        GCBlocks.ALUMINUM_BLOCK,
                        GCBlocks.RAW_LEAD_BLOCK,
                        GCBlocks.LEAD_BLOCK,
                        GCBlocks.RAW_METEORIC_IRON_BLOCK,
                        GCBlocks.METEORIC_IRON_BLOCK
                );

        this.tag(BlockTags.NEEDS_IRON_TOOL).add(
                GCBlocks.VOLCANIC_GLASS,
                GCBlocks.CALORIS_VAULT_BRICKS,
                GCBlocks.CHISELED_CALORIS_VAULT_BRICKS,
                GCBlocks.CALORIS_VAULT_LAMP,
                GCBlocks.SILICON_ORE,
                GCBlocks.DEEPSLATE_SILICON_ORE,
                GCBlocks.ASTEROID_SILICON_ORE,
                GCBlocks.FALLEN_METEOR,
                GCBlocks.LUNAR_SAPPHIRE_ORE,
                GCBlocks.SILICON_BLOCK
        );

        this.tag(BlockTags.NEEDS_DIAMOND_TOOL).add(
                GCBlocks.DESH_ORE,
                GCBlocks.ILMENITE_ORE,
                GCBlocks.RAW_DESH_BLOCK,
                GCBlocks.DESH_BLOCK,
                GCBlocks.RAW_TITANIUM_BLOCK,
                GCBlocks.TITANIUM_BLOCK
        );

        var replaceableTagAppender = this.tag(BlockTags.REPLACEABLE);
        provider.lookupOrThrow(Registries.BLOCK)
                .filterElements(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Constant.MOD_ID) && block.defaultBlockState().canBeReplaced())
                .listElementIds()
                .forEach(replaceableTagAppender::add);
    }

    protected FabricTagProvider<Block>.@NotNull FabricTagBuilder tag(TagKey<Block> tag) {
        return this.getOrCreateTagBuilder(tag);
    }
}

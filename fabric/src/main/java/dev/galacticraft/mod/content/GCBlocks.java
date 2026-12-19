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

package dev.galacticraft.mod.content;

import dev.galacticraft.machinelib.api.block.SimpleMachineBlock;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry.DecorationSet;
import dev.galacticraft.mod.content.block.boss.BossSpawner;
import dev.galacticraft.mod.content.block.decoration.*;
import dev.galacticraft.mod.content.block.environment.*;
import dev.galacticraft.mod.content.block.machine.*;
import dev.galacticraft.mod.content.block.special.*;
import dev.galacticraft.mod.content.block.special.telepad.ShortRangeTelepadBlock;
import dev.galacticraft.mod.content.block.special.telepad.TelepadFrameBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier1.AluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier1.SealableAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier2.HeavyAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier2.HeavySealableAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.AstroMinerBaseBlock;
import dev.galacticraft.mod.content.block.special.fluidpipe.GlassFluidPipeBlock;
import dev.galacticraft.mod.content.block.special.fluidpipe.SealableGlassFluidPipeBlock;
import dev.galacticraft.mod.content.block.special.launchpad.FuelPadBlock;
import dev.galacticraft.mod.content.block.special.launchpad.LaunchPadBlock;
import dev.galacticraft.mod.content.block.special.walkway.GlassFluidPipeWalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.HeavyWireWalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.WalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.WireWalkwayBlock;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import dev.galacticraft.mod.util.MultiBlockUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToIntFunction;

@SuppressWarnings("unused")
public class GCBlocks {
    public static final GCBlockRegistry BLOCKS = new GCBlockRegistry();

    // FLUIDS
    public static final LiquidBlock CRUDE_OIL = BLOCKS.register(Constant.Block.CRUDE_OIL,
            new CrudeOilBlock(GCFluids.CRUDE_OIL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .noCollission().pushReaction(PushReaction.DESTROY).ignitedByLava().replaceable().liquid()
                    .strength(100.0F, 1000.0F).noLootTable()));

    public static final LiquidBlock FUEL = BLOCKS.register(Constant.Block.FUEL,
            new LiquidBlock(GCFluids.FUEL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                    .noCollission().pushReaction(PushReaction.DESTROY).ignitedByLava().replaceable().liquid()
                    .strength(50.0F, 50.0F).noLootTable()));

    public static final LiquidBlock SULFURIC_ACID = BLOCKS.register(Constant.Block.SULFURIC_ACID,
            new LiquidBlock(GCFluids.SULFURIC_ACID, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .noCollission().pushReaction(PushReaction.DESTROY).replaceable().liquid()
                    .strength(50.0F, 50.0F).noLootTable()));

    public static final LiquidBlock BACTERIAL_SLUDGE = BLOCKS.register(Constant.Block.BACTERIAL_SLUDGE,
            new BacterialSludgeBlock(GCFluids.BACTERIAL_SLUDGE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
                    .noCollission().pushReaction(PushReaction.DESTROY).replaceable().liquid().lightLevel(state -> 15)
                    .strength(100.0F).noLootTable()));

    public static final LiquidBlock HELIUM_3 = BLOCKS.register("helium_3",
            new LiquidBlock(GCFluids.HELIUM_3, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).replaceable().liquid()
                    .lightLevel(state -> state.getValue(LiquidBlock.LEVEL) == 0 ? 10 : 7)
                    .strength(100.0F).noLootTable()));

    // DECORATION BLOCKS
    public static final DecorationSet ALUMINUM_DECORATION = BLOCKS.registerDecoration(Constant.Block.ALUMINUM_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet BRONZE_DECORATION = BLOCKS.registerDecoration(Constant.Block.BRONZE_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet COPPER_DECORATION = BLOCKS.registerDecoration(Constant.Block.COPPER_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet IRON_DECORATION = BLOCKS.registerDecoration(Constant.Block.IRON_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet METEORIC_IRON_DECORATION = BLOCKS.registerDecoration(Constant.Block.METEORIC_IRON_DECORATION, BlockBehaviour.Properties.ofFullCopy(IRON_DECORATION.block()).mapColor(MapColor.RAW_IRON), 2.5F, 3.0F);
    public static final DecorationSet STEEL_DECORATION = BLOCKS.registerDecoration(Constant.Block.STEEL_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet TIN_DECORATION = BLOCKS.registerDecoration(Constant.Block.TIN_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet TITANIUM_DECORATION = BLOCKS.registerDecoration(Constant.Block.TITANIUM_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet DARK_DECORATION = BLOCKS.registerDecoration(Constant.Block.DARK_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);

    public static final Block CANNED_FOOD = BLOCKS.register(Constant.Block.CANNED_FOOD, new CannedFoodBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F).sound(SoundType.METAL).noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY)));
    public static final GCRegistry.ColorSet<Block> FLAGS = BLOCKS.registerColored(Constant.Block.FLAG, color -> new FlagBlock(color, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5f, 0.5f)));

    // JUPITER CLOUDLANDS
    public static final Block DENSE_CLOUD = BLOCKS.registerWithItem("dense_cloud", new CloudBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW).strength(0.35F).sound(SoundType.WOOL)));
    public static final Block PACKED_CLOUD = BLOCKS.registerWithItem("packed_cloud", new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.QUARTZ).strength(0.9F).sound(SoundType.SNOW)));
    public static final Block AMMONIA_FROST = BLOCKS.registerWithItem("ammonia_frost", new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE).strength(0.5F).friction(0.92F).sound(SoundType.GLASS)));

    // MOON UNDERGROUND
    public static final Block LUNAR_BURROWER_EGG = BLOCKS.registerWithItem("lunar_burrower_egg", new LunarBurrowerEggBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.STONE).noOcclusion()));
    public static final Block LUNAR_BREAKDOWN_RUBBLE = BLOCKS.registerWithItem("lunar_breakdown_rubble", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_BREAKDOWN_RUBBLE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_SCATTERED_FRAGMENTS = BLOCKS.registerWithItem("lunar_scattered_fragments", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_SCATTERED_FRAGMENTS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_FALLEN_ROOF_SLAB = BLOCKS.registerWithItem("lunar_fallen_roof_slab", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_FALLEN_ROOF_SLAB, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_FRACTURED_OUTCROP = BLOCKS.registerWithItem("lunar_fractured_outcrop", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_FRACTURED_OUTCROP, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_BASALT_WALL_SHELF = BLOCKS.registerWithItem("lunar_basalt_wall_shelf", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_BASALT_WALL_SHELF, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_CEILING_BREAKDOWN = BLOCKS.registerWithItem("lunar_ceiling_breakdown", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_CEILING_BREAKDOWN, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_BASALT_BREAKDOWN_RUBBLE = BLOCKS.registerWithItem("lunar_basalt_breakdown_rubble", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_BASALT_BREAKDOWN_RUBBLE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block LUNAR_FROSTED_BREAKDOWN_RUBBLE = BLOCKS.registerWithItem("lunar_frosted_breakdown_rubble", new LunarFormationBlock(LunarFormationBlock.Kind.LUNAR_FROSTED_BREAKDOWN_RUBBLE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block ABANDONED_SURVEY_BEACON = BLOCKS.registerWithItem("abandoned_survey_beacon", new LunarFormationBlock(LunarFormationBlock.Kind.ABANDONED_SURVEY_BEACON, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block HELION_NODULES = BLOCKS.registerWithItem("helion_nodules", new LunarFormationBlock(LunarFormationBlock.Kind.HELION_NODULES, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops().lightLevel(state -> 8)));
    public static final Block HELION_WALL_CRUST = BLOCKS.registerWithItem("helion_wall_crust", new LunarFormationBlock(LunarFormationBlock.Kind.HELION_WALL_CRUST, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops().lightLevel(state -> 5)));
    public static final Block HELIUM_3_VENT = BLOCKS.registerWithItem("helium_3_vent", new LunarFormationBlock(LunarFormationBlock.Kind.HELIUM_3_VENT, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops().lightLevel(state -> 12)));
    public static final Block BURROWER_EGG_CLUSTER = BLOCKS.registerWithItem("burrower_egg_cluster", new LunarFormationBlock(LunarFormationBlock.Kind.BURROWER_EGG_CLUSTER, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.STONE).noOcclusion()));
    public static final Block BURROWER_BROKEN_EGGSHELL = BLOCKS.registerWithItem("burrower_broken_eggshell", new LunarFormationBlock(LunarFormationBlock.Kind.BURROWER_BROKEN_EGGSHELL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.STONE).noOcclusion()));
    public static final Block BURROWER_EXCAVATED_TAILINGS = BLOCKS.registerWithItem("burrower_excavated_tailings", new LunarFormationBlock(LunarFormationBlock.Kind.BURROWER_EXCAVATED_TAILINGS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.GRAVEL).noOcclusion()));
    public static final Block BURROWER_DEN_SCRAPS = BLOCKS.registerWithItem("burrower_den_scraps", new LunarFormationBlock(LunarFormationBlock.Kind.BURROWER_DEN_SCRAPS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.STONE).noOcclusion()));
    public static final Block VESICULAR_LUNAR_BASALT = BLOCKS.registerWithItem("vesicular_lunar_basalt", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT)));
    public static final Block ICE_BEARING_BRECCIA = BLOCKS.registerWithItem("ice_bearing_breccia", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));

    // MOON NATURAL
    public static final Block MOON_ROCKY_REGOLITH = BLOCKS.registerWithItem(Constant.Block.MOON_ROCKY_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.GRAVEL)));
    public static final Block MOON_MARE_REGOLITH = BLOCKS.registerWithItem(Constant.Block.MOON_MARE_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_GRAY).sound(SoundType.SAND)));
    public static final Block MOON_ANORTHOSITE = BLOCKS.registerWithItem(Constant.Block.MOON_ANORTHOSITE, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final Block MOON_IMPACT_BRECCIA = BLOCKS.registerWithItem(Constant.Block.MOON_IMPACT_BRECCIA, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.COLOR_GRAY)));
    public static final Block MOON_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_SURFACE_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_STAIRS, new StairBlock(MOON_SURFACE_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK)));
    public static final Block MOON_SURFACE_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK)));
    public static final Block MOON_SURFACE_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK)));
    public static final Block MOON_TURF = BLOCKS.registerWithItem(Constant.Block.MOON_TURF, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F)));
    public static final Block MOON_DIRT = BLOCKS.registerWithItem(Constant.Block.MOON_DIRT, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F).sound(SoundType.GRAVEL)));
    public static final Block MOON_DIRT_PATH = BLOCKS.registerWithItem(Constant.Block.MOON_DIRT_PATH, new MoonDirtPathBlock(BlockBehaviour.Properties.ofFullCopy(MOON_DIRT).strength(0.5F, 0.5F)));
    public static final Block MOON_DUNGEON_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_DUNGEON_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 2.5F).requiresCorrectToolForDrops()));

    public static final Block MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_STAIRS, new StairBlock(MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_ROCK)));
    public static final Block MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK).strength(2.5F, 6.0F)));
    public static final Block MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK)));

    public static final Block MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_STAIRS, new StairBlock(MOON_ROCK_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK)));
    public static final Block MOON_ROCK_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK).strength(2.5F, 6.0F)));
    public static final Block MOON_ROCK_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK)));

    public static final Block CRACKED_MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block CRACKED_MOON_ROCK_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_STAIRS, new StairBlock(CRACKED_MOON_ROCK_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK)));
    public static final Block CRACKED_MOON_ROCK_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK).strength(2.5F, 6.0F)));
    public static final Block CRACKED_MOON_ROCK_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK)));

    public static final Block POLISHED_MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block POLISHED_MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_STAIRS, new StairBlock(POLISHED_MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK)));
    public static final Block POLISHED_MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK).strength(2.5F, 6.0F)));
    public static final Block POLISHED_MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK)));

    public static final Block CHISELED_MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.CHISELED_MOON_ROCK_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_PILLAR = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_PILLAR, new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));

    public static final Block COBBLED_MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block COBBLED_MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_STAIRS, new StairBlock(COBBLED_MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK)));
    public static final Block COBBLED_MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK).strength(2.5F, 6.0F)));
    public static final Block COBBLED_MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK)));

    public static final Block LUNASLATE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE, new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final Block LUNASLATE_STAIRS = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_STAIRS, new StairBlock(LUNASLATE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(LUNASLATE)));
    public static final Block LUNASLATE_SLAB = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(LUNASLATE)));
    public static final Block LUNASLATE_WALL = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(LUNASLATE)));

    public static final Block COBBLED_LUNASLATE = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE, new Block(BlockBehaviour.Properties.ofFullCopy(LUNASLATE).strength(3.5F, 6.0F)));
    public static final Block COBBLED_LUNASLATE_STAIRS = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_STAIRS, new StairBlock(COBBLED_LUNASLATE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE)));
    public static final Block COBBLED_LUNASLATE_SLAB = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE)));
    public static final Block COBBLED_LUNASLATE_WALL = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE)));

    public static final Block MOON_BASALT = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_BASALT_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_STAIRS, new StairBlock(MOON_BASALT.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_BASALT)));
    public static final Block MOON_BASALT_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).strength(2.5F, 6.0F)));
    public static final Block MOON_BASALT_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT)));

    public static final Block MOON_BASALT_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_BASALT_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_STAIRS, new StairBlock(MOON_BASALT_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK)));
    public static final Block MOON_BASALT_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK).strength(3.0F, 6.0F)));
    public static final Block MOON_BASALT_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK)));

    public static final Block CRACKED_MOON_BASALT_BRICK = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block CRACKED_MOON_BASALT_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_STAIRS, new StairBlock(CRACKED_MOON_BASALT_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK)));
    public static final Block CRACKED_MOON_BASALT_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK).strength(2.5F, 6.0F)));
    public static final Block CRACKED_MOON_BASALT_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK)));

    // MOON PLANTS
    public static final Block MOON_WEED = BLOCKS.registerWithItem(Constant.Block.MOON_WEED, new MoonWeedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollission().instabreak().sound(SoundType.MOSS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).emissiveRendering((state, level, pos) -> true).lightLevel((state) -> 5)));
    public static final Block MOON_SHRUBS = BLOCKS.registerWithItem(Constant.Block.MOON_SHRUBS, new MoonShrubsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollission().instabreak().sound(SoundType.MOSS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).emissiveRendering((state, level, pos) -> true).lightLevel((state) -> 3)));
    public static final Block MOON_MOSS = BLOCKS.registerWithItem(Constant.Block.MOON_MOSS, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.MOSS).emissiveRendering((state, level, pos) -> true)));
    public static final Block MOON_TANGLE = BLOCKS.registerWithItem(Constant.Block.MOON_TANGLE, new MoonTangleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.MOSS).emissiveRendering((state, level, pos) -> true).lightLevel((state) -> 3).pushReaction(PushReaction.DESTROY).noCollission().instabreak().replaceable().noCollission().randomTicks()));

    // MARS NATURAL
    public static final Block MARS_ROCKY_REGOLITH = BLOCKS.registerWithItem(Constant.Block.MARS_ROCKY_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.GRAVEL)));
    public static final Block MARS_BASALTIC_SAND = BLOCKS.registerWithItem(Constant.Block.MARS_BASALTIC_SAND, new ColoredFallingBlock(new ColorRGBA(0x514B46), BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final Block MARS_WEATHERED_BASALT = BLOCKS.registerWithItem(Constant.Block.MARS_WEATHERED_BASALT, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final Block MARS_SEDIMENTARY_ROCK = BLOCKS.registerWithItem(Constant.Block.MARS_SEDIMENTARY_ROCK, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE).mapColor(MapColor.TERRACOTTA_BROWN)));
    public static final Block MARS_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MARS_SURFACE_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.2F).requiresCorrectToolForDrops()));
    public static final Block MARS_DUST_LAYER = BLOCKS.register(Constant.Block.MARS_DUST_LAYER, new MarsDustLayerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).noCollission().noOcclusion().instabreak().sound(SoundType.SAND).randomTicks().noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final Block MARS_SUB_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MARS_SUB_SURFACE_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.6F).requiresCorrectToolForDrops()));

    public static final Block MARS_STONE = BLOCKS.registerWithItem(Constant.Block.MARS_STONE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MARS_STONE_STAIRS = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_STAIRS, new StairBlock(MARS_STONE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARS_STONE)));
    public static final Block MARS_STONE_SLAB = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARS_STONE).strength(3.5F, 6.0F)));
    public static final Block MARS_STONE_WALL = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARS_STONE)));

    public static final Block MARS_COBBLESTONE = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MARS_COBBLESTONE_STAIRS = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_STAIRS, new StairBlock(MARS_COBBLESTONE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE)));
    public static final Block MARS_COBBLESTONE_SLAB = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_SLAB, new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE).strength(3.5F, 6.0F)));
    public static final Block MARS_COBBLESTONE_WALL = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_WALL, new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE)));

    // ASTEROID NATURAL
    public static final Block ASTEROID_ROCK = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block ASTEROID_ROCK_1 = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK_1, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block ASTEROID_ROCK_2 = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK_2, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MARS_WATER_ICE = BLOCKS.registerWithItem("mars_water_ice", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final Block MARS_LAYERED_ICE = BLOCKS.registerWithItem("mars_layered_ice", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).mapColor(MapColor.TERRACOTTA_PINK).friction(0.6F).strength(1.2F)));
    public static final Block MARS_DRY_ICE = BLOCKS.registerWithItem("mars_dry_ice", new DryIceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).mapColor(MapColor.SNOW).sound(SoundType.SNOW).strength(0.4F)));
    public static final Block MARS_FROZEN_BRINE = BLOCKS.registerWithItem("mars_frozen_brine", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).mapColor(MapColor.SAND)));
    public static final Block MOON_ICY_REGOLITH = BLOCKS.registerWithItem("moon_icy_regolith", new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.GRAVEL)));
    public static final Block DENSE_ICE = BLOCKS.registerWithItem(Constant.Block.DENSE_ICE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(1.0F).requiresCorrectToolForDrops()));

    // VENUS NATURAL
    public static final Block SOFT_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.SOFT_VENUS_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)));
    public static final Block HARD_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.HARD_VENUS_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block SCORCHED_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.SCORCHED_VENUS_ROCK, new ScorchedRockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VENUS_PLAINS_BASALT = BLOCKS.registerWithItem(Constant.Block.VENUS_PLAINS_BASALT, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VENUS_TESSERA_ROCK = BLOCKS.registerWithItem(Constant.Block.VENUS_TESSERA_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(2.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VENUS_FLOW_BASALT = BLOCKS.registerWithItem(Constant.Block.VENUS_FLOW_BASALT, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).instrument(NoteBlockInstrument.BASEDRUM).strength(2.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VENUS_STONY_REGOLITH = BLOCKS.registerWithItem(Constant.Block.VENUS_STONY_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BROWN).sound(SoundType.GRAVEL)));
    public static final Block VOLCANIC_ROCK = BLOCKS.registerWithItem(Constant.Block.VOLCANIC_ROCK, new VolcanicRockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.2F, 0.5F).requiresCorrectToolForDrops()));
    public static final Block PUMICE = BLOCKS.registerWithItem(Constant.Block.PUMICE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VAPOR_SPOUT = BLOCKS.registerWithItem(Constant.Block.VAPOR_SPOUT, new VaporSpoutBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 2.0F).requiresCorrectToolForDrops()));
    public static final Block VOLCANO_VENT = BLOCKS.registerWithItem(Constant.Block.VOLCANO_VENT, new VolcanoVentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(-1.0F, 3600000.0F).noLootTable().lightLevel(state -> 15).emissiveRendering((state, level, pos) -> true)));
    public static final Block FUMAROLE = BLOCKS.registerWithItem(Constant.Block.FUMAROLE, new dev.galacticraft.mod.content.block.environment.FumaroleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops().lightLevel(state -> 4)));
    public static final Block HOT_LAVA_ROCK = BLOCKS.registerWithItem(Constant.Block.HOT_LAVA_ROCK, new dev.galacticraft.mod.content.block.environment.HotLavaRockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops().randomTicks().lightLevel(state -> 9 - state.getValue(dev.galacticraft.mod.content.block.environment.HotLavaRockBlock.AGE) * 2).emissiveRendering((state, level, pos) -> true).isValidSpawn((state, level, pos, type) -> type.fireImmune()).hasPostProcess((state, level, pos) -> true)));
    public static final Block FRESH_VOLCANIC_ROCK = BLOCKS.registerWithItem(Constant.Block.FRESH_VOLCANIC_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).sound(SoundType.BASALT).requiresCorrectToolForDrops()));
    public static final Block LAVA_BOMB_CORE = BLOCKS.registerWithItem(Constant.Block.LAVA_BOMB_CORE, new dev.galacticraft.mod.content.block.environment.LavaBombCoreBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0F, 6.0F).sound(SoundType.BASALT).requiresCorrectToolForDrops()));
    public static final Block VOLCANIC_GLASS = BLOCKS.registerWithItem(Constant.Block.VOLCANIC_GLASS, new dev.galacticraft.mod.content.block.environment.VolcanicGlassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).strength(12.0F, 600.0F).sound(SoundType.GLASS).requiresCorrectToolForDrops()));

    // MERCURY NATURAL
    public static final Block MERCURY_ROCKY_REGOLITH = BLOCKS.registerWithItem(Constant.Block.MERCURY_ROCKY_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.STONE).sound(SoundType.GRAVEL)));
    public static final Block MERCURY_PLAINS_ROCK = BLOCKS.registerWithItem(Constant.Block.MERCURY_PLAINS_ROCK, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.STONE).strength(2.2F, 6.0F)));
    public static final Block MERCURY_IMPACT_BRECCIA = BLOCKS.registerWithItem(Constant.Block.MERCURY_IMPACT_BRECCIA, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F)));
    public static final Block MERCURY_DARK_REGOLITH = BLOCKS.registerWithItem(Constant.Block.MERCURY_DARK_REGOLITH, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.DEEPSLATE).sound(SoundType.GRAVEL)));
    public static final Block MERCURY_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MERCURY_SURFACE_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.2F).requiresCorrectToolForDrops()));
    public static final Block MERCURY_SUB_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MERCURY_SUB_SURFACE_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.6F).requiresCorrectToolForDrops()));
    public static final Block MERCURY_STONE = BLOCKS.registerWithItem(Constant.Block.MERCURY_STONE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MERCURY_SCARP_ROCK = BLOCKS.registerWithItem(Constant.Block.MERCURY_SCARP_ROCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).strength(3.4F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block POLAR_ICE = BLOCKS.registerWithItem(Constant.Block.POLAR_ICE, new dev.galacticraft.mod.content.block.environment.PolarIceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).mapColor(MapColor.ICE).strength(1.2F).requiresCorrectToolForDrops()));
    public static final Block HOLLOW_DEPOSIT = BLOCKS.registerWithItem(Constant.Block.HOLLOW_DEPOSIT, new dev.galacticraft.mod.content.block.environment.HollowDepositBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.8F).sound(SoundType.CALCITE)));
    public static final Block CALORIS_VAULT_BRICKS = BLOCKS.registerWithItem(Constant.Block.CALORIS_VAULT_BRICKS, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(40.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS)));
    public static final Block CHISELED_CALORIS_VAULT_BRICKS = BLOCKS.registerWithItem(Constant.Block.CHISELED_CALORIS_VAULT_BRICKS, new Block(BlockBehaviour.Properties.ofFullCopy(CALORIS_VAULT_BRICKS)));
    public static final Block CALORIS_VAULT_LAMP = BLOCKS.registerWithItem(Constant.Block.CALORIS_VAULT_LAMP, new Block(BlockBehaviour.Properties.ofFullCopy(CALORIS_VAULT_BRICKS).mapColor(MapColor.GOLD).lightLevel(state -> 15).emissiveRendering((state, level, pos) -> true)));
    public static final Block MERCURY_CRYSTAL_CLUSTER = BLOCKS.registerWithItem(Constant.Block.MERCURY_CRYSTAL_CLUSTER, new MercuryCrystalClusterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 9)));

    // ORES
    public static final Block SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.SILICON_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F)));
    public static final Block DEEPSLATE_SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_SILICON_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 4.5F, 3.0F)));
    public static final Block TIN_ORE = BLOCKS.registerWithItem(Constant.Block.TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F)));
    public static final Block DEEPSLATE_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 4.5F, 3.0F)));
    public static final Block ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.ALUMINUM_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F)));
    public static final Block DEEPSLATE_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_ALUMINUM_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 3.5F, 3.0F)));

    public static final Block MOON_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_COPPER_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F)));
    public static final Block LUNASLATE_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_COPPER_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(LUNASLATE, 5.0F, 5.0F)));
    public static final Block MOON_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F)));
    public static final Block LUNASLATE_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(LUNASLATE, 5.0F, 5.0F)));
    public static final Block MOON_CHEESE_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F)));
    public static final Block LUNAR_SAPPHIRE_ORE = BLOCKS.registerWithItem(Constant.Block.LUNAR_SAPPHIRE_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F)));
    public static final Block FALLEN_METEOR = BLOCKS.registerWithItem(Constant.Block.FALLEN_METEOR, new FallenMeteorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).randomTicks().noOcclusion().sound(SoundType.BASALT).requiresCorrectToolForDrops()));

    public static final Block MARS_IRON_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_IRON_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 3.5F, 3.0F)));
    public static final Block MARS_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_COPPER_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 5.0F, 5.0F)));
    public static final Block MARS_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 5.0F, 5.0F)));
    public static final Block DESH_ORE = BLOCKS.registerWithItem(Constant.Block.DESH_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 3.0F, 5.0F)));

    public static final Block ASTEROID_IRON_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_IRON_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F)));
    public static final Block ASTEROID_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ALUMINUM_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F)));
    public static final Block ILMENITE_ORE = BLOCKS.registerWithItem(Constant.Block.ILMENITE_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.0F, 5.0F)));
    public static final Block ASTEROID_SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_SILICON_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F)));

    public static final Block VENUS_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_COPPER_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 5.0F, 5.0F)));
    public static final Block VENUS_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_TIN_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 5.0F, 5.0F)));
    public static final Block VENUS_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_ALUMINUM_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 3.5F, 3.0F)));
    public static final Block GALENA_ORE = BLOCKS.registerWithItem(Constant.Block.GALENA_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(HARD_VENUS_ROCK, 3.0F, 5.0F)));
    public static final Block SOLAR_ORE = BLOCKS.registerWithItem(Constant.Block.SOLAR_ORE, new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 3.0F, 5.0F)));
    public static final Block BUDDING_OLIVINE = BLOCKS.registerWithItem(Constant.Block.BUDDING_OLIVINE, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.5F, 1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final Block OLIVINE_CLUSTER = BLOCKS.registerWithItem(Constant.Block.OLIVINE_CLUSTER, new OlivineClusterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final Block OLIVINE_BASALT = BLOCKS.registerWithItem(Constant.Block.OLIVINE_BASALT, new Block(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).strength(3.5F, 6.0F)));
    public static final Block RICH_OLIVINE_BASALT = BLOCKS.registerWithItem(Constant.Block.RICH_OLIVINE_BASALT, new Block(BlockBehaviour.Properties.ofFullCopy(OLIVINE_BASALT)));

    // COMPACT MINERAL BLOCKS
    public static final Block SILICON_BLOCK = BLOCKS.registerWithItem(Constant.Block.SILICON_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block METEORIC_IRON_BLOCK = BLOCKS.registerWithItem(Constant.Block.METEORIC_IRON_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block DESH_BLOCK = BLOCKS.registerWithItem(Constant.Block.DESH_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block ALUMINUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.ALUMINUM_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block TIN_BLOCK = BLOCKS.registerWithItem(Constant.Block.TIN_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block TITANIUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.TITANIUM_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block LEAD_BLOCK = BLOCKS.registerWithItem(Constant.Block.LEAD_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block LUNAR_SAPPHIRE_BLOCK = BLOCKS.registerWithItem(Constant.Block.LUNAR_SAPPHIRE_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block OLIVINE_BLOCK = BLOCKS.registerWithItem(Constant.Block.OLIVINE_BLOCK, new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.5F, 1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final Block RAW_METEORIC_IRON_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_METEORIC_IRON_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_DESH_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_DESH_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_ALUMINUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_ALUMINUM_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_TIN_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_TIN_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_TITANIUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_TITANIUM_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_LEAD_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_LEAD_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // CHEESE BLOCKS
    public static final Block MOON_CHEESE_BLOCK = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_BLOCK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5F).sound(SoundType.WOOL)));
    public static final Block MOON_CHEESE_LOG = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_LOG, new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5F).sound(SoundType.WOOL)));
    public static final Block MOON_CHEESE_LEAVES = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_LEAVES, new LeavesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(GCBlocks::never)));

    public static final Block MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.MOON_CHEESE_WHEEL, new MoonCheeseWheel(BlockBehaviour.Properties.of().forceSolidOn().strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final Block CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.CANDLE, BlockBehaviour.Properties.ofFullCopy(MOON_CHEESE_WHEEL).lightLevel(litBlockEmission(3))));
    public static final Block WHITE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.WHITE_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.WHITE_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block ORANGE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.ORANGE_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.ORANGE_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block MAGENTA_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.MAGENTA_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.MAGENTA_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.LIGHT_BLUE_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block YELLOW_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.YELLOW_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.YELLOW_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block LIME_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.LIME_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.LIME_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block PINK_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.PINK_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.PINK_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block GRAY_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.GRAY_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.GRAY_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.LIGHT_GRAY_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block CYAN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.CYAN_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.CYAN_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block PURPLE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.PURPLE_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.PURPLE_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block BLUE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.BLUE_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.BLUE_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block BROWN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.BROWN_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.BROWN_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block GREEN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.GREEN_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.GREEN_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block RED_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.RED_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.RED_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));
    public static final Block BLACK_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.register(Constant.Block.BLACK_CANDLE_MOON_CHEESE_WHEEL, new CandleMoonCheeseWheel(Blocks.BLACK_CANDLE, BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL)));

    // MOON VILLAGER SPECIAL
    public static final Block LUNAR_CARTOGRAPHY_TABLE = BLOCKS.registerWithItem(Constant.Block.LUNAR_CARTOGRAPHY_TABLE, new LunarCartographyTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).ignitedByLava().instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD)));

    public static final Block METEORIC_IRON_DOOR = BLOCKS.registerWithItem(Constant.Block.METEORIC_IRON_DOOR, new DoorBlock(BlockSetType.IRON, BlockBehaviour.Properties.of().strength(5.0F, 6.0F).noOcclusion().sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // SPECIAL
    public static final Block ROCKET_LAUNCH_PAD = BLOCKS.registerWithItem(Constant.Block.ROCKET_LAUNCH_PAD, new LaunchPadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 10.0F).requiresCorrectToolForDrops()));
    public static final Block FUELING_PAD = BLOCKS.registerWithItem(Constant.Block.FUELING_PAD, new FuelPadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 10.0F).requiresCorrectToolForDrops()));
    public static final Block ROCKET_WORKBENCH = BLOCKS.registerWithItem(Constant.Block.ROCKET_WORKBENCH, new RocketWorkbench(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block PARACHEST = BLOCKS.registerWithItem(Constant.Block.PARACHEST, new ParachestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST)));
    public static final Map<PipeColor, Block> COLORED_ALUMINUM_WIRES = coloredWires(false);
    public static final Map<PipeColor, Block> COLORED_HEAVY_ALUMINUM_WIRES = coloredWires(true);
    public static final Block GRAY_ALUMINUM_WIRE = COLORED_ALUMINUM_WIRES.get(PipeColor.GRAY);
    public static final Block GRAY_HEAVY_ALUMINUM_WIRE = COLORED_HEAVY_ALUMINUM_WIRES.get(PipeColor.GRAY);

    private static Map<PipeColor, Block> coloredWires(boolean heavy) {
        Map<PipeColor, Block> wires = new EnumMap<>(PipeColor.class);
        for (PipeColor color : PipeColor.values()) {
            if (color == PipeColor.CLEAR) continue;
            String name = color == PipeColor.GRAY
                    ? (heavy ? Constant.Block.GRAY_HEAVY_ALUMINUM_WIRE : Constant.Block.GRAY_ALUMINUM_WIRE)
                    : color.getName() + (heavy ? "_heavy_aluminum_wire" : "_aluminum_wire");
            Block block = heavy
                    ? new HeavyAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).forceSolidOn(), color)
                    : new AluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).forceSolidOn(), color);
            wires.put(color, BLOCKS.registerWithItem(name, block));
        }
        return wires;
    }
    public static final Block SEALABLE_ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.SEALABLE_ALUMINUM_WIRE, new SealableAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block())));
    public static final Block HEAVY_SEALABLE_ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.HEAVY_SEALABLE_ALUMINUM_WIRE, new HeavySealableAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block())));

    // GLASS FLUID PIPES
    public static final Block GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GLASS_FLUID_PIPE, new GlassFluidPipeBlock(BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).sound(SoundType.GLASS).requiresCorrectToolForDrops().forceSolidOn(), PipeColor.CLEAR));
    public static final Block WHITE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.WHITE_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.WHITE));
    public static final Block ORANGE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.ORANGE_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.ORANGE));
    public static final Block MAGENTA_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.MAGENTA_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.MAGENTA));
    public static final Block LIGHT_BLUE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_BLUE_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.LIGHT_BLUE));
    public static final Block YELLOW_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.YELLOW_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.YELLOW));
    public static final Block LIME_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIME_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.LIME));
    public static final Block PINK_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PINK_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.PINK));
    public static final Block GRAY_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GRAY_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.GRAY));
    public static final Block LIGHT_GRAY_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_GRAY_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.LIGHT_GRAY));
    public static final Block CYAN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.CYAN_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.CYAN));
    public static final Block PURPLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PURPLE_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.PURPLE));
    public static final Block BLUE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLUE_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.BLUE));
    public static final Block BROWN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BROWN_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.BROWN));
    public static final Block GREEN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GREEN_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.GREEN));
    public static final Block RED_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.RED_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.RED));
    public static final Block BLACK_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLACK_GLASS_FLUID_PIPE, new GlassFluidPipeBlock(GLASS_FLUID_PIPE.properties(), PipeColor.BLACK));

    public static final Map<PipeColor, Block> GLASS_FLUID_PIPES = Util.make(new EnumMap<>(PipeColor.class), map -> {
        map.put(PipeColor.CLEAR, GLASS_FLUID_PIPE);
        map.put(PipeColor.WHITE, WHITE_GLASS_FLUID_PIPE);
        map.put(PipeColor.ORANGE, ORANGE_GLASS_FLUID_PIPE);
        map.put(PipeColor.MAGENTA, MAGENTA_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_BLUE, LIGHT_BLUE_GLASS_FLUID_PIPE);
        map.put(PipeColor.YELLOW, YELLOW_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIME, LIME_GLASS_FLUID_PIPE);
        map.put(PipeColor.PINK, PINK_GLASS_FLUID_PIPE);
        map.put(PipeColor.GRAY, GRAY_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_GRAY, LIGHT_GRAY_GLASS_FLUID_PIPE);
        map.put(PipeColor.CYAN, CYAN_GLASS_FLUID_PIPE);
        map.put(PipeColor.PURPLE, PURPLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLUE, BLUE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BROWN, BROWN_GLASS_FLUID_PIPE);
        map.put(PipeColor.GREEN, GREEN_GLASS_FLUID_PIPE);
        map.put(PipeColor.RED, RED_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLACK, BLACK_GLASS_FLUID_PIPE);
    });

    // SEALABLE GLASS FLUID PIPES
    public static final Block SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block()), PipeColor.CLEAR));
    public static final Block WHITE_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.WHITE_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.WHITE));
    public static final Block ORANGE_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.ORANGE_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.ORANGE));
    public static final Block MAGENTA_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.MAGENTA_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.MAGENTA));
    public static final Block LIGHT_BLUE_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_BLUE_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.LIGHT_BLUE));
    public static final Block YELLOW_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.YELLOW_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.YELLOW));
    public static final Block LIME_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIME_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.LIME));
    public static final Block PINK_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PINK_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.PINK));
    public static final Block GRAY_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GRAY_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.GRAY));
    public static final Block LIGHT_GRAY_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_GRAY_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.LIGHT_GRAY));
    public static final Block CYAN_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.CYAN_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.CYAN));
    public static final Block PURPLE_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PURPLE_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.PURPLE));
    public static final Block BLUE_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLUE_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.BLUE));
    public static final Block BROWN_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BROWN_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.BROWN));
    public static final Block GREEN_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GREEN_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.GREEN));
    public static final Block RED_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.RED_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.RED));
    public static final Block BLACK_SEALABLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLACK_SEALABLE_GLASS_FLUID_PIPE, new SealableGlassFluidPipeBlock(SEALABLE_GLASS_FLUID_PIPE.properties(), PipeColor.BLACK));

    public static final Map<PipeColor, Block> SEALABLE_GLASS_FLUID_PIPES = Util.make(new EnumMap<>(PipeColor.class), map -> {
        map.put(PipeColor.CLEAR, SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.WHITE, WHITE_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.ORANGE, ORANGE_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.MAGENTA, MAGENTA_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_BLUE, LIGHT_BLUE_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.YELLOW, YELLOW_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIME, LIME_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.PINK, PINK_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.GRAY, GRAY_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_GRAY, LIGHT_GRAY_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.CYAN, CYAN_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.PURPLE, PURPLE_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLUE, BLUE_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BROWN, BROWN_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.GREEN, GREEN_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.RED, RED_SEALABLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLACK, BLACK_SEALABLE_GLASS_FLUID_PIPE);
    });

    // MISC DECOR
    public static final Block WALKWAY = BLOCKS.registerWithItem(Constant.Block.WALKWAY, new WalkwayBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 5.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block FLUID_PIPE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.FLUID_PIPE_WALKWAY, new GlassFluidPipeWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY), PipeColor.CLEAR));
    public static final Block WIRE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.WIRE_WALKWAY, new WireWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY)));
    public static final Block HEAVY_WIRE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.HEAVY_WIRE_WALKWAY, new HeavyWireWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY)));
    public static final Block TIN_LADDER = BLOCKS.registerWithItem(Constant.Block.TIN_LADDER, new TinLadderBlock(BlockBehaviour.Properties.of().forceSolidOff().noOcclusion().pushReaction(PushReaction.DESTROY).strength(1.0f, 1.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block IRON_GRATING = BLOCKS.registerWithItem(Constant.Block.IRON_GRATING, new IronGratingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));

    // VACUUM GLASS
    public static final Block VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.VACUUM_GLASS, new VacuumGlassBlock(BlockBehaviour.Properties.of().noOcclusion().sound(SoundType.GLASS)));
    public static final Block CLEAR_VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.CLEAR_VACUUM_GLASS, new VacuumGlassBlock(BlockBehaviour.Properties.of().noOcclusion().sound(SoundType.GLASS)));
    public static final Block STRONG_VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.STRONG_VACUUM_GLASS, new VacuumGlassBlock(BlockBehaviour.Properties.of().noOcclusion().sound(SoundType.GLASS)));

    // MOON GLASSES
    public static final Block OLIVINE_GLASS = BLOCKS.registerWithItem(Constant.Block.OLIVINE_GLASS, new StainedGlassBlock(DyeColor.LIME, BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion().sound(SoundType.AMETHYST)));

    public static final Block OLIVINE_GLASS_PANE = BLOCKS.registerWithItem(Constant.Block.OLIVINE_GLASS_PANE, new StainedGlassPaneBlock(DyeColor.LIME, BlockBehaviour.Properties.ofFullCopy(OLIVINE_GLASS)));

    public static final Block MOON_GLASS = BLOCKS.registerWithItem(Constant.Block.MOON_GLASS, new StainedGlassBlock(DyeColor.WHITE, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));

    public static final Block MOON_GLASS_PANE = BLOCKS.registerWithItem(Constant.Block.MOON_GLASS_PANE, new StainedGlassPaneBlock(DyeColor.WHITE, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));

    // MISC WORLD GEN
    public static final Block CAVERNOUS_VINES = BLOCKS.registerWithItem(Constant.Block.CAVERNOUS_VINES, new CavernousVinesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).randomTicks().noCollission().lightLevel(CavernousVines.emission(8)).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)));
    public static final Block CAVERNOUS_VINES_PLANT = BLOCKS.register(Constant.Block.CAVERNOUS_VINES_PLANT, new CavernousVinesPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).noCollission().lightLevel(CavernousVines.emission(8)).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY).dropsLike(CAVERNOUS_VINES)));
    public static final Block BOSS_SPAWNER = BLOCKS.registerWithItem(Constant.Block.BOSS_SPAWNER, new BossSpawner(BlockBehaviour.Properties.ofFullCopy(Blocks.SPAWNER).noLootTable().noCollission()));

    // Dungeon reward chests. Worldgen-only, so no block item; a locked one is unbreakable
    // (see TreasureChestBlock#getDestroyProgress) and an unlocked one is not worth dropping.
    public static final Block TREASURE_CHEST_TIER_1 = BLOCKS.register(Constant.Block.TREASURE_CHEST_TIER_1, new TreasureChestBlock(1, treasureChestProperties()));
    public static final Block TREASURE_CHEST_TIER_2 = BLOCKS.register(Constant.Block.TREASURE_CHEST_TIER_2, new TreasureChestBlock(2, treasureChestProperties()));
    public static final Block TREASURE_CHEST_TIER_3 = BLOCKS.register(Constant.Block.TREASURE_CHEST_TIER_3, new TreasureChestBlock(3, treasureChestProperties()));

    private static BlockBehaviour.Properties slimelingEgg(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.75F, 1.0F).sound(SoundType.SLIME_BLOCK).noOcclusion().requiresCorrectToolForDrops().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties treasureChestProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).strength(3.0F, 1200.0F).noLootTable();
    }

    // MUTLIBLOCK PARTS
    public static final BaseEntityBlock SOLAR_PANEL_PART = BLOCKS.register(Constant.Block.SOLAR_PANEL_PART, new SolarPanelPartBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(-1.0F, 5.0F).noLootTable().sound(SoundType.METAL)));
    public static final BaseEntityBlock CRYOGENIC_CHAMBER_PART = BLOCKS.register(Constant.Block.CRYOGENIC_CHAMBER_PART, new CryogenicChamberPart(BlockBehaviour.Properties.of().noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).noLootTable().sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // MISC MACHINES
    public static final Block CRYOGENIC_CHAMBER = BLOCKS.registerWithItem(Constant.Block.CRYOGENIC_CHAMBER, new CryogenicChamberBlock(BlockBehaviour.Properties.of().noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block PLAYER_TRANSPORT_TUBE = BLOCKS.registerWithItem(Constant.Block.PLAYER_TRANSPORT_TUBE, new TransportTube(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 5.0F).sound(SoundType.METAL).noCollission().forceSolidOn()));

    // MACHINES
    public static final Block CIRCUIT_FABRICATOR = BLOCKS.registerWithItem(Constant.Block.CIRCUIT_FABRICATOR, new ElectricGrillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.CIRCUIT_FABRICATOR)));
    public static final Block COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.COMPRESSOR, new CompressorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(CompressorBlock.LIT) ? 13 : 0)));
    public static final Block ELECTRIC_COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_COMPRESSOR, new ElectricGrillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_COMPRESSOR)));
    public static final Block COAL_GENERATOR = BLOCKS.registerWithItem(Constant.Block.COAL_GENERATOR, new CoalGeneratorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(CoalGeneratorBlock.LIT) ? 13 : 0)));
    public static final Block BASIC_SOLAR_PANEL = BLOCKS.registerWithItem(Constant.Block.BASIC_SOLAR_PANEL, SimpleMultiBlockMachineBlock.create(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.BASIC_SOLAR_PANEL), MultiBlockUtil.generateSolarPanelParts(), SOLAR_PANEL_PART));
    public static final Block RED_SLIMELING_EGG = BLOCKS.registerWithItem(Constant.Block.RED_SLIMELING_EGG, new SlimelingEggBlock(SlimelingEntity.RED, slimelingEgg(MapColor.COLOR_RED)));
    public static final Block BLUE_SLIMELING_EGG = BLOCKS.registerWithItem(Constant.Block.BLUE_SLIMELING_EGG, new SlimelingEggBlock(SlimelingEntity.BLUE, slimelingEgg(MapColor.COLOR_BLUE)));
    public static final Block YELLOW_SLIMELING_EGG = BLOCKS.registerWithItem(Constant.Block.YELLOW_SLIMELING_EGG, new SlimelingEggBlock(SlimelingEntity.YELLOW, slimelingEgg(MapColor.COLOR_YELLOW)));
    public static final Block CREEPER_EGG = BLOCKS.registerWithItem(Constant.Block.CREEPER_EGG, new CreeperEggBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GREEN).strength(3.0F, 9.0F).lightLevel(state -> 1).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final Block TELESCOPE = BLOCKS.registerWithItem(Constant.Block.TELESCOPE, new dev.galacticraft.mod.content.block.special.TelescopeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 3.0F).sound(SoundType.METAL).noOcclusion()));
    public static final Block HEAT_SINK = BLOCKS.registerWithItem(Constant.Block.HEAT_SINK, new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block SURGE_ARRESTOR = BLOCKS.registerWithItem(Constant.Block.SURGE_ARRESTOR, new dev.galacticraft.mod.content.block.environment.SurgeArrestorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).noOcclusion().requiresCorrectToolForDrops()));
    public static final Block ADVANCED_SOLAR_PANEL = BLOCKS.registerWithItem(Constant.Block.ADVANCED_SOLAR_PANEL, SimpleMultiBlockMachineBlock.create(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ADVANCED_SOLAR_PANEL), MultiBlockUtil.generateSolarPanelParts(), SOLAR_PANEL_PART));
    public static final Block ENERGY_STORAGE_MODULE = BLOCKS.registerWithItem(Constant.Block.ENERGY_STORAGE_MODULE, new ResourceStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ENERGY_STORAGE_MODULE)));
    public static final Block ENERGY_STORAGE_CLUSTER = BLOCKS.registerWithItem(Constant.Block.ENERGY_STORAGE_CLUSTER, new ResourceStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ENERGY_STORAGE_CLUSTER)));
    public static final Block ELECTRIC_FURNACE = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_FURNACE, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_FURNACE)));
    public static final Block ELECTRIC_ARC_FURNACE = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_ARC_FURNACE, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_ARC_FURNACE)));
    public static final Block TELEPAD_FRAME = BLOCKS.register("telepad_frame", new TelepadFrameBlock(BlockBehaviour.Properties.of().strength(3, 5).sound(SoundType.METAL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    public static final Block SHORT_RANGE_TELEPAD = BLOCKS.registerWithItem(Constant.Block.SHORT_RANGE_TELEPAD, new ShortRangeTelepadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3, 5).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final Block GEOTHERMAL_GENERATOR = BLOCKS.registerWithItem(Constant.Block.GEOTHERMAL_GENERATOR, new GeothermalGeneratorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block GAS_LIQUEFIER = BLOCKS.registerWithItem(Constant.Block.GAS_LIQUEFIER, new GasLiquefierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block METHANE_SYNTHESIZER = BLOCKS.registerWithItem(Constant.Block.METHANE_SYNTHESIZIER, new MethaneSynthesizerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block WATER_ELECTROLYZER = BLOCKS.registerWithItem(Constant.Block.WATER_ELECTROLYZER, new dev.galacticraft.mod.content.block.machine.WaterElectrolyzerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block WATER_PUMP = BLOCKS.registerWithItem(Constant.Block.WATER_PUMP, new dev.galacticraft.mod.content.block.machine.WaterPumpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block MOISTURE_CONDENSER = BLOCKS.registerWithItem(Constant.Block.MOISTURE_CONDENSER, new dev.galacticraft.mod.content.block.machine.MoistureCondenserBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block REFINERY = BLOCKS.registerWithItem(Constant.Block.REFINERY, new RefineryBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block FUEL_LOADER = BLOCKS.registerWithItem(Constant.Block.FUEL_LOADER, new FuelLoaderBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block CARGO_LOADER = BLOCKS.registerWithItem(Constant.Block.CARGO_LOADER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.CARGO_LOADER)));
    public static final Block LAUNCH_CONTROLLER = BLOCKS.registerWithItem(Constant.Block.LAUNCH_CONTROLLER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.LAUNCH_CONTROLLER)));
    public static final Block CARGO_UNLOADER = BLOCKS.registerWithItem(Constant.Block.CARGO_UNLOADER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.CARGO_UNLOADER)));
    public static final Block ASTRO_MINER_BASE = BLOCKS.registerWithItem(Constant.Block.ASTRO_MINER_BASE, new AstroMinerBaseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block RADAR = BLOCKS.registerWithItem(Constant.Block.RADAR, new RadarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block CANNON = BLOCKS.registerWithItem(Constant.Block.CANNON, new CannonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0F, 8.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block OXYGEN_COLLECTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_COLLECTOR, new OxygenCollectorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_SEALER = BLOCKS.registerWithItem(Constant.Block.OXYGEN_SEALER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_SEALER)));
    public static final Block OXYGEN_BUBBLE_DISTRIBUTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_BUBBLE_DISTRIBUTOR, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_BUBBLE_DISTRIBUTOR)));
    public static final Block TERRAFORMER = BLOCKS.registerWithItem(Constant.Block.TERRAFORMER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.TERRAFORMER)));
    public static final Block OXYGEN_DETECTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_DETECTOR, new OxygenDetectorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_COMPRESSOR, new OxygenCompressorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_STORAGE_MODULE = BLOCKS.registerWithItem(Constant.Block.OXYGEN_STORAGE_MODULE, new ResourceStorageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_STORAGE_MODULE)));
    public static final Block FOOD_CANNER = BLOCKS.registerWithItem(Constant.Block.FOOD_CANNER, new FoodCannerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 5.0F).sound(SoundType.METAL).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops()));
    public static final Block FLUID_TANK = BLOCKS.registerWithItem(Constant.Block.FLUID_TANK, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.FLUID_TANK)));
    public static final Block PAINTER = BLOCKS.registerWithItem(Constant.Block.PAINTER, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.PAINTER)));
    public static final Block DECONSTRUCTOR = BLOCKS.registerWithItem(Constant.Block.DECONSTRUCTOR, new SimpleMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.DECONSTRUCTOR)));

    public static final AirlockBlock AIR_LOCK_FRAME = BLOCKS.registerWithItem(Constant.Block.AIR_LOCK_FRAME, new AirlockBlock(false, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)));
    public static final AirlockBlock AIR_LOCK_CONTROLLER = BLOCKS.registerWithItem(Constant.Block.AIR_LOCK_CONTROLLER, new AirlockBlock(true, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)));
    public static final Block AIR_LOCK_SEAL = BLOCKS.register(Constant.Block.AIR_LOCK_SEAL, new AirlockSealBlock(BlockBehaviour.Properties.ofFullCopy(AIR_LOCK_FRAME).strength(-1.0f, 3600000.0f).noLootTable().isValidSpawn(GCBlocks::never)));

    // TORCHES
    public static final Block GLOWSTONE_TORCH = BLOCKS.register(Constant.Block.GLOWSTONE_TORCH, new GlowstoneTorchBlock(BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(blockStatex -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block UNLIT_TORCH = BLOCKS.register(Constant.Block.UNLIT_TORCH, new UnlitTorchBlock(Blocks.TORCH, BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(blockStatex -> 0).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block UNLIT_SOUL_TORCH = BLOCKS.register(Constant.Block.UNLIT_SOUL_TORCH, new UnlitTorchBlock(Blocks.SOUL_TORCH, BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(blockStatex -> 0).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block GLOWSTONE_WALL_TORCH = BLOCKS.register(Constant.Block.GLOWSTONE_WALL_TORCH, new GlowstoneWallTorchBlock(BlockBehaviour.Properties.ofFullCopy(GLOWSTONE_TORCH).dropsLike(GLOWSTONE_TORCH)));
    public static final Block UNLIT_WALL_TORCH = BLOCKS.register(Constant.Block.UNLIT_WALL_TORCH, new UnlitWallTorchBlock(Blocks.WALL_TORCH, BlockBehaviour.Properties.ofFullCopy(UNLIT_TORCH).dropsLike(UNLIT_TORCH)));
    public static final Block UNLIT_SOUL_WALL_TORCH = BLOCKS.register(Constant.Block.UNLIT_SOUL_WALL_TORCH, new UnlitWallTorchBlock(Blocks.SOUL_WALL_TORCH, BlockBehaviour.Properties.ofFullCopy(UNLIT_SOUL_TORCH).dropsLike(UNLIT_SOUL_TORCH)));

    // LANTERNS - Don't use registerWithItem in order for the torches to be before the lanterns
    public static final Block GLOWSTONE_LANTERN = BLOCKS.register(Constant.Block.GLOWSTONE_LANTERN, new GlowstoneLanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)));
    public static final Block UNLIT_LANTERN = BLOCKS.register(Constant.Block.UNLIT_LANTERN, new UnlitLanternBlock(Blocks.LANTERN, BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).lightLevel(state -> 0)));
    public static final Block UNLIT_SOUL_LANTERN = BLOCKS.register(Constant.Block.UNLIT_SOUL_LANTERN, new UnlitLanternBlock(Blocks.SOUL_LANTERN, BlockBehaviour.Properties.ofFullCopy(Blocks.SOUL_LANTERN).lightLevel(state -> 0)));

    public static void register() {
        dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.register();
        GCBlockPlatformHooks.register();
    }

    private static BlockBehaviour.Properties oreSettings(Block ground, float hardness, float resistance) {
        return BlockBehaviour.Properties.ofFullCopy(ground).strength(hardness, resistance).requiresCorrectToolForDrops();
    }

    private static boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return false;
    }

    private static boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, EntityType<?> entityType) {
        return false;
    }

    private static ToIntFunction<BlockState> litBlockEmission(int i) {
        return blockState -> blockState.getValue(BlockStateProperties.LIT) ? i : 0;
    }
}

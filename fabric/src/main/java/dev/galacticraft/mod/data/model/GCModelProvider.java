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

package dev.galacticraft.mod.data.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.galacticraft.machinelib.api.block.MachineBlock;
import dev.galacticraft.machinelib.api.data.model.MachineModelGenerator;
import dev.galacticraft.machinelib.client.api.model.MachineTextureBase;
import dev.galacticraft.machinelib.client.api.model.TextureProvider;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.oxygencompressor.OxygenTankInside;
import dev.galacticraft.mod.content.GCBlockRegistry;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.decoration.FlagBlock;
import dev.galacticraft.mod.content.block.decoration.IronGratingBlock;
import dev.galacticraft.mod.content.block.environment.CavernousVines;
import dev.galacticraft.mod.content.block.environment.MoonTangleBlock;
import dev.galacticraft.mod.content.block.machine.*;
import dev.galacticraft.mod.content.block.special.ParachestBlock;
import dev.galacticraft.mod.content.block.special.RocketWorkbench;
import dev.galacticraft.mod.content.block.special.SlimelingEggBlock;
import dev.galacticraft.mod.content.block.special.launchpad.AbstractLaunchPad;
import dev.galacticraft.mod.content.item.FluidCanisterItem;
import dev.galacticraft.mod.content.item.GCItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.*;
import net.minecraft.data.models.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GCModelProvider extends FabricModelProvider {
    private static final TexturedModel.Provider DETAILED_DECORATION = TexturedModel.createDefault(GCModelProvider::detailedTexture, ModelTemplates.CUBE_BOTTOM_TOP);

    public GCModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
        // GENERATE ALL GCBlockFamilies
        generator.texturedModels = Maps.newHashMap(generator.texturedModels);
        generator.fullBlockModelCustomGenerators = Maps.newHashMap(generator.fullBlockModelCustomGenerators);

        generator.texturedModels.put(GCBlocks.LUNASLATE, TexturedModel.COLUMN_WITH_WALL.get(GCBlocks.LUNASLATE));
        generator.fullBlockModelCustomGenerators.put(GCBlocks.LUNASLATE, BlockModelGenerators::createMirroredColumnGenerator);
        generator.fullBlockModelCustomGenerators.put(GCBlocks.MOON_ROCK, (block, model, textures, output) -> createHalfTurnVariant(block, model));
        generator.fullBlockModelCustomGenerators.put(GCBlocks.MOON_SURFACE_ROCK, (block, model, textures, output) -> createHalfTurnVariant(block, model));
        generator.fullBlockModelCustomGenerators.put(GCBlocks.MOON_BASALT, (block, model, textures, output) -> BlockModelGenerators.createRotatedVariant(block, model));
        generator.fullBlockModelCustomGenerators.put(GCBlocks.MARS_STONE, (block, model, textures, output) -> BlockModelGenerators.createRotatedVariant(block, model));

        List<GCBlockRegistry.DecorationSet> decorations = GCBlocks.BLOCKS.getDecorations();
        Set<Block> detailedWalls = new HashSet<>();

        decorations.forEach(decorationSet -> {
            generator.texturedModels.put(decorationSet.detailedBlock(), DETAILED_DECORATION.get(decorationSet.detailedBlock()));
            detailedWalls.add(decorationSet.detailedWall());
        });

        GCBlockFamilies.getAllFamilies()
                .filter(BlockFamily::shouldGenerateModel)
                .forEach(blockFamily -> {
                    var provider = generator.family(blockFamily.getBaseBlock());
                    provider.skipGeneratingModelsFor.addAll(detailedWalls);
                    provider.generateFor(blockFamily);
                });

        // DETAILED WALL - Special case!
        for (GCBlockRegistry.DecorationSet decorationSet : decorations) {
            this.detailedWall(generator, decorationSet.detailedBlock(), decorationSet.detailedWall());
        }

        // TORCHES
        generator.createNormalTorch(GCBlocks.GLOWSTONE_TORCH, GCBlocks.GLOWSTONE_WALL_TORCH);
        generator.createNormalTorch(GCBlocks.UNLIT_TORCH, GCBlocks.UNLIT_WALL_TORCH);
        generator.createNormalTorch(GCBlocks.UNLIT_SOUL_TORCH, GCBlocks.UNLIT_SOUL_WALL_TORCH);

        // LANTERNS
        generator.createLantern(GCBlocks.GLOWSTONE_LANTERN);
        generator.createLantern(GCBlocks.UNLIT_LANTERN);
        generator.createLantern(GCBlocks.UNLIT_SOUL_LANTERN);

        // Models authored in Blockbench are kept in resources; datagen owns the states and item delegates.
        createLunarFormation(generator, GCBlocks.LUNAR_BREAKDOWN_RUBBLE);
        createLunarFormation(generator, GCBlocks.LUNAR_SCATTERED_FRAGMENTS);
        createLunarFormation(generator, GCBlocks.LUNAR_FALLEN_ROOF_SLAB);
        createLunarFormation(generator, GCBlocks.LUNAR_FRACTURED_OUTCROP);
        createLunarFormation(generator, GCBlocks.LUNAR_BASALT_WALL_SHELF);
        createLunarFormation(generator, GCBlocks.LUNAR_CEILING_BREAKDOWN);
        createLunarFormation(generator, GCBlocks.LUNAR_BASALT_BREAKDOWN_RUBBLE);
        createLunarFormation(generator, GCBlocks.LUNAR_FROSTED_BREAKDOWN_RUBBLE);
        createLunarFormation(generator, GCBlocks.ABANDONED_SURVEY_BEACON);
        createLunarFormation(generator, GCBlocks.HELION_NODULES);
        createLunarFormation(generator, GCBlocks.HELION_WALL_CRUST);
        createLunarFormation(generator, GCBlocks.HELIUM_3_VENT);
        createLunarFormation(generator, GCBlocks.BURROWER_EGG_CLUSTER);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(GCBlocks.LUNAR_BURROWER_EGG)
                .with(PropertyDispatch.property(dev.galacticraft.mod.content.block.environment.LunarBurrowerEggBlock.HATCH)
                        .generate(stage -> Variant.variant().with(VariantProperties.MODEL,
                                Constant.id("block/lunar_burrower_egg" + (stage == 0 ? "" : stage == 1 ? "_cracked" : "_hatching"))))));
        generator.delegateItemModel(GCBlocks.LUNAR_BURROWER_EGG, Constant.id("block/lunar_burrower_egg"));
        createLunarFormation(generator, GCBlocks.BURROWER_BROKEN_EGGSHELL);
        createLunarFormation(generator, GCBlocks.BURROWER_EXCAVATED_TAILINGS);
        createLunarFormation(generator, GCBlocks.BURROWER_DEN_SCRAPS);
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(GCBlocks.VESICULAR_LUNAR_BASALT, ModelLocationUtils.getModelLocation(GCBlocks.VESICULAR_LUNAR_BASALT)));
        generator.delegateItemModel(GCBlocks.VESICULAR_LUNAR_BASALT, ModelLocationUtils.getModelLocation(GCBlocks.VESICULAR_LUNAR_BASALT));
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(GCBlocks.ICE_BEARING_BRECCIA, ModelLocationUtils.getModelLocation(GCBlocks.ICE_BEARING_BRECCIA)));
        generator.delegateItemModel(GCBlocks.ICE_BEARING_BRECCIA, ModelLocationUtils.getModelLocation(GCBlocks.ICE_BEARING_BRECCIA));
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(GCBlocks.HELIUM_3, ModelLocationUtils.getModelLocation(GCBlocks.HELIUM_3)));

        // MOON NATURAL
        this.createMoonTurf(generator);
        createRandomlyRotatedCube(generator, GCBlocks.MOON_DIRT);
        createRotatedDelegate(generator, GCBlocks.MOON_DIRT_PATH);
        generator.createTrivialCube(GCBlocks.MOON_DUNGEON_BRICK);
        generator.createTrivialCube(GCBlocks.CHISELED_MOON_ROCK_BRICK);
        generator.createAxisAlignedPillarBlock(GCBlocks.MOON_ROCK_PILLAR, TexturedModel.COLUMN);
        generator.createAxisAlignedPillarBlock(GCBlocks.OLIVINE_BLOCK, TexturedModel.COLUMN);
        generator.createTrivialCube(GCBlocks.BUDDING_OLIVINE);

        // MARS NATURAL
        createRandomlyRotatedCube(generator, GCBlocks.MARS_SURFACE_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.MOON_ROCKY_REGOLITH);
        createHalfTurnCube(generator, GCBlocks.MOON_MARE_REGOLITH);
        createHalfTurnCube(generator, GCBlocks.MOON_ANORTHOSITE);
        createRandomlyRotatedCube(generator, GCBlocks.MOON_IMPACT_BRECCIA);
        createRandomlyRotatedCube(generator, GCBlocks.MARS_ROCKY_REGOLITH);
        createRandomlyRotatedCube(generator, GCBlocks.MARS_BASALTIC_SAND);
        createRandomlyRotatedCube(generator, GCBlocks.MARS_WEATHERED_BASALT);
        createRandomlyRotatedCube(generator, GCBlocks.MARS_SEDIMENTARY_ROCK);
        createHalfTurnCube(generator, GCBlocks.MARS_SUB_SURFACE_ROCK);

        for (Block block : dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.NAMES.keySet()) {
            if (block == dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.SEALED_HATCH) generator.createOrientableTrapdoor(block);
            else if (dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.VARIANT_BASES.containsKey(block)) this.createJupiterVariant(generator, block);
            else if (block instanceof dev.galacticraft.mod.content.block.jupiter.JupiterMachineBlock) continue;
            else if (block instanceof dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.Cluster) {
                // Hanging clusters are the upright model flipped onto the underside of a cloud.
                var model = ModelLocationUtils.getModelLocation(block);
                generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch
                        .property(dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.Cluster.HANGING)
                        .select(false, Variant.variant().with(VariantProperties.MODEL, model))
                        .select(true, Variant.variant().with(VariantProperties.MODEL, model)
                                .with(VariantProperties.X_ROT, VariantProperties.Rotation.R180))));
                generator.delegateItemModel(block, model);
            } else {
                generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, ModelLocationUtils.getModelLocation(block)));
                generator.delegateItemModel(block, ModelLocationUtils.getModelLocation(block));
            }
        }
        // Jupiter's cube models and textures are authored in Blockbench.
        for (Block block : List.of(GCBlocks.DENSE_CLOUD, GCBlocks.PACKED_CLOUD, GCBlocks.AMMONIA_FROST)) {
            generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, ModelLocationUtils.getModelLocation(block)));
            generator.delegateItemModel(block, ModelLocationUtils.getModelLocation(block));
        }

        // ASTEROID NATURAL
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK);
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK_1);
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK_2);
        generator.createTrivialCube(GCBlocks.DENSE_ICE);
        createHalfTurnCube(generator, GCBlocks.MARS_WATER_ICE);
        createHalfTurnCube(generator, GCBlocks.MARS_FROZEN_BRINE);
        createHalfTurnCube(generator, GCBlocks.MARS_DRY_ICE);
        createLayeredIce(generator);
        generator.blockStateOutput.accept(BlockModelGenerators.createRotatedVariant(GCBlocks.MOON_ICY_REGOLITH,
                ModelTemplates.CUBE_BOTTOM_TOP.create(GCBlocks.MOON_ICY_REGOLITH, new TextureMapping()
                        .put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.MOON_ICY_REGOLITH, "_top"))
                        .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.MOON_ICY_REGOLITH, "_side"))
                        .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(GCBlocks.MOON_ROCKY_REGOLITH)), generator.modelOutput)));

        // VENUS NATURAL
        createRandomlyRotatedCube(generator, GCBlocks.SOFT_VENUS_ROCK);
        createHalfTurnCube(generator, GCBlocks.HARD_VENUS_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.SCORCHED_VENUS_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.VENUS_PLAINS_BASALT);
        createHalfTurnCube(generator, GCBlocks.VENUS_TESSERA_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.VENUS_FLOW_BASALT);
        createRandomlyRotatedCube(generator, GCBlocks.VENUS_STONY_REGOLITH);
        createRandomlyRotatedCube(generator, GCBlocks.VOLCANIC_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.PUMICE);
        this.createVaporSpout(generator);
        // Reuse volcanic-rock texture for the vent.
        generator.createTrivialBlock(GCBlocks.VOLCANO_VENT, new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.VOLCANO_VENT, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.VOLCANO_VENT, "_top")), ModelTemplates.CUBE_TOP);
        generator.createTrivialBlock(GCBlocks.FUMAROLE, new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.FUMAROLE, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.FUMAROLE, "_top")), ModelTemplates.CUBE_TOP);
        generator.createTrivialCube(GCBlocks.HOT_LAVA_ROCK);
        generator.createTrivialBlock(GCBlocks.FRESH_VOLCANIC_ROCK, new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.FRESH_VOLCANIC_ROCK))
                .put(TextureSlot.END, TextureMapping.getBlockTexture(GCBlocks.FRESH_VOLCANIC_ROCK, "_top")), ModelTemplates.CUBE_COLUMN);
        generator.createTrivialCube(GCBlocks.LAVA_BOMB_CORE);
        generator.createTrivialCube(GCBlocks.VOLCANIC_GLASS);

        // MERCURY NATURAL
        createRandomlyRotatedCube(generator, GCBlocks.MERCURY_ROCKY_REGOLITH);
        createHalfTurnCube(generator, GCBlocks.MERCURY_PLAINS_ROCK);
        createRandomlyRotatedCube(generator, GCBlocks.MERCURY_IMPACT_BRECCIA);
        createRandomlyRotatedCube(generator, GCBlocks.MERCURY_DARK_REGOLITH);
        createHalfTurnCube(generator, GCBlocks.MERCURY_SURFACE_ROCK);
        createHalfTurnCube(generator, GCBlocks.MERCURY_SUB_SURFACE_ROCK);
        createHalfTurnCube(generator, GCBlocks.MERCURY_STONE);
        createRandomlyRotatedCube(generator, GCBlocks.MERCURY_SCARP_ROCK);

        // MISC DECOR
        generator.createNonTemplateHorizontalBlock(GCBlocks.TIN_LADDER);
        generator.createSimpleFlatItemModel(GCBlocks.TIN_LADDER);
        this.createIronGrating(generator);

        // SPECIAL
        createWalkway(generator, GCBlocks.WALKWAY, Constant.BakedModel.WALKWAY_CONNECTOR_MARKER, Constant.BakedModel.WALKWAY_CENTER_MARKER);
        createWalkway(generator, GCBlocks.FLUID_PIPE_WALKWAY, ModelLocationUtils.getModelLocation(GCBlocks.GLASS_FLUID_PIPE), Constant.BakedModel.PIPE_WALKWAY_CENTER_MARKER);
        createWalkway(generator, GCBlocks.WIRE_WALKWAY, ModelLocationUtils.getModelLocation(GCBlocks.GRAY_ALUMINUM_WIRE), Constant.BakedModel.WIRE_WALKWAY_CENTER_MARKER);
        createWalkway(generator, GCBlocks.HEAVY_WIRE_WALKWAY, Constant.BakedModel.HEAVY_WIRE_WALKWAY_MARKER, Constant.BakedModel.HEAVY_WIRE_WALKWAY_CENTER_MARKER, Constant.id("block/heavy_wire_walkway"));
        for (Block wire : GCBlocks.COLORED_ALUMINUM_WIRES.values())
            this.createLoadedPipeBlock(generator, wire, ModelLocationUtils.getModelLocation(wire));
        for (Block wire : GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES.values())
            this.createLoadedPipeBlock(generator, wire, ModelLocationUtils.getModelLocation(wire));
        this.createAutoGeneratedModel(generator, GCBlocks.CANNED_FOOD, Constant.BakedModel.CANNED_FOOD);

        for (Block flag : GCBlocks.FLAGS.colorMap().values()) {
            generator.blockStateOutput.accept(
                    MultiVariantGenerator.multiVariant(flag).with(
                            PropertyDispatch.property(FlagBlock.SECTION)
                                    .select(FlagBlock.Section.BOTTOM, Variant.variant().with(VariantProperties.MODEL, Constant.id("block/flagpole_bottom")))
                                    .select(FlagBlock.Section.MIDDLE, Variant.variant().with(VariantProperties.MODEL, Constant.id("block/flagpole_middle")))
                                    .select(FlagBlock.Section.TOP, Variant.variant().with(VariantProperties.MODEL, Constant.id("block/flagpole_top")))
                    )
            );
        }

        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) {
            this.createLoadedPipeBlock(generator, pipe, ModelLocationUtils.getModelLocation(pipe));
        }

        generator.skipAutoItemBlock(GCBlocks.MOON_CHEESE_WHEEL);

        generator.createTrivialCube(GCBlocks.SEALABLE_ALUMINUM_WIRE);
        generator.createTrivialCube(GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE);
        // Full cubes, so they need none of the connected-pipe model machinery above.
        for (Block pipe : GCBlocks.SEALABLE_GLASS_FLUID_PIPES.values()) {
            generator.createTrivialCube(pipe);
        }
        createLaunchPadBlock(GCBlocks.FUELING_PAD, generator);
        createLaunchPadBlock(GCBlocks.ROCKET_LAUNCH_PAD, generator);
        this.createRocketWorkbench(generator);
        generator.createNonTemplateModelBlock(GCBlocks.FALLEN_METEOR);

        // VACUUM GLASS
        this.createAutoGeneratedModel(generator, GCBlocks.VACUUM_GLASS, Constant.BakedModel.VACUUM_GLASS_MODEL);
        this.createAutoGeneratedModel(generator, GCBlocks.CLEAR_VACUUM_GLASS, Constant.BakedModel.VACUUM_GLASS_MODEL);
        this.createAutoGeneratedModel(generator, GCBlocks.STRONG_VACUUM_GLASS, Constant.BakedModel.VACUUM_GLASS_MODEL);

        // MOON GLASS
        generator.createGlassBlocks(GCBlocks.OLIVINE_GLASS, GCBlocks.OLIVINE_GLASS_PANE);
        generator.createGlassBlocks(GCBlocks.MOON_GLASS, GCBlocks.MOON_GLASS_PANE);

        // ORES
        generator.createTrivialCube(GCBlocks.MARS_IRON_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_IRON_ORE);

        generator.createTrivialCube(GCBlocks.MOON_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.LUNASLATE_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.MARS_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_COPPER_ORE);

        generator.createTrivialCube(GCBlocks.SILICON_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_SILICON_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_SILICON_ORE);

        generator.createTrivialCube(GCBlocks.TIN_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_TIN_ORE);
        generator.createTrivialCube(GCBlocks.MOON_TIN_ORE);
        generator.createTrivialCube(GCBlocks.LUNASLATE_TIN_ORE);
        generator.createTrivialCube(GCBlocks.MARS_TIN_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_TIN_ORE);

        generator.createTrivialCube(GCBlocks.ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_ALUMINUM_ORE);

        generator.createTrivialCube(GCBlocks.MOON_CHEESE_ORE);

        generator.createTrivialCube(GCBlocks.LUNAR_SAPPHIRE_ORE);

        generator.createTrivialCube(GCBlocks.DESH_ORE);

        generator.createTrivialCube(GCBlocks.ILMENITE_ORE);

        generator.createTrivialCube(GCBlocks.GALENA_ORE);

        generator.createTrivialCube(GCBlocks.SOLAR_ORE);

        this.createOlivineCluster(generator, GCBlocks.OLIVINE_CLUSTER);
        generator.createSimpleFlatItemModel(GCBlocks.OLIVINE_CLUSTER, "_vertical");
        this.createOlivineCluster(generator, GCBlocks.MERCURY_CRYSTAL_CLUSTER);
        generator.createSimpleFlatItemModel(GCBlocks.MERCURY_CRYSTAL_CLUSTER, "_vertical");
        generator.createTrivialCube(GCBlocks.POLAR_ICE);
        generator.createTrivialCube(GCBlocks.HOLLOW_DEPOSIT);
        generator.createTrivialCube(GCBlocks.CALORIS_VAULT_BRICKS);
        generator.createTrivialCube(GCBlocks.CHISELED_CALORIS_VAULT_BRICKS);
        generator.createTrivialCube(GCBlocks.CALORIS_VAULT_LAMP);
        generator.createTrivialBlock(GCBlocks.HEAT_SINK, new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.HEAT_SINK, "_side"))
                .put(TextureSlot.END, TextureMapping.getBlockTexture(GCBlocks.HEAT_SINK, "_top")), ModelTemplates.CUBE_COLUMN);
        // Surge arrestor and telescope use hand-built Blockbench models in resources; only blockstates are generated.
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(GCBlocks.SURGE_ARRESTOR, ModelLocationUtils.getModelLocation(GCBlocks.SURGE_ARRESTOR)));
        generator.skipAutoItemBlock(GCBlocks.SURGE_ARRESTOR);
        generator.blockStateOutput.accept(net.minecraft.data.models.blockstates.MultiVariantGenerator.multiVariant(GCBlocks.TELESCOPE,
                        net.minecraft.data.models.blockstates.Variant.variant().with(net.minecraft.data.models.blockstates.VariantProperties.MODEL, ModelLocationUtils.getModelLocation(GCBlocks.TELESCOPE)))
                .with(BlockModelGenerators.createHorizontalFacingDispatch()));
        generator.skipAutoItemBlock(GCBlocks.TELESCOPE);
        // Egg models are hand-built; only their blockstates are generated.
        for (var egg : java.util.List.of(GCBlocks.RED_SLIMELING_EGG, GCBlocks.BLUE_SLIMELING_EGG, GCBlocks.YELLOW_SLIMELING_EGG)) {
            generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(egg)
                    .with(BlockModelGenerators.createBooleanModelDispatch(SlimelingEggBlock.CRACKED,
                            ModelLocationUtils.getModelLocation(egg, "_cracked"), ModelLocationUtils.getModelLocation(egg))));
        }
        generator.blockStateOutput.accept(BlockModelGenerators.createRotatedVariant(GCBlocks.CREEPER_EGG, ModelLocationUtils.getModelLocation(GCBlocks.CREEPER_EGG)));
        createRandomlyRotatedCube(generator, GCBlocks.OLIVINE_BASALT);
        generator.createTrivialCube(GCBlocks.RICH_OLIVINE_BASALT);

        // COMPACT MINERAL BLOCKS
        generator.createTrivialCube(GCBlocks.SILICON_BLOCK);
        generator.createTrivialCube(GCBlocks.METEORIC_IRON_BLOCK);
        generator.createTrivialCube(GCBlocks.DESH_BLOCK);
        generator.createTrivialCube(GCBlocks.ALUMINUM_BLOCK);
        generator.createTrivialCube(GCBlocks.TIN_BLOCK);
        generator.createTrivialCube(GCBlocks.TITANIUM_BLOCK);
        generator.createTrivialCube(GCBlocks.LEAD_BLOCK);
        generator.createTrivialCube(GCBlocks.LUNAR_SAPPHIRE_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_METEORIC_IRON_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_DESH_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_ALUMINUM_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_TIN_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_TITANIUM_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_LEAD_BLOCK);

        // CHEESE BLOCKS
        generator.createTrivialCube(GCBlocks.MOON_CHEESE_BLOCK);
        generator.createAxisAlignedPillarBlock(GCBlocks.MOON_CHEESE_LOG, TexturedModel.COLUMN);
        generator.createTrivialCube(GCBlocks.MOON_CHEESE_LEAVES);

        this.createCheeseWheel(generator);
        this.createCandleCheeseWheel(generator, Blocks.CANDLE, GCBlocks.CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.WHITE_CANDLE, GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.ORANGE_CANDLE, GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.MAGENTA_CANDLE, GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.LIGHT_BLUE_CANDLE, GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.YELLOW_CANDLE, GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.LIME_CANDLE, GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.PINK_CANDLE, GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.GRAY_CANDLE, GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.LIGHT_GRAY_CANDLE, GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.CYAN_CANDLE, GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.PURPLE_CANDLE, GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.BLUE_CANDLE, GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.BROWN_CANDLE, GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.GREEN_CANDLE, GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.RED_CANDLE, GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.BLACK_CANDLE, GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL);

        // MOON VILLAGER SPECIAL
        generator.copyModel(Blocks.CARTOGRAPHY_TABLE, GCBlocks.LUNAR_CARTOGRAPHY_TABLE);

        // MISC WORLD GEN
        this.createCavernousVines(generator);
        this.createMoonShrubs(generator);
        this.createMoonWeed(generator);
        this.createMoonTangle(generator);
        createRandomlyRotatedCube(generator, GCBlocks.MOON_MOSS);
        generator.createDoor(GCBlocks.METEORIC_IRON_DOOR);

        // DUMMY
        generator.createAirLikeBlock(GCBlocks.SOLAR_PANEL_PART, GCItems.BLUE_SOLAR_WAFER);

        // MISC MACHINES
        // Cryogenic chamber blockstates/models are hand-authored multi-block resources.
        generator.createNonTemplateModelBlock(GCBlocks.PLAYER_TRANSPORT_TUBE);

        //MACHINES
        MachineModelGenerator.setupMachineBaseTextures(generator, Constant.MOD_ID, MachineTextureBase.prefixed(Constant.MOD_ID, "block/machine"));

        //Front deduced automatically
        createTrivialFrontFaceMachine(generator, GCBlocks.CARGO_LOADER);
        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.LAUNCH_CONTROLLER,
                TextureProvider.builder(Constant.MOD_ID)
                        .all("block/terraformer_machine")
                        .front("block/launch_controller")
                        .back("block/launch_controller")
                        .right("block/terraformer_machine_input")
                        .particle("block/terraformer_machine")
                        .build());
        createTrivialFrontFaceMachine(generator, GCBlocks.CARGO_UNLOADER);
        createTrivialFrontFaceMachine(generator, GCBlocks.PAINTER);
        createTrivialFrontFaceMachine(generator, GCBlocks.ENERGY_STORAGE_MODULE);
        createTrivialFrontFaceMachine(generator, GCBlocks.ENERGY_STORAGE_CLUSTER);
        createTrivialFrontFaceMachine(generator, GCBlocks.ELECTRIC_ARC_FURNACE);
        createTrivialFrontFaceMachine(generator, GCBlocks.ELECTRIC_FURNACE);
        createTrivialFrontFaceMachine(generator, GCBlocks.DECONSTRUCTOR);

        //Custom front
        createTrivialFrontFaceMachine(generator, GCBlocks.FLUID_TANK, "block/machine_side");

        //Multivariant block, custom fronts
        createOxygenStorage(generator, GCBlocks.OXYGEN_STORAGE_MODULE, new String[]{
                "_1", "_2", "_3", "_4"
        });

        createOxygenCompressor(generator, GCBlocks.OXYGEN_COMPRESSOR, new String[]{
                "_small", "_medium", "_large"
        });

        createCoalGenerator(generator, GCBlocks.COAL_GENERATOR, new String[]{
                "_warming", "_cooling", "_active"
        });

        createFoodCanner(generator, GCBlocks.FOOD_CANNER, new String[]{
                "_empty", "_active"
        });

        createCompressor(generator, GCBlocks.COMPRESSOR, new String[]{
                "_lit", "_active"
        });

        //Manual build
        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.REFINERY, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .front("block/refinery_front")
                .back("block/refinery_back")
                .build()
        );

        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.TERRAFORMER,
                TextureProvider.builder(Constant.MOD_ID)
                        .all("block/terraformer_machine")
                        .front("block/terraformer_0")
                        .back("block/terraformer_0")
                        .right("block/terraformer_machine_input")
                        .particle("block/terraformer_machine")
                        .build()
        );

        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.RADAR,
                TextureProvider.builder(Constant.MOD_ID).all("block/machine_side")
                        .front("block/radar_front").top("block/radar_top").build()
        );

        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.CANNON,
                TextureProvider.builder(Constant.MOD_ID).all("block/machine_side").build()
        );

        createGasProcessingMachine(generator, GCBlocks.GAS_LIQUEFIER);
        createGasProcessingMachine(generator, GCBlocks.METHANE_SYNTHESIZER);
        createFaceMachine(generator, GCBlocks.WATER_ELECTROLYZER, null, false, null);
        createFaceMachine(generator, GCBlocks.WATER_PUMP, null, false, "block/water_pump_bottom");
        createFaceMachine(generator, GCBlocks.MOISTURE_CONDENSER, "block/moisture_condenser_top", true, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.ATMOSPHERIC_COLLECTOR, "block/atmospheric_collector_top", true, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.CONDENSATE_SEPARATOR, null, false, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.LIGHTNING_GROUNDER, "block/lightning_grounder_top", true, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PRESSURE_STABILIZER, null, false, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.STORM_CAPACITOR, null, false, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.SURVEY_BEACON, "block/survey_beacon_top", true, null);
        createFaceMachine(generator, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.VEHICLE_DOCK, "block/vehicle_dock_top", false, null);
        ResourceLocation telepad = ModelLocationUtils.getModelLocation(GCBlocks.SHORT_RANGE_TELEPAD);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(GCBlocks.SHORT_RANGE_TELEPAD, Variant.variant().with(VariantProperties.MODEL, telepad)));
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(GCBlocks.TELEPAD_FRAME, Variant.variant().with(VariantProperties.MODEL, telepad)));
        generator.delegateItemModel(GCBlocks.SHORT_RANGE_TELEPAD, telepad);
        ResourceLocation geothermal = ModelLocationUtils.getModelLocation(GCBlocks.GEOTHERMAL_GENERATOR);
        ResourceLocation geothermalActive = ModelLocationUtils.getModelLocation(GCBlocks.GEOTHERMAL_GENERATOR, "_active");
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(GCBlocks.GEOTHERMAL_GENERATOR)
                .with(BlockModelGenerators.createBooleanModelDispatch(MachineBlock.ACTIVE, geothermalActive, geothermal))
                .with(BlockModelGenerators.createHorizontalFacingDispatch()));
        generator.delegateItemModel(GCBlocks.GEOTHERMAL_GENERATOR, geothermalActive);

        //Active blocks
        createFullCubeActiveMachine(generator, GCBlocks.OXYGEN_COLLECTOR);
        createActiveMachine(generator, GCBlocks.CIRCUIT_FABRICATOR);
        createActiveMachine(generator, GCBlocks.ELECTRIC_COMPRESSOR);
        createActiveTopMachine(generator, GCBlocks.OXYGEN_SEALER);

        //Dedicated generations methods
        createSolarPanel(generator, GCBlocks.BASIC_SOLAR_PANEL);
        createSolarPanel(generator, GCBlocks.ADVANCED_SOLAR_PANEL);
        createFuelLoader(generator, GCBlocks.FUEL_LOADER);
        createOxygenBubbleGenerator(generator, GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR);

        generator.createTrivialCube(GCBlocks.OXYGEN_DETECTOR);
        generator.createNonTemplateModelBlock(GCBlocks.CRUDE_OIL);
        generator.createNonTemplateModelBlock(GCBlocks.FUEL);
        generator.createNonTemplateModelBlock(GCBlocks.SULFURIC_ACID);
        generator.createNonTemplateModelBlock(GCBlocks.BACTERIAL_SLUDGE);
        generator.createTrivialCube(GCBlocks.AIR_LOCK_FRAME);
        this.createAirLockController(generator);
        this.createParachests(generator);
    }

    private static void createGasProcessingMachine(BlockModelGenerators generator, Block block) {
        ResourceLocation model = ModelLocationUtils.getModelLocation(block);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block,
                Variant.variant().with(VariantProperties.MODEL, model))
                .with(BlockModelGenerators.createHorizontalFacingDispatch()));
        generator.delegateItemModel(block, model);
    }

    //MODEL 0 IS USED TO GENERATE ITEM MODEL
    public static ResourceLocation[] generateMultiMachineModel(BlockModelGenerators gen, String MOD_ID, Block block, String[] state)
    {
        ResourceLocation[] model_location = new ResourceLocation[state.length + 1];

        //Generate model 0, use it to create item model, save to resource location
        TextureProvider model = TextureProvider.builder(MOD_ID).sides("block/machine_side").front(TextureMapping.getBlockTexture(block).getPath()).build();
        MachineModelGenerator.generateMachineItemModel(gen, block, model);
        model_location[0] = MachineModelGenerator.generateMachineModel(gen, MachineModelGenerator.getMachineModelLocation(block), model);

        //Generate rest of models, save to resource location
        for(int i = 1; i < state.length + 1; i++) {
            model = TextureProvider.builder(MOD_ID).sides("block/machine_side").front(TextureMapping.getBlockTexture(block).getPath() + state[i - 1]).build();
            model_location[i] = MachineModelGenerator.generateMachineModel(gen, MachineModelGenerator.getMachineModelLocation(block, state[i - 1]), model);
        }

        return model_location;
    }

    public static void createTrivialFrontFaceMachine(BlockModelGenerators generator, Block block, @Nullable String front) {
        MachineModelGenerator.createTrivialMachine(generator, block, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .front(front == null ? TextureMapping.getBlockTexture(block).getPath() : front)
                .build()
        );
    }

    public static void createTrivialFrontFaceMachine(BlockModelGenerators generator, Block block) {
        createTrivialFrontFaceMachine(generator, block, null);
    }

    private static void createActiveMachine(BlockModelGenerators generator, Block block) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, new String[]{"_active"});

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(MachineBlock.ACTIVE)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, i ? model_location[1] : model_location[0])
                )));
    }

    private static void createFaceMachine(BlockModelGenerators generator, Block block, @Nullable String top, boolean animatedTop, @Nullable String bottom) {
        String front = TextureMapping.getBlockTexture(block).getPath();
        TextureProvider.Builder off = TextureProvider.builder(Constant.MOD_ID).sides("block/machine_side").front(front);
        TextureProvider.Builder on = TextureProvider.builder(Constant.MOD_ID).sides("block/machine_side").front(front + "_active");
        if (top != null) {
            off.top(top);
            on.top(animatedTop ? top + "_active" : top);
        }
        if (bottom != null) {
            off.bottom(bottom);
            on.bottom(bottom);
        }
        TextureProvider inactive = off.build();
        MachineModelGenerator.generateMachineItemModel(generator, block, inactive);
        ResourceLocation offModel = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactive);
        ResourceLocation onModel = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), on.build());
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(MachineBlock.ACTIVE)
                .generate(active -> Variant.variant().with(VariantProperties.MODEL, active ? onModel : offModel))));
    }

    private static void createActiveTopMachine(BlockModelGenerators generator, Block block) {
        TextureProvider inactive = TextureProvider.builder(Constant.MOD_ID).sides("block/machine_side").top(TextureMapping.getBlockTexture(block)).build();
        TextureProvider active = TextureProvider.builder(Constant.MOD_ID).sides("block/machine_side").top(TextureMapping.getBlockTexture(block, "_active")).build();
        MachineModelGenerator.generateMachineItemModel(generator, block, inactive);

        ResourceLocation[] model_location = new ResourceLocation[] {
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactive),
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), active)
        };

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(MachineBlock.ACTIVE)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, i ? model_location[1] : model_location[0])
                )));
    }

    private static void createOxygenBubbleGenerator(BlockModelGenerators generator, Block block) {
        TextureProvider inactive = TextureProvider.builder(Constant.MOD_ID).all(TextureMapping.getBlockTexture(block)).top(TextureMapping.getBlockTexture(block, "_top")).build();
        TextureProvider active = TextureProvider.builder(Constant.MOD_ID).all(TextureMapping.getBlockTexture(block, "_active")).top(TextureMapping.getBlockTexture(block, "_top")).build();
        MachineModelGenerator.generateMachineItemModel(generator, block, inactive);

        ResourceLocation[] model_location = new ResourceLocation[] {
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactive),
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), active)
        };

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(MachineBlock.ACTIVE)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, i ? model_location[1] : model_location[0])
                )));
    }

    private static void createFullCubeActiveMachine(BlockModelGenerators generator, Block block) {
        TextureProvider inactive = TextureProvider.all(TextureMapping.getBlockTexture(block));
        TextureProvider active = TextureProvider.all(TextureMapping.getBlockTexture(block, "_active"));
        MachineModelGenerator.generateMachineItemModel(generator, block, inactive);

        ResourceLocation[] model_location = new ResourceLocation[] {
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactive),
                MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), active)
        };

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(MachineBlock.ACTIVE)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, i ? model_location[1] : model_location[0])
                )));
    }

    private static void createCoalGenerator(BlockModelGenerators generator, Block block, String[] state) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, state);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.properties(CoalGeneratorBlock.LIT, CoalGeneratorBlock.HOT)
                .select(false, false, Variant.variant().with(VariantProperties.MODEL, model_location[0]))
                .select(true, false, Variant.variant().with(VariantProperties.MODEL, model_location[1]))
                .select(false, true, Variant.variant().with(VariantProperties.MODEL, model_location[2]))
                .select(true, true, Variant.variant().with(VariantProperties.MODEL, model_location[3]))
        ));
    }

    private static void createCompressor(BlockModelGenerators generator, Block block, String[] state) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, state);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.properties(MachineBlock.ACTIVE, CompressorBlock.LIT)
                .select(false, false, Variant.variant().with(VariantProperties.MODEL, model_location[0]))
                .select(true, false, Variant.variant().with(VariantProperties.MODEL, model_location[0]))
                .select(false, true, Variant.variant().with(VariantProperties.MODEL, model_location[1]))
                .select(true, true, Variant.variant().with(VariantProperties.MODEL, model_location[2]))
        ));
    }

    private static void createFoodCanner(BlockModelGenerators generator, Block block, String[] state) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, state);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.properties(MachineBlock.ACTIVE, FoodCannerBlock.CAN)
                .select(false, false, Variant.variant().with(VariantProperties.MODEL, model_location[1]))
                .select(true, false, Variant.variant().with(VariantProperties.MODEL, model_location[1]))
                .select(false, true, Variant.variant().with(VariantProperties.MODEL, model_location[0]))
                .select(true, true, Variant.variant().with(VariantProperties.MODEL, model_location[2]))
        ));
    }

    private static void createFuelLoader(BlockModelGenerators generator, Block block) {
        ResourceLocation[] ids = new ResourceLocation[10];
        for (int i = 0; i < 10; i++) {
            TextureProvider textures = TextureProvider.builder(Constant.MOD_ID)
                    .front(TextureMapping.getBlockTexture(block, "_" + i))
                    .back(TextureMapping.getBlockTexture(block, "_" + i))
                    .build();
            ids[i] = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, i == 9 ? "" : "_" + i), textures);
            if (i == 9) MachineModelGenerator.generateMachineItemModel(generator, block, textures);
        }
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(FuelLoaderBlock.AMOUNT)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, ids[i])
                )));
    }

    private static void createOxygenStorage(BlockModelGenerators generator, Block block, String[] state) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, state);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(ResourceStorageBlock.AMOUNT)
                .generate(i -> Variant.variant().with(VariantProperties.MODEL, model_location[i/3])
                )));
    }

    private static void createOxygenCompressor(BlockModelGenerators generator, Block block, String[] state) {
        ResourceLocation[] model_location = generateMultiMachineModel(generator, Constant.MOD_ID, block, state);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(OxygenCompressorBlock.OXYGEN_TANK_INSIDE)
                .select(OxygenTankInside.NONE, Variant.variant().with(VariantProperties.MODEL, model_location[0]))
                .select(OxygenTankInside.SMALL, Variant.variant().with(VariantProperties.MODEL, model_location[1]))
                .select(OxygenTankInside.MEDIUM, Variant.variant().with(VariantProperties.MODEL, model_location[2]))
                .select(OxygenTankInside.LARGE, Variant.variant().with(VariantProperties.MODEL, model_location[3]))
        ));
    }

    private static void createSolarPanel(BlockModelGenerators generator, Block block) {
        MachineModelGenerator.createTrivialMachine(generator, block, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .topOverride("block/solar_panel")
                .front(TextureMapping.getBlockTexture(block))
                .build()
        );
    }

    private static void createWalkway(BlockModelGenerators generator, Block walkway, ResourceLocation pipeModel, ResourceLocation centerModel) {
        createWalkway(generator, walkway, pipeModel, centerModel, Constant.id("block/walkway"));
    }

    private static void createWalkway(BlockModelGenerators generator, Block walkway, ResourceLocation pipeModel, ResourceLocation centerModel, ResourceLocation walkwayPlatform) {
        MultiPartGenerator blockState = MultiPartGenerator.multiPart(walkway)
                .with(Variant.variant().with(VariantProperties.MODEL, pipeModel))
                .with(Variant.variant().with(VariantProperties.MODEL, centerModel))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.UP), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.DOWN), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform).with(VariantProperties.X_ROT, VariantProperties.Rotation.R180))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.NORTH), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.SOUTH), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform).with(VariantProperties.X_ROT, VariantProperties.Rotation.R270))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.EAST), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.FACING, Direction.WEST), Variant.variant().with(VariantProperties.MODEL, walkwayPlatform).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.X_ROT, VariantProperties.Rotation.R270));
        generator.blockStateOutput.accept(blockState);
    }

    public static VariantProperties.Rotation getRotationFromDirection(Direction direction) {
        return switch (direction) {
            case DOWN, UP, NORTH -> VariantProperties.Rotation.R0;
            case SOUTH -> VariantProperties.Rotation.R180;
            case WEST -> VariantProperties.Rotation.R270;
            case EAST -> VariantProperties.Rotation.R90;
        };
    }

    private void createMoonTurf(BlockModelGenerators generator) {
        var block = GCBlocks.MOON_TURF;
        var textureMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(GCBlocks.MOON_DIRT))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_block_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_block_side"));
        generator.blockStateOutput.accept(BlockModelGenerators.createRotatedVariant(block, ModelTemplates.CUBE_BOTTOM_TOP.create(block, textureMapping, generator.modelOutput)));
    }

    private void createVaporSpout(BlockModelGenerators generator) {
        var textureMapping = new TextureMapping().put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.SOFT_VENUS_ROCK)).put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.VAPOR_SPOUT, "_top"));
        generator.createTrivialBlock(GCBlocks.VAPOR_SPOUT, textureMapping, ModelTemplates.CUBE_TOP);
    }

    private void createAirLockController(BlockModelGenerators generator) {
        var block = GCBlocks.AIR_LOCK_CONTROLLER;
        var textureMapping = TextureMapping.column(TextureMapping.getBlockTexture(block), TextureMapping.getBlockTexture(GCBlocks.AIR_LOCK_FRAME));
        generator.createTrivialBlock(block, textureMapping, ModelTemplates.CUBE_COLUMN);
    }

    private void createRocketWorkbench(BlockModelGenerators generator) {
        var block = GCBlocks.ROCKET_WORKBENCH;
        var textureMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block, "_bottom"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"));
        ResourceLocation resourceLocation = ModelTemplates.CUBE_BOTTOM_TOP.create(block, textureMapping, generator.modelOutput);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(RocketWorkbench.FACING)
                .generate(dir -> Variant.variant()
                        .with(VariantProperties.Y_ROT, getRotationFromDirection(dir))
                        .with(VariantProperties.MODEL, resourceLocation))
        ));
        generator.skipAutoItemBlock(block);
    }

    private void createParachests(BlockModelGenerators generator) {
        var para = MultiPartGenerator.multiPart(GCBlocks.PARACHEST);
        Direction.Plane.HORIZONTAL.forEach(state -> {
            para.with(Condition.condition().term(ParachestBlock.FACING, state), Variant.variant()
                    .with(VariantProperties.Y_ROT, getRotationFromDirection(state))
                    .with(VariantProperties.MODEL, ResourceLocation.parse("galacticraft:block/parachest/parachest")));
        });
        GCBlocks.PARACHEST.getStateDefinition().getPossibleStates().forEach(state -> {
            para.with(Condition.condition().term(ParachestBlock.FACING, state.getValue(ParachestBlock.FACING)).term(ParachestBlock.COLOR, state.getValue(ParachestBlock.COLOR)), Variant.variant()
                    .with(VariantProperties.Y_ROT, getRotationFromDirection(state.getValue(ParachestBlock.FACING)))
                    .with(VariantProperties.MODEL, ResourceLocation.parse("galacticraft:block/parachest/" + state.getValue(ParachestBlock.COLOR) + "_chute")));
        });
        generator.blockStateOutput.accept(para);
    }

    private void createLunarFormation(BlockModelGenerators generator, Block block) {
        ResourceLocation model = ModelLocationUtils.getModelLocation(block);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.property(BlockStateProperties.HORIZONTAL_FACING).generate(direction ->
                        Variant.variant().with(VariantProperties.MODEL, model)
                                .with(VariantProperties.Y_ROT, getRotationFromDirection(direction)))));
        generator.delegateItemModel(block, model);
    }

    private void createAutoGeneratedModel(BlockModelGenerators generator, Block block, ResourceLocation id) {
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, id));
    }

    private void createLoadedPipeBlock(BlockModelGenerators generator, Block block, ResourceLocation id) {
        this.createAutoGeneratedModel(generator, block, id);
        generator.skipAutoItemBlock(block);
    }

    private void createIronGrating(BlockModelGenerators generator) {
        var block = GCBlocks.IRON_GRATING;
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.property(IronGratingBlock.STATE)
                        .select(IronGratingBlock.State.LOWER, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_lower")))
                        .select(IronGratingBlock.State.UPPER, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_upper")))));
        generator.delegateItemModel(block, ModelLocationUtils.getModelLocation(block, "_lower"));
    }

    private void detailedWall(BlockModelGenerators generator, Block base, Block wall) {
        // TODO: unique textures for the top and bottom of walls rather than using the base block textures?
        var mapping = GCModelProvider.detailedTexture(base);
        var wallPost = GCModelTemplates.DETAILED_WALL_POST.create(wall, mapping, generator.modelOutput);
        var wallLowSide = GCModelTemplates.DETAILED_WALL_LOW_SIDE.create(wall, mapping, generator.modelOutput);
        var wallTallSide = GCModelTemplates.DETAILED_WALL_TALL_SIDE.create(wall, mapping, generator.modelOutput);
        generator.blockStateOutput.accept(BlockModelGenerators.createWall(wall, wallPost, wallLowSide, wallTallSide));
        var wallInventory = GCModelTemplates.DETAILED_WALL_INVENTORY.create(wall, mapping, generator.modelOutput);
        generator.delegateItemModel(wall, wallInventory);
    }

    private static void createRotatedDelegate(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(BlockModelGenerators.createRotatedVariant(block, ModelLocationUtils.getModelLocation(block)));
    }

    private static void createRandomlyRotatedCube(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(BlockModelGenerators.createRotatedVariant(block, TexturedModel.CUBE.create(block, generator.modelOutput)));
    }

    /**
     * The sides all share one texture, so turning the block cannot vary them; a second side texture shifts the dust
     * bands' warp instead.
     */
    private static void createLayeredIce(BlockModelGenerators generator) {
        Block block = GCBlocks.MARS_LAYERED_ICE;
        ResourceLocation end = TextureMapping.getBlockTexture(GCBlocks.MARS_WATER_ICE);
        ResourceLocation plain = ModelTemplates.CUBE_COLUMN.create(block, new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side")).put(TextureSlot.END, end), generator.modelOutput);
        ResourceLocation alt = ModelTemplates.CUBE_COLUMN.createWithSuffix(block, "_alt", new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side_alt")).put(TextureSlot.END, end), generator.modelOutput);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block,
                Variant.variant().with(VariantProperties.MODEL, plain),
                Variant.variant().with(VariantProperties.MODEL, plain).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180),
                Variant.variant().with(VariantProperties.MODEL, alt),
                Variant.variant().with(VariantProperties.MODEL, alt).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180)));
    }

    // Grained textures turned 90 degrees form a parquet pattern; a half turn keeps the grain running the same way.
    private static void createHalfTurnCube(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(createHalfTurnVariant(block, TexturedModel.CUBE.create(block, generator.modelOutput)));
    }

    private static MultiVariantGenerator createHalfTurnVariant(Block block, ResourceLocation model) {
        return MultiVariantGenerator.multiVariant(block,
                Variant.variant().with(VariantProperties.MODEL, model),
                Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180));
    }

    private static void createMachineDelegate(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, MachineModelGenerator.getMachineModelLocation(block)));
    }

    @Override
    public void generateItemModels(ItemModelGenerators generator) {
        dev.galacticraft.mod.content.item.jupiter.JupiterItems.NAMES.keySet().forEach(item -> generator.generateFlatItem(item, ModelTemplates.FLAT_ITEM));

        // PICTURES
        for (String e : new String[] { "earth", "moon", "mars", "venus", "jupiter", "mercury", "asteroid" })
            GCModelTemplates.PICTURE.create(Constant.id("item/" + e + "_picture"), TextureMapping.layer0(Constant.id("gui/celestialbodies/" + e)), generator.output);

        // MATERIALS
        generator.generateFlatItem(GCItems.SILICON, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_METEORIC_IRON, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.METEORIC_IRON_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.METEORIC_IRON_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_METEORIC_IRON, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_DESH, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_DESH, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_LEAD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEAD_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEAD_NUGGET, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_ALUMINUM, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ALUMINUM_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ALUMINUM_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_ALUMINUM, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_TIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_TIN, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_TITANIUM, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_TITANIUM, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.COMPRESSED_BRONZE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_COPPER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_IRON, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_STEEL, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.LUNAR_SAPPHIRE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OLIVINE_SHARD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.CARBON_FRAGMENTS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_DUST, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.VOLCANIC_GLASS_SHARD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MERCURY_CRYSTAL_SHARD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HOLLOW_SALTS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.REFLECTIVE_COATING, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BASIC_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ADVANCED_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BEAM_CORE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CANVAS, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.FLUID_MANIPULATOR, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_CONCENTRATOR, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_FAN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_VENT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SENSOR_LENS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BLUE_SOLAR_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SINGLE_SOLAR_MODULE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FULL_SOLAR_PANEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_ARRAY_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_ARRAY_PANEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.STEEL_POLE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.COPPER_CANISTER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_CANISTER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_CLOTH, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_FABRIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ORION_DRIVE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ATMOSPHERIC_VALVE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.AMBIENT_THERMAL_CONTROLLER, ModelTemplates.FLAT_ITEM);

        for (Item flag : GCItems.FLAGS.colorMap().values()) {
            GCModelTemplates.FLAG_INVENTORY.create(ModelLocationUtils.getModelLocation(flag), new TextureMapping(), generator.output);
        }

        for (Block wire : GCBlocks.COLORED_ALUMINUM_WIRES.values())
            GCModelTemplates.PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(wire.asItem()), TextureMapping.layer0(wire), generator.output);
        for (Block wire : GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES.values())
            GCModelTemplates.HEAVY_PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(wire.asItem()), TextureMapping.layer0(wire), generator.output);
        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values())
            GCModelTemplates.PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(pipe.asItem()), TextureMapping.layer0(pipe), generator.output);

        GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.WALKWAY.asItem()), TextureMapping.defaultTexture(Constant.id("block/walkway_connector")), generator.output);
        GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.FLUID_PIPE_WALKWAY.asItem()), TextureMapping.defaultTexture(Constant.id("block/glass_fluid_pipe")), generator.output);
        GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.WIRE_WALKWAY.asItem()), TextureMapping.defaultTexture(Constant.id("block/" + Constant.Block.GRAY_ALUMINUM_WIRE)), generator.output);
        GCModelTemplates.HEAVY_WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.HEAVY_WIRE_WALKWAY.asItem()), TextureMapping.defaultTexture(Constant.id("block/" + Constant.Block.GRAY_HEAVY_ALUMINUM_WIRE)), generator.output);

        // FOOD
        generator.generateFlatItem(GCItems.MOON_CHEESE_CURD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_CHEESE_SLICE, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.CRACKER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CHEESE_CRACKER, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.BURGER_BUN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.GROUND_BEEF, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BEEF_PATTY, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CHEESEBURGER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_TANGLE_FRUIT, ModelTemplates.FLAT_ITEM);

        // ROCKET PLATES
        generator.generateFlatItem(GCItems.TIER_1_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_2_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_3_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.THROWABLE_METEOR_CHUNK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HOT_THROWABLE_METEOR_CHUNK, ModelTemplates.FLAT_ITEM);

        // ARMOR
        for (var item : BuiltInRegistries.ITEM.asLookup().filterElements(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Constant.MOD_ID)).listElements().map(Holder::value).toList()) {
            if (item == GCItems.SENSOR_GLASSES) {
                continue;
            }
            if (item instanceof ArmorItem armorItem) {
                generator.generateArmorTrims(armorItem);
            }
        }

        generator.generateFlatItem(GCItems.SENSOR_GLASSES, ModelTemplates.FLAT_ITEM);

        // TOOLS + WEAPONS
        generator.generateFlatItem(GCItems.HEAVY_DUTY_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.DESH_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.STICKY_DESH_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.SLIMELING_INVENTORY_BAG, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.TITANIUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.STANDARD_WRENCH, ModelTemplates.FLAT_HANDHELD_ITEM);

        this.generateFluidCanisterModels(generator);

        // SMITHING TEMPLATES
        generator.generateFlatItem(GCItems.TITANTIUM_UPGRADE_SMITHING_TEMPLATE, ModelTemplates.FLAT_HANDHELD_ITEM);

        // BATTERIES
        generator.generateFlatItem(GCItems.BATTERY, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.INFINITE_BATTERY, Constant.Item.INFINITE_INDICATOR);

        generator.generateFlatItem(GCItems.HELIUM_3_BUCKET, ModelTemplates.FLAT_ITEM);

        // FLUID BUCKETS
        generator.generateFlatItem(GCItems.CRUDE_OIL_BUCKET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FUEL_BUCKET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SULFURIC_ACID_BUCKET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BACTERIAL_SLUDGE_BUCKET, ModelTemplates.FLAT_ITEM);

        // GALACTICRAFT INVENTORY
        generator.generateFlatItem(GCItems.PARACHUTE, ModelTemplates.FLAT_ITEM);
        GCItems.DYED_PARACHUTES.colorMap().forEach((color, parachute) -> generator.generateFlatItem(parachute, ModelTemplates.FLAT_ITEM));

        generator.generateFlatItem(GCItems.OXYGEN_MASK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_GEAR, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.SMALL_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MEDIUM_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LARGE_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.INFINITE_OXYGEN_TANK, Constant.Item.INFINITE_INDICATOR);

        generator.generateFlatItem(GCItems.SHIELD_CONTROLLER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FREQUENCY_MODULE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.EMERGENCY_KIT, ModelTemplates.FLAT_ITEM);
        // The dungeon keys are hand-written 3D models under models/item, ported from Legacy. Their
        // textures are UV sheets for that geometry rather than sprites, so a flat item model renders
        // them as an unreadable colored square.

        generator.generateFlatItem(GCItems.THERMAL_PADDING_HELMET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_CHESTPIECE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_LEGGINGS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_BOOTS, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_HELMET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_CHESTPIECE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_LEGGINGS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_BOOTS, ModelTemplates.FLAT_ITEM);

        // ROCKETS PARTS
        generator.generateFlatItem(GCItems.NOSE_CONE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_NOSE_CONE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_FIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_ROCKET_FIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_ENGINE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_ROCKET_ENGINE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_BOOSTER, ModelTemplates.FLAT_ITEM);
        var moduleModel = new ModelTemplate(java.util.Optional.of(ResourceLocation.withDefaultNamespace("builtin/entity")), java.util.Optional.empty());
        GCItems.ROCKET_MODULES.forEach(module -> generator.generateFlatItem(module, moduleModel));
        generator.generateFlatItem(GCItems.ROCKET_MODULE, moduleModel);
        generator.generateFlatItem(GCItems.ROCKET_SCHEMATIC, GCItems.TIER_2_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);

        // BUGGY PARTS
        generator.generateFlatItem(GCItems.BUGGY_WHEEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BUGGY_SEAT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BUGGY_STORAGE, ModelTemplates.FLAT_ITEM);

        // SCHEMATICS
        generator.generateFlatItem(GCItems.BASIC_ROCKET_BODY_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BASIC_ROCKET_ENGINE_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BASIC_ROCKET_CONE_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BASIC_ROCKET_FINS_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_2_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CARGO_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_BUGGY_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_3_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ASTRO_MINER_SCHEMATIC, ModelTemplates.FLAT_ITEM);

        // LEGACY MUSIC DISCS
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_MARS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_MIMAS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_ORBIT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_SPACERACE, ModelTemplates.FLAT_ITEM);

        // CANNED FOOD
        generator.generateFlatItem(GCItems.EMPTY_CAN, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.CANNED_FOOD, Constant.Item.CANNED_FOOD_LABEL);

        // SPAWN EGGS
        generator.generateFlatItem(GCItems.MOON_VILLAGER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_ZOMBIE_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_CREEPER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_SKELETON_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_SPIDER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_ENDERMAN_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_WITCH_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_PILLAGER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_EVOKER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.EVOLVED_VINDICATOR_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.LUNAR_BURROWER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.CLOUD_RAY_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.DUSK_SKITTER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.MAGMA_EEL_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.CALORIS_SENTINEL_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.SLIMELING_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.SLUDGELING_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.STATIC_JELLY_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.SALVAGE_DRONE_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.STORMHEART_LEVIATHAN_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.CURIOSITY_ROVER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.GAZER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.RUMBLER_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.COMET_CUBE_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.OLI_GRUB_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.GREY_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
        generator.generateFlatItem(GCItems.ARCH_GREY_SPAWN_EGG, GCModelTemplates.SPAWN_EGG);
    }

    private void createLayeredItem(ItemModelGenerators generator, Item item, String overlay) {
        generator.generateLayeredItem(ModelLocationUtils.getModelLocation(item), TextureMapping.getItemTexture(item), Constant.id(overlay).withPrefix("item/"));
    }

    @Contract("_ -> new")
    private static TextureMapping detailedTexture(Block block) {
        return new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.BOTTOM, ResourceLocation.parse(TextureMapping.getBlockTexture(block).toString().replace("detailed_", "")));
    }

    private void createCheeseWheel(BlockModelGenerators generators) {
        var block = GCBlocks.MOON_CHEESE_WHEEL;
        generators.createSimpleFlatItemModel(GCItems.MOON_CHEESE_WHEEL); // Must be from GCItems as this is a special case
        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(PropertyDispatch.property(BlockStateProperties.BITES)
                .select(0, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block)))
                .select(1, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice1")))
                .select(2, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice2")))
                .select(3, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice3")))
                .select(4, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice4")))
                .select(5, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice5")))
                .select(6, Variant.variant().with(VariantProperties.MODEL, ModelLocationUtils.getModelLocation(block, "_slice6")))));
    }

    private void createCandleCheeseWheel(BlockModelGenerators generators, Block candle, Block cheese) {
        var cheeseCake = ModelTemplates.CANDLE_CAKE.create(cheese, candleCheeseWheel(candle, false), generators.modelOutput);
        var litCheeseCake = ModelTemplates.CANDLE_CAKE.createWithSuffix(cheese, "_lit", candleCheeseWheel(candle, true), generators.modelOutput);
        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(cheese).with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.LIT, litCheeseCake, cheeseCake)));
    }

    private void createLaunchPadBlock(Block pad, BlockModelGenerators generator) {
        var centerModel = ModelLocationUtils.getModelLocation(pad, "_center");
        var corner = GCModelTemplates.ROCKET_LAUNCH_PAD_PART.createWithSuffix(pad, "_corner", rocketLaunchPadPart(pad, "_corner"), generator.modelOutput);
        var side = GCModelTemplates.ROCKET_LAUNCH_PAD_PART.createWithSuffix(pad, "_side", rocketLaunchPadPart(pad, "_side"), generator.modelOutput);
        var defaultModel = Variant.variant().with(VariantProperties.MODEL, centerModel);

        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(pad).with(PropertyDispatch.property(AbstractLaunchPad.PART)
                .select(AbstractLaunchPad.Part.NONE, defaultModel)
                .select(AbstractLaunchPad.Part.CENTER, defaultModel)
                .select(AbstractLaunchPad.Part.NORTH_WEST, Variant.variant().with(VariantProperties.MODEL, corner))
                .select(AbstractLaunchPad.Part.NORTH_EAST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.MODEL, corner))
                .select(AbstractLaunchPad.Part.SOUTH_WEST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270).with(VariantProperties.MODEL, corner))
                .select(AbstractLaunchPad.Part.SOUTH_EAST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180).with(VariantProperties.MODEL, corner))
                .select(AbstractLaunchPad.Part.NORTH, Variant.variant().with(VariantProperties.MODEL, side))
                .select(AbstractLaunchPad.Part.WEST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270).with(VariantProperties.MODEL, side))
                .select(AbstractLaunchPad.Part.SOUTH, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180).with(VariantProperties.MODEL, side))
                .select(AbstractLaunchPad.Part.EAST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.MODEL, side))
        ));
        generator.delegateItemModel(pad, centerModel);
    }

    private void createCavernousVines(BlockModelGenerators generator) {
        var cavernousVines = GCBlocks.CAVERNOUS_VINES;
        var cavernousVinesPlant = GCBlocks.CAVERNOUS_VINES_PLANT;
        generator.skipAutoItemBlock(cavernousVinesPlant);
        generator.createSimpleFlatItemModel(cavernousVines, "_plant");
        var resourceLocation = generator.createSuffixedVariant(cavernousVines, "", ModelTemplates.CROSS, TextureMapping::cross);
        var resourceLocation2 = generator.createSuffixedVariant(cavernousVines, "_poisonous", ModelTemplates.CROSS, TextureMapping::cross);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(cavernousVines).with(BlockModelGenerators.createBooleanModelDispatch(CavernousVines.POISONOUS, resourceLocation2, resourceLocation)));
        var resourceLocation3 = generator.createSuffixedVariant(cavernousVinesPlant, "", ModelTemplates.CROSS, TextureMapping::cross);
        var resourceLocation4 = generator.createSuffixedVariant(cavernousVinesPlant, "_poisonous", ModelTemplates.CROSS, TextureMapping::cross);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(cavernousVinesPlant).with(BlockModelGenerators.createBooleanModelDispatch(CavernousVines.POISONOUS, resourceLocation4, resourceLocation3)));
    }

    private ResourceLocation blockTextureWithSuffix(Block block, String suffix) {
        ResourceLocation resourceLocation = BuiltInRegistries.BLOCK.getKey(block);
        return resourceLocation.withPrefix("block/").withSuffix(suffix);
    }

    public final void createOlivineCluster(BlockModelGenerators generator, Block block) {
        ResourceLocation verticalModel = ModelTemplates.CROSS.createWithSuffix(block, "_vertical", TextureMapping.cross(blockTextureWithSuffix(block, "_vertical")), generator.modelOutput);
        ResourceLocation horizontalModel = ModelTemplates.CROSS.createWithSuffix(block, "_horizontal", TextureMapping.cross(blockTextureWithSuffix(block, "_horizontal")), generator.modelOutput);
        generator.skipAutoItemBlock(block);
        generator.blockStateOutput
                .accept(
                        MultiVariantGenerator.multiVariant(block)
                                .with(PropertyDispatch.property(BlockStateProperties.FACING)
                                        .select(Direction.DOWN, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R180)
                                                .with(VariantProperties.MODEL, verticalModel))
                                        .select(Direction.UP, Variant.variant()
                                                .with(VariantProperties.MODEL, verticalModel))
                                        .select(Direction.NORTH, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
                                                .with(VariantProperties.MODEL, horizontalModel))
                                        .select(
                                                Direction.SOUTH,
                                                Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180)
                                                        .with(VariantProperties.MODEL, horizontalModel))
                                        .select(
                                                Direction.WEST,
                                                Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)
                                                        .with(VariantProperties.MODEL, horizontalModel))
                                        .select(
                                                Direction.EAST,
                                                Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)
                                                        .with(VariantProperties.MODEL, horizontalModel))
                                )
                );
    }

    public void generateFluidCanisterModels(ItemModelGenerators generator) {
        ResourceLocation resourceLocation = ModelLocationUtils.getModelLocation(GCItems.FLUID_CANISTER);
        ResourceLocation resourceLocationBase = resourceLocation.withSuffix("_base");

        ModelTemplates.FLAT_ITEM.create(
                resourceLocation,
                TextureMapping.layer0(resourceLocationBase),
                generator.output,
                (id, textures) -> this.generateFluidCanisterBase(id, textures)
        );

        for (int i = 1; i <= 6; i++) {
            generator.generateLayeredItem(
                    resourceLocation.withSuffix("_" + i),
                    resourceLocationBase,
                    resourceLocation.withSuffix("_overlay_" + i)
            );
        }
    }

    public JsonObject generateFluidCanisterBase(ResourceLocation id, Map<TextureSlot, ResourceLocation> textures) {
        JsonObject baseTemplate = ModelTemplates.TWO_LAYERED_ITEM.createBaseTemplate(id, textures);
        JsonArray overrides = new JsonArray();
        String fillLevel = FluidCanisterItem.FILL_LEVEL.toString();

        for (int i = 1; i <= 6; i++) {
            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            float value = (float) (Math.floor(i * 100.0 / 6.0) / 100.0);
            predicate.addProperty(fillLevel, value);
            override.add("predicate", predicate);
            override.addProperty("model", id.withSuffix("_" + i).toString());
            overrides.add(override);
        }

        baseTemplate.add("overrides", overrides);
        return baseTemplate;
    }

    private void createMoonWeed(BlockModelGenerators generator) {
        ResourceLocation weedModel = ModelTemplates.CROSS.create(
                GCBlocks.MOON_WEED,
                TextureMapping.cross(TextureMapping.getBlockTexture(GCBlocks.MOON_WEED)),
                generator.modelOutput
        );

        generator.blockStateOutput.accept(
                BlockModelGenerators.createRotatedVariant(GCBlocks.MOON_WEED, weedModel)
        );

        generator.createSimpleFlatItemModel(GCBlocks.MOON_WEED);
    }

    private void createMoonShrubs(BlockModelGenerators generator) {
        ResourceLocation shrubsModel = ModelLocationUtils.getModelLocation(GCBlocks.MOON_SHRUBS);

        generator.blockStateOutput.accept(
                BlockModelGenerators.createRotatedVariant(GCBlocks.MOON_SHRUBS, shrubsModel)
        );

        generator.delegateItemModel(GCBlocks.MOON_SHRUBS, shrubsModel);
    }

    private void createMoonTangle(BlockModelGenerators generator) {
        Block vine = GCBlocks.MOON_TANGLE;
        ResourceLocation midModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_middle", TextureMapping.cross(blockTextureWithSuffix(vine, "_middle")), generator.modelOutput);
        ResourceLocation endModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_end", TextureMapping.cross(blockTextureWithSuffix(vine, "_end")), generator.modelOutput);
        ResourceLocation fruitTopModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_fruit_top", TextureMapping.cross(blockTextureWithSuffix(vine, "_fruit_top")), generator.modelOutput);
        ResourceLocation fruitBottomModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_fruit_bottom", TextureMapping.cross(blockTextureWithSuffix(vine, "_fruit_bottom")), generator.modelOutput);

        generator.blockStateOutput.accept(
                MultiVariantGenerator.multiVariant(vine).with(
                        PropertyDispatch.property(MoonTangleBlock.PART)
                                .select(MoonTangleBlock.Part.MIDDLE, rotatedVariants(midModel))
                                .select(MoonTangleBlock.Part.END, rotatedVariants(endModel))
                                .select(MoonTangleBlock.Part.FRUIT_TOP, rotatedVariants(fruitTopModel))
                                .select(MoonTangleBlock.Part.FRUIT_BOTTOM, rotatedVariants(fruitBottomModel))
                )
        );

        generator.createSimpleFlatItemModel(vine, "_middle");
    }

    private static java.util.List<Variant> rotatedVariants(ResourceLocation model) {
        return java.util.List.of(
                Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.UV_LOCK, true),
                Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90),
                Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180),
                Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)
        );
    }

    private static TextureMapping rocketLaunchPadPart(Block block, String suffix) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(block, suffix))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, suffix))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block));
    }

    private static TextureMapping candleCheeseWheel(Block candle, boolean lit) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_side"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_bottom"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_side"))
                .put(TextureSlot.CANDLE, TextureMapping.getBlockTexture(candle, lit ? "_lit" : ""));
    }

    private static TextureMapping color(ResourceLocation resourceLocation) {
        return new TextureMapping().put(GCTextureSlot.COLOR, resourceLocation);
    }

    /** Stairs and slabs reuse their full block's Blockbench textures; the full block's own model is never regenerated. */
    private void createJupiterVariant(BlockModelGenerators generator, Block block) {
        Block base = dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.VARIANT_BASES.get(block);
        String name = BuiltInRegistries.BLOCK.getKey(base).getPath();
        boolean layered = base == GCBlocks.PACKED_CLOUD;
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TOP, Constant.id("block/" + name + (layered ? "_top" : "")))
                .put(TextureSlot.SIDE, Constant.id("block/" + name + (layered ? "_side" : "")))
                .put(TextureSlot.BOTTOM, Constant.id("block/" + name + (layered ? "_bottom" : "")));
        if (block instanceof StairBlock) {
            var inner = ModelTemplates.STAIRS_INNER.create(block, textures, generator.modelOutput);
            var straight = ModelTemplates.STAIRS_STRAIGHT.create(block, textures, generator.modelOutput);
            var outer = ModelTemplates.STAIRS_OUTER.create(block, textures, generator.modelOutput);
            generator.blockStateOutput.accept(BlockModelGenerators.createStairs(block, inner, straight, outer));
            generator.delegateItemModel(block, straight);
        } else {
            var bottom = ModelTemplates.SLAB_BOTTOM.create(block, textures, generator.modelOutput);
            var top = ModelTemplates.SLAB_TOP.create(block, textures, generator.modelOutput);
            generator.blockStateOutput.accept(BlockModelGenerators.createSlab(block, bottom, top, ModelLocationUtils.getModelLocation(base)));
            generator.delegateItemModel(block, bottom);
        }
    }
}

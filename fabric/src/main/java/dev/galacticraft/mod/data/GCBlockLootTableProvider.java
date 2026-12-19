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

package dev.galacticraft.mod.data;

import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.mod.content.GCBlockRegistry.DecorationSet;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.decoration.FlagBlock;
import dev.galacticraft.mod.content.block.special.ParachestBlock;
import dev.galacticraft.mod.content.block.special.launchpad.AbstractLaunchPad;
import dev.galacticraft.mod.content.item.GCItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;

public class GCBlockLootTableProvider extends FabricBlockLootTableProvider {
    protected GCBlockLootTableProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generate() {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);

        this.dropSelf(GCBlocks.GLOWSTONE_TORCH);
        this.dropSelf(GCBlocks.UNLIT_TORCH);
        this.dropSelf(GCBlocks.UNLIT_SOUL_TORCH);

        this.dropSelf(GCBlocks.GLOWSTONE_LANTERN);
        this.dropSelf(GCBlocks.UNLIT_LANTERN);
        this.dropSelf(GCBlocks.UNLIT_SOUL_LANTERN);

        for (DecorationSet decorationSet : GCBlocks.BLOCKS.getDecorations()) {
            this.dropSelf(decorationSet.block());
            this.dropSelf(decorationSet.stairs());
            this.add(decorationSet.slab(), this::createSlabItemTable);
            this.dropSelf(decorationSet.wall());
            this.dropSelf(decorationSet.detailedBlock());
            this.dropSelf(decorationSet.detailedStairs());
            this.add(decorationSet.detailedSlab(), this::createSlabItemTable);
            this.dropSelf(decorationSet.detailedWall());
        }

        this.dropSelf(GCBlocks.VESICULAR_LUNAR_BASALT);
        this.dropSelf(GCBlocks.LUNAR_BREAKDOWN_RUBBLE);
        this.dropSelf(GCBlocks.LUNAR_SCATTERED_FRAGMENTS);
        this.dropSelf(GCBlocks.LUNAR_FALLEN_ROOF_SLAB);
        this.dropSelf(GCBlocks.LUNAR_FRACTURED_OUTCROP);
        this.dropSelf(GCBlocks.LUNAR_BASALT_WALL_SHELF);
        this.dropSelf(GCBlocks.LUNAR_CEILING_BREAKDOWN);
        this.dropSelf(GCBlocks.LUNAR_BASALT_BREAKDOWN_RUBBLE);
        this.dropSelf(GCBlocks.LUNAR_FROSTED_BREAKDOWN_RUBBLE);
        this.dropSelf(GCBlocks.ABANDONED_SURVEY_BEACON);
        this.dropSelf(GCBlocks.HELION_NODULES);
        this.dropSelf(GCBlocks.HELION_WALL_CRUST);
        this.dropSelf(GCBlocks.HELIUM_3_VENT);
        this.dropSelf(GCBlocks.BURROWER_EGG_CLUSTER);
        this.dropSelf(GCBlocks.LUNAR_BURROWER_EGG);
        this.dropSelf(GCBlocks.BURROWER_BROKEN_EGGSHELL);
        this.dropSelf(GCBlocks.BURROWER_EXCAVATED_TAILINGS);
        this.dropSelf(GCBlocks.BURROWER_DEN_SCRAPS);
        this.add(GCBlocks.ICE_BEARING_BRECCIA, this.createSilkTouchDispatchTable(GCBlocks.ICE_BEARING_BRECCIA, LootItem.lootTableItem(Blocks.ICE)));

        this.dropSelf(GCBlocks.MOON_TURF);
        this.dropSelf(GCBlocks.MOON_ROCKY_REGOLITH);
        this.dropSelf(GCBlocks.MOON_MARE_REGOLITH);
        this.dropSelf(GCBlocks.MOON_ANORTHOSITE);
        this.dropSelf(GCBlocks.MOON_IMPACT_BRECCIA);
        this.dropSelf(GCBlocks.MOON_DIRT);
        this.dropOther(GCBlocks.MOON_DIRT_PATH, GCBlocks.MOON_DIRT);
        this.dropSelf(GCBlocks.MOON_DUNGEON_BRICK);

        this.dropSelf(GCBlocks.MOON_SURFACE_ROCK);
        this.dropSelf(GCBlocks.MOON_SURFACE_ROCK_SLAB);
        this.dropSelf(GCBlocks.MOON_SURFACE_ROCK_STAIRS);
        this.dropSelf(GCBlocks.MOON_SURFACE_ROCK_WALL);

        this.add(GCBlocks.MOON_ROCK, this.createSingleItemTableWithSilkTouch(GCBlocks.MOON_ROCK, GCBlocks.COBBLED_MOON_ROCK));
        this.dropSelf(GCBlocks.MOON_ROCK_SLAB);
        this.dropSelf(GCBlocks.MOON_ROCK_STAIRS);
        this.dropSelf(GCBlocks.MOON_ROCK_WALL);

        this.dropSelf(GCBlocks.MOON_ROCK_BRICK);
        this.dropSelf(GCBlocks.MOON_ROCK_BRICK_SLAB);
        this.dropSelf(GCBlocks.MOON_ROCK_BRICK_STAIRS);
        this.dropSelf(GCBlocks.MOON_ROCK_BRICK_WALL);

        this.dropSelf(GCBlocks.CRACKED_MOON_ROCK_BRICK);
        this.dropSelf(GCBlocks.CRACKED_MOON_ROCK_BRICK_SLAB);
        this.dropSelf(GCBlocks.CRACKED_MOON_ROCK_BRICK_STAIRS);
        this.dropSelf(GCBlocks.CRACKED_MOON_ROCK_BRICK_WALL);

        this.dropSelf(GCBlocks.CHISELED_MOON_ROCK_BRICK);
        this.dropSelf(GCBlocks.MOON_ROCK_PILLAR);

        this.dropSelf(GCBlocks.POLISHED_MOON_ROCK);
        this.dropSelf(GCBlocks.POLISHED_MOON_ROCK_SLAB);
        this.dropSelf(GCBlocks.POLISHED_MOON_ROCK_STAIRS);
        this.dropSelf(GCBlocks.POLISHED_MOON_ROCK_WALL);

        this.dropSelf(GCBlocks.COBBLED_MOON_ROCK);
        this.dropSelf(GCBlocks.COBBLED_MOON_ROCK_SLAB);
        this.dropSelf(GCBlocks.COBBLED_MOON_ROCK_STAIRS);
        this.dropSelf(GCBlocks.COBBLED_MOON_ROCK_WALL);

        this.add(GCBlocks.LUNASLATE, this.createSingleItemTableWithSilkTouch(GCBlocks.LUNASLATE, GCBlocks.COBBLED_LUNASLATE));
        this.dropSelf(GCBlocks.LUNASLATE_SLAB);
        this.dropSelf(GCBlocks.LUNASLATE_STAIRS);
        this.dropSelf(GCBlocks.LUNASLATE_WALL);

        this.dropSelf(GCBlocks.COBBLED_LUNASLATE);
        this.dropSelf(GCBlocks.COBBLED_LUNASLATE_SLAB);
        this.dropSelf(GCBlocks.COBBLED_LUNASLATE_STAIRS);
        this.dropSelf(GCBlocks.COBBLED_LUNASLATE_WALL);

        this.dropSelf(GCBlocks.MOON_BASALT);
        this.dropSelf(GCBlocks.MOON_BASALT_SLAB);
        this.dropSelf(GCBlocks.MOON_BASALT_STAIRS);
        this.dropSelf(GCBlocks.MOON_BASALT_WALL);

        this.dropSelf(GCBlocks.MOON_BASALT_BRICK);
        this.dropSelf(GCBlocks.MOON_BASALT_BRICK_SLAB);
        this.dropSelf(GCBlocks.MOON_BASALT_BRICK_STAIRS);
        this.dropSelf(GCBlocks.MOON_BASALT_BRICK_WALL);

        this.dropSelf(GCBlocks.CRACKED_MOON_BASALT_BRICK);
        this.dropSelf(GCBlocks.CRACKED_MOON_BASALT_BRICK_SLAB);
        this.dropSelf(GCBlocks.CRACKED_MOON_BASALT_BRICK_STAIRS);
        this.dropSelf(GCBlocks.CRACKED_MOON_BASALT_BRICK_WALL);

        // MOON PLANTS

        this.dropSelf(GCBlocks.MOON_WEED);
        this.dropSelf(GCBlocks.MOON_SHRUBS);
        this.dropSelf(GCBlocks.MOON_MOSS);
        this.dropSelf(GCBlocks.MOON_TANGLE);

        this.dropSelf(GCBlocks.MARS_SURFACE_ROCK);
        this.dropSelf(GCBlocks.MARS_ROCKY_REGOLITH);
        this.dropSelf(GCBlocks.MARS_BASALTIC_SAND);
        this.dropSelf(GCBlocks.MARS_WEATHERED_BASALT);
        this.dropSelf(GCBlocks.MARS_SEDIMENTARY_ROCK);
        this.dropSelf(GCBlocks.MARS_SUB_SURFACE_ROCK);

        this.add(GCBlocks.MARS_STONE, this.createSingleItemTableWithSilkTouch(GCBlocks.MARS_STONE, GCBlocks.MARS_COBBLESTONE));
        this.dropSelf(GCBlocks.MARS_STONE_SLAB);
        this.dropSelf(GCBlocks.MARS_STONE_STAIRS);
        this.dropSelf(GCBlocks.MARS_STONE_WALL);

        this.dropSelf(GCBlocks.MARS_COBBLESTONE);
        this.dropSelf(GCBlocks.MARS_COBBLESTONE_SLAB);
        this.dropSelf(GCBlocks.MARS_COBBLESTONE_STAIRS);
        this.dropSelf(GCBlocks.MARS_COBBLESTONE_WALL);

        this.dropSelf(GCBlocks.ASTEROID_ROCK);
        this.dropSelf(GCBlocks.ASTEROID_ROCK_1);
        this.dropSelf(GCBlocks.ASTEROID_ROCK_2);
        this.dropSelf(GCBlocks.DENSE_ICE);
        this.dropSelf(GCBlocks.MARS_WATER_ICE);
        this.dropSelf(GCBlocks.MARS_LAYERED_ICE);
        this.dropSelf(GCBlocks.MARS_DRY_ICE);
        this.dropSelf(GCBlocks.MARS_FROZEN_BRINE);
        this.dropSelf(GCBlocks.MOON_ICY_REGOLITH);
        for (var block : dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.NAMES.keySet()) {
            if (block == dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.HYDROSULFIDE_CRYSTAL_CLUSTER) this.dropOther(block, dev.galacticraft.mod.content.item.jupiter.JupiterItems.HYDROSULFIDE_CRYSTAL);
            else if (block == dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.CHARGED_CONDENSATE_CLUSTER) this.dropOther(block, dev.galacticraft.mod.content.item.jupiter.JupiterItems.CHARGED_CONDENSATE);
            else if (block instanceof net.minecraft.world.level.block.SlabBlock) this.add(block, this::createSlabItemTable);
            else this.dropSelf(block);
        }
        this.dropSelf(GCBlocks.DENSE_CLOUD);
        this.dropSelf(GCBlocks.PACKED_CLOUD);
        this.dropSelf(GCBlocks.AMMONIA_FROST);

        this.dropSelf(GCBlocks.SOFT_VENUS_ROCK);
        this.dropSelf(GCBlocks.HARD_VENUS_ROCK);
        this.dropSelf(GCBlocks.SCORCHED_VENUS_ROCK);
        this.dropSelf(GCBlocks.VENUS_PLAINS_BASALT);
        this.dropSelf(GCBlocks.VENUS_TESSERA_ROCK);
        this.dropSelf(GCBlocks.VENUS_FLOW_BASALT);
        this.dropSelf(GCBlocks.VENUS_STONY_REGOLITH);
        this.add(GCBlocks.VOLCANIC_ROCK, this.createSilkTouchOnlyTable(GCBlocks.VOLCANIC_ROCK));
        this.dropSelf(GCBlocks.PUMICE);
        this.add(GCBlocks.VAPOR_SPOUT, this.createSingleItemTableWithSilkTouch(GCBlocks.VAPOR_SPOUT, GCBlocks.SOFT_VENUS_ROCK));
        // A fumarole can't be carried off: geothermal power has to be built where the volcano put it.
        this.add(GCBlocks.FUMAROLE, this.createSingleItemTable(GCBlocks.FRESH_VOLCANIC_ROCK));
        this.add(GCBlocks.HOT_LAVA_ROCK, this.createSingleItemTable(GCBlocks.FRESH_VOLCANIC_ROCK));
        this.add(GCBlocks.FRESH_VOLCANIC_ROCK, LootTable.lootTable()
                .withPool(this.applyExplosionCondition(GCBlocks.FRESH_VOLCANIC_ROCK, LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(GCBlocks.FRESH_VOLCANIC_ROCK))))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).when(this.doesNotHaveSilkTouch())
                        .when(LootItemRandomChanceCondition.randomChance(0.08F))
                        .add(LootItem.lootTableItem(GCItems.VOLCANIC_GLASS_SHARD))));
        this.add(GCBlocks.VOLCANIC_GLASS, this.createSilkTouchDispatchTable(GCBlocks.VOLCANIC_GLASS,
                this.applyExplosionDecay(GCBlocks.VOLCANIC_GLASS, LootItem.lootTableItem(GCItems.VOLCANIC_GLASS_SHARD)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))));
        this.add(GCBlocks.LAVA_BOMB_CORE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).when(this.hasSilkTouch())
                        .add(LootItem.lootTableItem(GCBlocks.LAVA_BOMB_CORE)))
                .withPool(bombPool(GCItems.VOLCANIC_GLASS_SHARD, 0.6F, 1, 3))
                .withPool(bombPool(GCItems.RAW_LEAD, 0.5F, 1, 2))
                .withPool(bombPool(GCItems.SOLAR_DUST, 0.3F, 1, 2))
                .withPool(bombPool(Items.DIAMOND, 0.03F, 1, 1)));

        this.dropSelf(GCBlocks.MERCURY_SURFACE_ROCK);
        this.dropSelf(GCBlocks.MERCURY_ROCKY_REGOLITH);
        this.dropSelf(GCBlocks.MERCURY_PLAINS_ROCK);
        this.dropSelf(GCBlocks.MERCURY_IMPACT_BRECCIA);
        this.dropSelf(GCBlocks.MERCURY_DARK_REGOLITH);
        this.dropSelf(GCBlocks.MERCURY_SUB_SURFACE_ROCK);
        this.dropSelf(GCBlocks.MERCURY_STONE);
        this.dropSelf(GCBlocks.MERCURY_SCARP_ROCK);
        this.add(GCBlocks.MERCURY_CRYSTAL_CLUSTER, this.createSilkTouchDispatchTable(GCBlocks.MERCURY_CRYSTAL_CLUSTER,
                this.applyExplosionDecay(GCBlocks.MERCURY_CRYSTAL_CLUSTER, LootItem.lootTableItem(GCItems.MERCURY_CRYSTAL_SHARD)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        this.add(GCBlocks.HOLLOW_DEPOSIT, this.createSilkTouchDispatchTable(GCBlocks.HOLLOW_DEPOSIT,
                this.applyExplosionDecay(GCBlocks.HOLLOW_DEPOSIT, LootItem.lootTableItem(GCItems.HOLLOW_SALTS)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        this.dropSelf(GCBlocks.POLAR_ICE);
        this.dropSelf(GCBlocks.HEAT_SINK);
        this.dropSelf(GCBlocks.SURGE_ARRESTOR);
        this.dropSelf(GCBlocks.TELESCOPE);
        this.dropSelf(GCBlocks.RED_SLIMELING_EGG);
        this.dropSelf(GCBlocks.BLUE_SLIMELING_EGG);
        this.dropSelf(GCBlocks.YELLOW_SLIMELING_EGG);
        this.add(GCBlocks.CREEPER_EGG, LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(GCBlocks.CREEPER_EGG))
                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(GCItems.STICKY_DESH_PICKAXE)))));
        this.dropSelf(GCBlocks.CALORIS_VAULT_BRICKS);
        this.dropSelf(GCBlocks.CHISELED_CALORIS_VAULT_BRICKS);
        this.dropSelf(GCBlocks.CALORIS_VAULT_LAMP);

        this.dropSelf(GCBlocks.WALKWAY);
        this.dropSelf(GCBlocks.FLUID_PIPE_WALKWAY);
        this.dropSelf(GCBlocks.WIRE_WALKWAY);
        this.dropSelf(GCBlocks.HEAVY_WIRE_WALKWAY);
        this.dropSelf(GCBlocks.TIN_LADDER);
        this.dropSelf(GCBlocks.IRON_GRATING);
        this.dropSelf(GCBlocks.METEORIC_IRON_DOOR);

        this.add(GCBlocks.CANNED_FOOD, LootTable.lootTable());

        // Only drop from the bottom section of a flag, and copy a few components (same ones that banner loot tables copy)
        for (Block flag : GCBlocks.FLAGS.colorMap().values()) {
            this.add(
                flag,
                LootTable.lootTable().withPool(
                    this.applyExplosionCondition(
                        flag,
                        LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(LootItem.lootTableItem(flag)
                                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(flag)
                                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FlagBlock.SECTION, FlagBlock.Section.BOTTOM)))
                                    .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                            .include(DataComponents.CUSTOM_NAME)
                                            .include(DataComponents.ITEM_NAME)
                                            .include(DataComponents.HIDE_ADDITIONAL_TOOLTIP)
                                            .include(DataComponents.BANNER_PATTERNS)
                                            .include(GCDataComponents.FLAG_DESIGN)
                                            .include(GCDataComponents.TEAM_FLAG)))
                    )
                )
            );
        }

        GCBlocks.COLORED_ALUMINUM_WIRES.values().forEach(this::dropSelf);
        GCBlocks.COLORED_HEAVY_ALUMINUM_WIRES.values().forEach(this::dropSelf);
        this.dropSelf(GCBlocks.SEALABLE_ALUMINUM_WIRE);
        this.dropSelf(GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE);

        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) {
            this.dropSelf(pipe);
        }

        for (Block pipe : GCBlocks.SEALABLE_GLASS_FLUID_PIPES.values()) {
            this.dropSelf(pipe);
        }

        this.dropSelf(GCBlocks.VACUUM_GLASS);
        this.dropSelf(GCBlocks.CLEAR_VACUUM_GLASS);
        this.dropSelf(GCBlocks.STRONG_VACUUM_GLASS);

        // MOON GLASSES

        this.dropSelf(GCBlocks.OLIVINE_GLASS);
        this.dropSelf(GCBlocks.OLIVINE_GLASS_PANE);
        this.dropSelf(GCBlocks.MOON_GLASS);
        this.dropSelf(GCBlocks.MOON_GLASS_PANE);

        // --ORES-- (alphabetical)
        //ALUMINUM
        this.add(GCBlocks.ALUMINUM_ORE, this.createOreDrop(GCBlocks.ALUMINUM_ORE, GCItems.RAW_ALUMINUM));
        this.add(GCBlocks.DEEPSLATE_ALUMINUM_ORE, this.createOreDrop(GCBlocks.DEEPSLATE_ALUMINUM_ORE, GCItems.RAW_ALUMINUM));
        this.add(GCBlocks.ASTEROID_ALUMINUM_ORE, this.createOreDrop(GCBlocks.ASTEROID_ALUMINUM_ORE, GCItems.RAW_ALUMINUM));
        this.add(GCBlocks.VENUS_ALUMINUM_ORE, this.createOreDrop(GCBlocks.VENUS_ALUMINUM_ORE, GCItems.RAW_ALUMINUM));
        //CHEESE
        this.add(GCBlocks.MOON_CHEESE_ORE, this.createOreDrop(GCBlocks.MOON_CHEESE_ORE, GCItems.MOON_CHEESE_CURD, 2.0F, 6.0F));
        //COPPER
        this.add(GCBlocks.MOON_COPPER_ORE, this.createCopperOreDrops(GCBlocks.MOON_COPPER_ORE));
        this.add(GCBlocks.LUNASLATE_COPPER_ORE, this.createCopperOreDrops(GCBlocks.LUNASLATE_COPPER_ORE));
        this.add(GCBlocks.MARS_COPPER_ORE, this.createCopperOreDrops(GCBlocks.MARS_COPPER_ORE));
        this.add(GCBlocks.VENUS_COPPER_ORE, this.createCopperOreDrops(GCBlocks.VENUS_COPPER_ORE));
        //DESH
        this.add(GCBlocks.DESH_ORE, this.createOreDrop(GCBlocks.DESH_ORE, GCItems.RAW_DESH));
        //GALENA
        this.add(GCBlocks.GALENA_ORE, this.createOreDrop(GCBlocks.GALENA_ORE, GCItems.RAW_LEAD));
        //ILMENITE
        this.add(GCBlocks.ILMENITE_ORE, this.createOreDrop(GCBlocks.ILMENITE_ORE, GCItems.RAW_TITANIUM));
        //IRON
        this.add(GCBlocks.MARS_IRON_ORE, this.createOreDrop(GCBlocks.MARS_IRON_ORE, Items.RAW_IRON));
        this.add(GCBlocks.ASTEROID_IRON_ORE, this.createOreDrop(GCBlocks.ASTEROID_IRON_ORE, Items.RAW_IRON));
        //SAPPHIRE
        this.add(GCBlocks.LUNAR_SAPPHIRE_ORE, this.createOreDrop(GCBlocks.LUNAR_SAPPHIRE_ORE, GCItems.LUNAR_SAPPHIRE));
        //SILICON
        this.add(GCBlocks.SILICON_ORE, this.createOreDrop(GCBlocks.SILICON_ORE, GCItems.SILICON, 4.0F, 6.0F));
        this.add(GCBlocks.DEEPSLATE_SILICON_ORE, this.createOreDrop(GCBlocks.DEEPSLATE_SILICON_ORE, GCItems.SILICON, 4.0F, 6.0F));
        this.add(GCBlocks.ASTEROID_SILICON_ORE, this.createOreDrop(GCBlocks.ASTEROID_SILICON_ORE, GCItems.SILICON, 4.0F, 6.0F));
        //SOLAR
        this.add(GCBlocks.SOLAR_ORE, this.createOreDrop(GCBlocks.SOLAR_ORE, GCItems.SOLAR_DUST));
        //TIN
        this.add(GCBlocks.TIN_ORE, this.createOreDrop(GCBlocks.TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));
        this.add(GCBlocks.DEEPSLATE_TIN_ORE, this.createOreDrop(GCBlocks.DEEPSLATE_TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));
        this.add(GCBlocks.MOON_TIN_ORE, this.createOreDrop(GCBlocks.MOON_TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));
        this.add(GCBlocks.LUNASLATE_TIN_ORE, this.createOreDrop(GCBlocks.LUNASLATE_TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));
        this.add(GCBlocks.MARS_TIN_ORE, this.createOreDrop(GCBlocks.MARS_TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));
        this.add(GCBlocks.VENUS_TIN_ORE, this.createOreDrop(GCBlocks.VENUS_TIN_ORE, GCItems.RAW_TIN, 2.0F, 5.0F));

        this.add(GCBlocks.OLIVINE_CLUSTER, this.createCrystalClusterDrop(GCBlocks.OLIVINE_CLUSTER, GCItems.OLIVINE_SHARD));
        this.add(GCBlocks.OLIVINE_BASALT, this.createOreDrop(GCBlocks.OLIVINE_BASALT, GCItems.OLIVINE_SHARD, 1.0F, 2.0F));
        this.add(GCBlocks.RICH_OLIVINE_BASALT, this.createOreDrop(GCBlocks.RICH_OLIVINE_BASALT, GCItems.OLIVINE_SHARD, 3.0F, 4.0F));

        this.add(GCBlocks.FALLEN_METEOR, this.createOreDrop(GCBlocks.FALLEN_METEOR, GCItems.RAW_METEORIC_IRON, 1.0f, 2.0f));

        this.dropSelf(GCBlocks.SILICON_BLOCK);
        this.dropSelf(GCBlocks.METEORIC_IRON_BLOCK);
        this.dropSelf(GCBlocks.DESH_BLOCK);
        this.dropSelf(GCBlocks.ALUMINUM_BLOCK);
        this.dropSelf(GCBlocks.TIN_BLOCK);
        this.dropSelf(GCBlocks.TITANIUM_BLOCK);
        this.dropSelf(GCBlocks.LEAD_BLOCK);
        this.dropSelf(GCBlocks.LUNAR_SAPPHIRE_BLOCK);
        this.dropSelf(GCBlocks.OLIVINE_BLOCK);
        this.dropSelf(GCBlocks.BUDDING_OLIVINE);
        this.dropSelf(GCBlocks.RAW_METEORIC_IRON_BLOCK);
        this.dropSelf(GCBlocks.RAW_DESH_BLOCK);
        this.dropSelf(GCBlocks.RAW_ALUMINUM_BLOCK);
        this.dropSelf(GCBlocks.RAW_TIN_BLOCK);
        this.dropSelf(GCBlocks.RAW_TITANIUM_BLOCK);
        this.dropSelf(GCBlocks.RAW_LEAD_BLOCK);

        this.dropSelf(GCBlocks.MOON_CHEESE_BLOCK);
        this.dropSelf(GCBlocks.MOON_CHEESE_LOG);
        this.dropSelf(GCBlocks.MOON_CHEESE_LEAVES);

        this.add(GCBlocks.MOON_CHEESE_WHEEL, noDrop());
        this.add(GCBlocks.CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.CANDLE));
        this.add(GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.WHITE_CANDLE));
        this.add(GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.ORANGE_CANDLE));
        this.add(GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.MAGENTA_CANDLE));
        this.add(GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.LIGHT_BLUE_CANDLE));
        this.add(GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.YELLOW_CANDLE));
        this.add(GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.LIME_CANDLE));
        this.add(GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.PINK_CANDLE));
        this.add(GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.GRAY_CANDLE));
        this.add(GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.LIGHT_GRAY_CANDLE));
        this.add(GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.CYAN_CANDLE));
        this.add(GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.PURPLE_CANDLE));
        this.add(GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.BLUE_CANDLE));
        this.add(GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.BROWN_CANDLE));
        this.add(GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.GREEN_CANDLE));
        this.add(GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.RED_CANDLE));
        this.add(GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL, createCandleCakeDrops(Blocks.BLACK_CANDLE));

        this.dropSelf(GCBlocks.LUNAR_CARTOGRAPHY_TABLE);

        this.add(GCBlocks.CAVERNOUS_VINES, BlockLootSubProvider::createShearsOnlyDrop);
        this.add(GCBlocks.BOSS_SPAWNER, noDrop());

        this.add(GCBlocks.FUELING_PAD, this::createLaunchPadTable);
        this.add(GCBlocks.ROCKET_LAUNCH_PAD, this::createLaunchPadTable);
        this.dropSelf(GCBlocks.AIR_LOCK_CONTROLLER);
        this.dropSelf(GCBlocks.AIR_LOCK_FRAME);
        this.dropSelf(GCBlocks.CRYOGENIC_CHAMBER);
        this.dropSelf(GCBlocks.CIRCUIT_FABRICATOR);
        this.dropSelf(GCBlocks.COMPRESSOR);
        this.dropSelf(GCBlocks.ELECTRIC_COMPRESSOR);
        this.dropSelf(GCBlocks.COAL_GENERATOR);
        this.dropSelf(GCBlocks.SHORT_RANGE_TELEPAD);
        this.add(GCBlocks.TELEPAD_FRAME, net.minecraft.world.level.storage.loot.LootTable.lootTable());
        this.dropSelf(GCBlocks.GEOTHERMAL_GENERATOR);
        this.dropSelf(GCBlocks.BASIC_SOLAR_PANEL);
        this.dropSelf(GCBlocks.ADVANCED_SOLAR_PANEL);
        this.dropSelf(GCBlocks.ENERGY_STORAGE_MODULE);
        this.dropSelf(GCBlocks.ENERGY_STORAGE_CLUSTER);
        this.dropSelf(GCBlocks.OXYGEN_DETECTOR);
        this.dropSelf(GCBlocks.ELECTRIC_FURNACE);
        this.dropSelf(GCBlocks.ELECTRIC_ARC_FURNACE);
        this.dropSelf(GCBlocks.REFINERY);
        this.dropSelf(GCBlocks.GAS_LIQUEFIER);
        this.dropSelf(GCBlocks.METHANE_SYNTHESIZER);
        this.dropSelf(GCBlocks.WATER_ELECTROLYZER);
        this.dropSelf(GCBlocks.WATER_PUMP);
        this.dropSelf(GCBlocks.MOISTURE_CONDENSER);
        this.dropSelf(GCBlocks.OXYGEN_COLLECTOR);
        this.dropSelf(GCBlocks.OXYGEN_SEALER);
        this.dropSelf(GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR);
        this.dropSelf(GCBlocks.TERRAFORMER);
        this.dropSelf(GCBlocks.OXYGEN_COMPRESSOR);
        this.dropSelf(GCBlocks.OXYGEN_STORAGE_MODULE);
        this.dropSelf(GCBlocks.FUEL_LOADER);
        this.dropSelf(GCBlocks.CARGO_LOADER);
        this.dropSelf(GCBlocks.LAUNCH_CONTROLLER);
        this.dropSelf(GCBlocks.CARGO_UNLOADER);
        this.dropSelf(GCBlocks.ASTRO_MINER_BASE);
        this.dropSelf(GCBlocks.RADAR);
        this.dropSelf(GCBlocks.CANNON);
        this.dropSelf(GCBlocks.FOOD_CANNER);
        this.dropSelf(GCBlocks.FLUID_TANK);
        this.dropSelf(GCBlocks.PAINTER);
        this.dropSelf(GCBlocks.DECONSTRUCTOR);

        this.dropSelf(GCBlocks.PLAYER_TRANSPORT_TUBE);
        this.dropSelf(GCBlocks.ROCKET_WORKBENCH);

        this.add(GCBlocks.AIR_LOCK_SEAL, noDrop());

        this.add(GCBlocks.PARACHEST, createParachestDrop(GCBlocks.PARACHEST));
    }

    private LootTable.Builder createLaunchPadTable(Block block) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(block)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(AbstractLaunchPad.PART, AbstractLaunchPad.Part.NONE))))))
                .withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(9.0F))
                        .add(LootItem.lootTableItem(block)
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(AbstractLaunchPad.PART, AbstractLaunchPad.Part.CENTER))))));
    }

    public LootTable.Builder createOreDrop(Block block, Item item, float min, float max) {
        return createSilkTouchDispatchTable(
                block,
                this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                                .apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                )
        );
    }

    public LootTable.Builder createCrystalClusterDrop(Block block, Item item) {
        return createSilkTouchDispatchTable(
                block,
                (LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                        .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.CLUSTER_MAX_HARVESTABLES)))
                )
                        .otherwise(
                                this.applyExplosionDecay(block, LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))
                        )
        );
    }

    private LootTable.Builder createParachestDrop(Block block) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
        for (DyeColor color : DyeColor.values()) {
            pool.add(LootItem.lootTableItem(block)
                    .apply(SetComponentsFunction.setComponent(DataComponents.BASE_COLOR, color))
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(ParachestBlock.COLOR, color)
            )));
        }
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, pool));
    }

    private LootPool.Builder bombPool(net.minecraft.world.level.ItemLike item, float chance, int min, int max) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .when(this.doesNotHaveSilkTouch())
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(this.applyExplosionDecay(item, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))));
    }
}

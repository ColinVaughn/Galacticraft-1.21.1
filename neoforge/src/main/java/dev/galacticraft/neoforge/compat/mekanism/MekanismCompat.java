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

package dev.galacticraft.neoforge.compat.mekanism;

import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.item.GCItems;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.Map;

public final class MekanismCompat {
    private static final ResourceLocation CHEMICAL_HANDLER = ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler");
    // Creating a capability by name returns Mekanism's own instance, so its internal classes are not needed.
    static final BlockCapability<IChemicalHandler, Direction> CHEMICAL_BLOCK = BlockCapability.createSided(CHEMICAL_HANDLER, IChemicalHandler.class);
    static final ItemCapability<IChemicalHandler, Void> CHEMICAL_ITEM = ItemCapability.createVoid(CHEMICAL_HANDLER, IChemicalHandler.class);

    /** Both sides use millibuckets. */
    static final Map<Fluid, ResourceLocation> GASES = Map.of(
            Gases.OXYGEN, ResourceLocation.fromNamespaceAndPath("mekanism", "oxygen"),
            Gases.HYDROGEN, ResourceLocation.fromNamespaceAndPath("mekanism", "hydrogen"),
            Gases.WATER_VAPOR, ResourceLocation.fromNamespaceAndPath("mekanism", "steam"));

    private MekanismCompat() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var entry : BuiltInRegistries.BLOCK_ENTITY_TYPE.entrySet()) {
            if (!entry.getKey().location().getNamespace().equals(Constant.MOD_ID)) continue;
            register(event, entry.getValue());
        }
        event.registerItem(CHEMICAL_ITEM, (stack, context) -> {
            var fluids = stack.getCapability(Capabilities.FluidHandler.ITEM);
            return fluids == null ? null : new ChemicalFluidAdapter(fluids);
        }, GCItems.SMALL_OXYGEN_TANK, GCItems.MEDIUM_OXYGEN_TANK, GCItems.LARGE_OXYGEN_TANK, GCItems.FLUID_CANISTER);
    }

    private static <T extends BlockEntity> void register(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(CHEMICAL_BLOCK, type, (blockEntity, side) -> {
            var level = blockEntity.getLevel();
            if (level == null) return null;
            var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, blockEntity.getBlockPos(),
                    blockEntity.getBlockState(), blockEntity, side);
            return fluids == null ? null : new ChemicalFluidAdapter(fluids);
        });
    }
}

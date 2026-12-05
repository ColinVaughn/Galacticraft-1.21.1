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

package dev.galacticraft.test.compat;

import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.content.item.OxygenTankItem;
import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

final class MekanismCheck {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler");
    private static final BlockCapability<IChemicalHandler, Direction> BLOCK = BlockCapability.createSided(ID, IChemicalHandler.class);
    private static final ItemCapability<IChemicalHandler, Void> ITEM = ItemCapability.createVoid(ID, IChemicalHandler.class);

    static void check(MinecraftServer server) {
        var level = server.overworld();
        var oxygen = MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.fromNamespaceAndPath("mekanism", "oxygen"));
        var chlorine = MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.fromNamespaceAndPath("mekanism", "chlorine"));
        require(oxygen != MekanismAPI.EMPTY_CHEMICAL, "mekanism:oxygen is not registered");

        BlockPos sealerPos = new BlockPos(0, 120, 0);
        level.setBlock(sealerPos, GCBlocks.OXYGEN_SEALER.defaultBlockState(), Block.UPDATE_ALL);
        IChemicalHandler sealer = level.getCapability(BLOCK, sealerPos, null);
        IFluidHandler sealerFluids = level.getCapability(Capabilities.FluidHandler.BLOCK, sealerPos, null);
        require(sealer != null, "Oxygen sealer has no Mekanism chemical handler");
        if (sealer != null) {
            ChemicalStack left = sealer.insertChemical(new ChemicalStack(oxygen, 500), Action.EXECUTE);
            long stored = sealerFluids.getFluidInTank(0).getAmount();
            LOGGER.info("Sealer: inserted 500 mB Mekanism oxygen, {} left over, sealer tank now holds {} mB of {}",
                    left.getAmount(), stored, sealerFluids.getFluidInTank(0).getFluid());
            require(left.isEmpty() && stored == 500 && sealerFluids.getFluidInTank(0).getFluid() == Gases.OXYGEN,
                    "Sealer did not store the oxygen as Galacticraft oxygen");
            require(sealer.getChemicalInTank(0).is(oxygen) && sealer.getChemicalInTank(0).getAmount() == 500,
                    "Sealer tank does not read back as Mekanism oxygen");
            ChemicalStack refused = sealer.insertChemical(new ChemicalStack(chlorine, 100), Action.EXECUTE);
            require(refused.getAmount() == 100 && sealerFluids.getFluidInTank(0).getAmount() == 500,
                    "Sealer accepted chlorine");
            sealer.insertChemical(new ChemicalStack(oxygen, 100), Action.SIMULATE);
            require(sealerFluids.getFluidInTank(0).getAmount() == 500, "Simulated insert changed the sealer");
        }

        BlockPos modulePos = new BlockPos(2, 120, 0);
        level.setBlock(modulePos, GCBlocks.OXYGEN_STORAGE_MODULE.defaultBlockState(), Block.UPDATE_ALL);
        IFluidHandler moduleFluids = level.getCapability(Capabilities.FluidHandler.BLOCK, modulePos, null);
        IChemicalHandler module = level.getCapability(BLOCK, modulePos, null);
        require(moduleFluids != null && module != null, "Oxygen storage module has no handlers");
        if (moduleFluids != null && module != null) {
            int filled = moduleFluids.fill(new FluidStack(Gases.OXYGEN, 1000), IFluidHandler.FluidAction.EXECUTE);
            ChemicalStack pulled = module.extractChemical(300, Action.EXECUTE);
            LOGGER.info("Storage module: filled {} mB GC oxygen, Mekanism pulled {} mB of {}, {} mB remain",
                    filled, pulled.getAmount(), pulled.getChemicalHolder().getRegisteredName(), moduleFluids.getFluidInTank(0).getAmount());
            require(filled == 1000 && pulled.is(oxygen) && pulled.getAmount() == 300
                    && moduleFluids.getFluidInTank(0).getAmount() == 700, "Mekanism could not extract oxygen");
        }

        var tank = OxygenTankItem.getFullTank(GCItems.SMALL_OXYGEN_TANK);
        IChemicalHandler tankChemicals = tank.getCapability(ITEM);
        require(tankChemicals != null, "Oxygen tank item has no chemical handler");
        if (tankChemicals != null) {
            ChemicalStack inside = tankChemicals.getChemicalInTank(0);
            ChemicalStack drained = tankChemicals.extractChemical(100, Action.EXECUTE);
            LOGGER.info("Tank item: holds {} mB of {}, drained {} mB, now {} mB", inside.getAmount(),
                    inside.getChemicalHolder().getRegisteredName(), drained.getAmount(), tankChemicals.getChemicalInTank(0).getAmount());
            require(inside.is(oxygen) && inside.getAmount() > 0 && drained.getAmount() == 100
                    && tankChemicals.getChemicalInTank(0).getAmount() == inside.getAmount() - 100, "Tank item chemical view is wrong");
        }
    }
}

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

import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.Map;

final class ChemicalFluidAdapter implements IChemicalHandler {
    private final IFluidHandler fluids;

    ChemicalFluidAdapter(IFluidHandler fluids) {
        this.fluids = fluids;
    }

    private static ChemicalStack toChemical(FluidStack fluid) {
        if (fluid.isEmpty()) return ChemicalStack.EMPTY;
        ResourceLocation id = MekanismCompat.GASES.get(fluid.getFluid());
        if (id == null) return ChemicalStack.EMPTY;
        Chemical chemical = MekanismAPI.CHEMICAL_REGISTRY.get(id);
        return chemical == MekanismAPI.EMPTY_CHEMICAL ? ChemicalStack.EMPTY : new ChemicalStack(chemical, fluid.getAmount());
    }

    private static FluidStack toFluid(ChemicalStack chemical, long amount) {
        if (chemical.isEmpty() || amount <= 0) return FluidStack.EMPTY;
        ResourceLocation id = chemical.getChemicalHolder().unwrapKey().map(key -> key.location()).orElse(null);
        for (Map.Entry<Fluid, ResourceLocation> entry : MekanismCompat.GASES.entrySet()) {
            if (entry.getValue().equals(id)) return new FluidStack(entry.getKey(), (int) Math.min(amount, Integer.MAX_VALUE));
        }
        return FluidStack.EMPTY;
    }

    @Override
    public int getChemicalTanks() {
        return this.fluids.getTanks();
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        return toChemical(this.fluids.getFluidInTank(tank));
    }

    @Override
    public void setChemicalInTank(int tank, ChemicalStack stack) {
        // Galacticraft storages only change through fill and drain.
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        return this.fluids.getTankCapacity(tank);
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        FluidStack fluid = toFluid(stack, 1);
        return !fluid.isEmpty() && this.fluids.isFluidValid(tank, fluid);
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        FluidStack fluid = toFluid(stack, stack.getAmount());
        if (fluid.isEmpty() || !this.fluids.isFluidValid(tank, fluid)) return stack;
        int filled = this.fluids.fill(fluid, action.toFluidAction());
        return filled <= 0 ? stack : stack.copyWithAmount(stack.getAmount() - filled);
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        FluidStack stored = this.fluids.getFluidInTank(tank);
        ChemicalStack chemical = toChemical(stored);
        if (chemical.isEmpty() || amount <= 0) return ChemicalStack.EMPTY;
        FluidStack drained = this.fluids.drain(stored.copyWithAmount((int) Math.min(amount, Integer.MAX_VALUE)), action.toFluidAction());
        return drained.isEmpty() ? ChemicalStack.EMPTY : chemical.copyWithAmount(drained.getAmount());
    }
}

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

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.fluid.BacterialSludgeFluid;
import dev.galacticraft.mod.content.fluid.CrudeOilFluid;
import dev.galacticraft.mod.content.fluid.FuelFluid;
import dev.galacticraft.mod.content.fluid.Helium3Fluid;
import dev.galacticraft.mod.content.fluid.OxygenFluid;
import dev.galacticraft.mod.content.fluid.SulfuricAcidFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

/** NeoForge fluid registry facade; fluid attributes are supplied by native FluidTypes. */
public final class GCFluids {
    public static final FlowingFluid HELIUM_3 = new Helium3Fluid.Still();
    public static final FlowingFluid FLOWING_HELIUM_3 = new Helium3Fluid.Flowing();
    public static final FlowingFluid CRUDE_OIL = new CrudeOilFluid.Still();
    public static final FlowingFluid FLOWING_CRUDE_OIL = new CrudeOilFluid.Flowing();
    public static final FlowingFluid FUEL = new FuelFluid.Still();
    public static final FlowingFluid FLOWING_FUEL = new FuelFluid.Flowing();
    public static final FlowingFluid SULFURIC_ACID = new SulfuricAcidFluid.Still();
    public static final FlowingFluid FLOWING_SULFURIC_ACID = new SulfuricAcidFluid.Flowing();
    public static final FlowingFluid BACTERIAL_SLUDGE = new BacterialSludgeFluid.Still();
    public static final FlowingFluid FLOWING_BACTERIAL_SLUDGE = new BacterialSludgeFluid.Flowing();
    public static final Fluid LIQUID_OXYGEN = new OxygenFluid();
    public static final Fluid LIQUID_NITROGEN = new OxygenFluid();
    public static final Fluid LIQUID_ARGON = new OxygenFluid();
    public static final Fluid ARGON = dev.galacticraft.api.gas.Gases.ARGON;
    public static final Fluid ATMOSPHERIC_GASES = dev.galacticraft.api.gas.GasFluid.create(net.minecraft.network.chat.Component.translatable("fluid.galacticraft.atmospheric_gases"), Constant.id("gas/nitrogen"), "Air");

    private GCFluids() {
    }

    public static void register() {
        register(Constant.Fluid.HELIUM_3_STILL, HELIUM_3);
        register(Constant.Fluid.HELIUM_3_FLOWING, FLOWING_HELIUM_3);
        register(Constant.Fluid.CRUDE_OIL_STILL, CRUDE_OIL);
        register(Constant.Fluid.CRUDE_OIL_FLOWING, FLOWING_CRUDE_OIL);
        register(Constant.Fluid.FUEL_STILL, FUEL);
        register(Constant.Fluid.FUEL_FLOWING, FLOWING_FUEL);
        register(Constant.Fluid.SULFURIC_ACID_STILL, SULFURIC_ACID);
        register(Constant.Fluid.SULFURIC_ACID_FLOWING, FLOWING_SULFURIC_ACID);
        register(Constant.Fluid.BACTERIAL_SLUDGE_STILL, BACTERIAL_SLUDGE);
        register(Constant.Fluid.BACTERIAL_SLUDGE_FLOWING, FLOWING_BACTERIAL_SLUDGE);
        register(Constant.Fluid.LIQUID_OXYGEN, LIQUID_OXYGEN);
        register("liquid_nitrogen", LIQUID_NITROGEN);
        register("liquid_argon", LIQUID_ARGON);
        register("atmospheric_gases", ATMOSPHERIC_GASES);
    }

    public static void registerFluidVariantAttributes() {
        // NeoForge FluidTypes are registered by GCNeoForgeFluidTypes.
    }

    private static void register(String id, Fluid fluid) {
        Registry.register(BuiltInRegistries.FLUID, Constant.id(id), fluid);
    }
}

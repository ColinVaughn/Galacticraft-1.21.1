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

package dev.galacticraft.neoforge.compat.coldsweat;

import com.momosoftworks.coldsweat.api.event.core.init.GatherDefaultTempModifiersEvent;
import com.momosoftworks.coldsweat.api.event.core.registry.TempModifierRegisterEvent;
import com.momosoftworks.coldsweat.api.temperature.modifier.TempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.api.util.placement.Matcher;
import com.momosoftworks.coldsweat.api.util.placement.Placement;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.world.atmosphere.PlanetTemperature;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;

import java.util.OptionalInt;
import java.util.function.Function;

public final class ColdSweatCompat {
    public static final ResourceLocation PLANET = Constant.id("planet_temperature");

    private ColdSweatCompat() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((TempModifierRegisterEvent event) -> event.register(PLANET, PlanetTempModifier::new));
        NeoForge.EVENT_BUS.addListener((GatherDefaultTempModifiersEvent event) -> {
            if (event.getTrait() == Temperature.Trait.WORLD) {
                event.addModifier(new PlanetTempModifier().tickRate(20), Matcher.SAME_CLASS, Placement.LAST);
            }
        });
    }

    public static OptionalInt worldTemperatureCelsius(LivingEntity entity) {
        OptionalInt ambient = PlanetTemperature.ambientCelsius(entity);
        if (ambient.isEmpty()) return ambient;
        float padding = PlanetTemperature.paddingFraction(entity);
        return OptionalInt.of(Math.round(ambient.getAsInt() + (PlanetTemperature.HABITAT - ambient.getAsInt()) * padding));
    }

    public static class PlanetTempModifier extends TempModifier {
        @Override
        protected Function<Double, Double> calculate(LivingEntity entity, Temperature.Trait trait) {
            OptionalInt celsius = worldTemperatureCelsius(entity);
            if (celsius.isEmpty()) return temperature -> temperature;
            double planet = Temperature.convert(celsius.getAsInt(), Temperature.Units.C, Temperature.Units.MC, true);
            return temperature -> planet;
        }
    }
}

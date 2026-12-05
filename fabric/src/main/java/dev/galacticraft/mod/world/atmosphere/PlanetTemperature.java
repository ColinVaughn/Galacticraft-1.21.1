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

package dev.galacticraft.mod.world.atmosphere;

import dev.galacticraft.api.accessor.LevelBodyAccessor;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.api.universe.celestialbody.CelestialBodyTags;
import dev.galacticraft.api.universe.celestialbody.SurfaceEnvironment;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.dimension.mercury.MercurySun;
import dev.galacticraft.mod.world.dimension.jupiter.JupiterEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.OptionalInt;

public final class PlanetTemperature {
    /** In °C; unpadded bodies take damage at or past these. */
    public static final int COLD_THRESHOLD = -30;
    public static final int HEAT_THRESHOLD = 60;
    public static final int HABITAT = 20;

    private PlanetTemperature() {}

    public static OptionalInt ambientCelsius(LivingEntity entity) {
        Level level = entity.level();
        if (level.dimension() == Level.OVERWORLD) return OptionalInt.empty();
        Holder<CelestialBody<?, ?>> body = ((LevelBodyAccessor) level).galacticraft$getCelestialBody();
        if (body == null) return OptionalInt.empty();
        BlockPos eyes = BlockPos.containing(entity.getEyePosition());
        if (!level.getDefaultBreathable() && level.isBreathable(eyes)) return OptionalInt.of(HABITAT);
        if (MercurySun.isMercury(level)) return OptionalInt.of(MercurySun.celsiusAt(level, eyes));
        return OptionalInt.of(bodyTemperature(body, level, entity.getY()));
    }

    public static int temperatureAt(Holder<CelestialBody<?, ?>> body, LivingEntity entity) {
        Level level = entity.level();
        if (MercurySun.isMercury(level)) return MercurySun.celsiusAt(level, BlockPos.containing(entity.getEyePosition()));
        return bodyTemperature(body, level, entity.getY());
    }

    public static float heatDamage(LivingEntity entity, int celsius) {
        if (celsius < HEAT_THRESHOLD) return 0.0F;
        Container armor = entity.galacticraft$getThermalArmor();
        int slots = armor.getContainerSize();
        int padded = 0, isothermal = 0, coated = 0;
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = armor.getItem(slot);
            if (isThermalPadding(stack)) padded++;
            if (isIsothermal(stack)) {
                isothermal++;
                if (Boolean.TRUE.equals(stack.get(GCDataComponents.REFLECTIVE_COATING))) coated++;
            }
        }
        if (celsius >= MercurySun.LETHAL_CELSIUS) {
            if (coated >= slots) return 0.0F;
            return 1.0F + (slots - coated) * 0.75F;
        }
        int protection = celsius >= MercurySun.SEARING_CELSIUS ? isothermal : padded;
        return protection >= slots ? 0.0F : (slots - protection) * 0.5F;
    }

    public static boolean isIsothermal(ItemStack stack) {
        return stack.is(GCItems.ISOTHERMAL_PADDING_HELMET) || stack.is(GCItems.ISOTHERMAL_PADDING_CHESTPIECE)
                || stack.is(GCItems.ISOTHERMAL_PADDING_LEGGINGS) || stack.is(GCItems.ISOTHERMAL_PADDING_BOOTS);
    }

    public static int bodyTemperature(Holder<CelestialBody<?, ?>> body, Level level, double y) {
        if (body.is(CelestialBodyTags.GAS_GIANT)) return JupiterEnvironment.temperature(y);
        return surfaceTemperature(body.value(), level);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int surfaceTemperature(CelestialBody<?, ?> body, Level level) {
        if (body.type() instanceof SurfaceEnvironment environment) {
            try {
                return environment.temperature(level.registryAccess(), level.getDayTime(), body.config());
            } catch (RuntimeException ignored) {
            }
        }
        return HABITAT;
    }

    public static int severity(int celsius) {
        if (celsius <= COLD_THRESHOLD) return -Math.min(3, 1 + (COLD_THRESHOLD - celsius) / 50);
        if (celsius >= HEAT_THRESHOLD) return Math.min(3, 1 + (celsius - HEAT_THRESHOLD) / 50);
        return 0;
    }

    public static boolean isThermalPadding(ItemStack stack) {
        return stack.is(GCItems.THERMAL_PADDING_HELMET) || stack.is(GCItems.THERMAL_PADDING_CHESTPIECE)
                || stack.is(GCItems.THERMAL_PADDING_LEGGINGS) || stack.is(GCItems.THERMAL_PADDING_BOOTS)
                || stack.is(GCItems.ISOTHERMAL_PADDING_HELMET) || stack.is(GCItems.ISOTHERMAL_PADDING_CHESTPIECE)
                || stack.is(GCItems.ISOTHERMAL_PADDING_LEGGINGS) || stack.is(GCItems.ISOTHERMAL_PADDING_BOOTS);
    }

    public static int paddedSlots(LivingEntity entity) {
        Container armor = entity.galacticraft$getThermalArmor();
        int padded = 0;
        for (int slot = 0; slot < armor.getContainerSize(); slot++) {
            if (isThermalPadding(armor.getItem(slot))) padded++;
        }
        return padded;
    }

    public static float paddingFraction(LivingEntity entity) {
        int slots = entity.galacticraft$getThermalArmor().getContainerSize();
        return slots == 0 ? 0.0F : paddedSlots(entity) / (float) slots;
    }
}

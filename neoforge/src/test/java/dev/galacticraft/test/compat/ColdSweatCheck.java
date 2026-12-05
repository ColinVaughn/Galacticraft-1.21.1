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

import com.mojang.authlib.GameProfile;
import com.momosoftworks.coldsweat.api.event.core.init.GatherDefaultTempModifiersEvent;
import com.momosoftworks.coldsweat.api.registry.TempModifierRegistry;
import com.momosoftworks.coldsweat.api.temperature.modifier.TempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.atmosphere.PlanetTemperature;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.neoforge.compat.coldsweat.ColdSweatCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

final class ColdSweatCheck {
    private ColdSweatCheck() {}

    private static ServerPlayer moonPlayer(MinecraftServer server, String name) {
        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        require(moon != null, "Moon is not loaded");
        moon.setChunkForced(0, 0, true);
        ServerPlayer player = FakePlayerFactory.get(moon, new GameProfile(UUID.randomUUID(), name));
        player.setPos(8.5, moon.getMaxBuildHeight() - 24, 8.5);
        return player;
    }

    private static void pad(ServerPlayer player) {
        var armor = player.galacticraft$getThermalArmor();
        var padding = List.of(GCItems.THERMAL_PADDING_HELMET, GCItems.THERMAL_PADDING_CHESTPIECE, GCItems.THERMAL_PADDING_LEGGINGS, GCItems.THERMAL_PADDING_BOOTS);
        for (int i = 0; i < armor.getContainerSize(); i++) armor.setItem(i, new ItemStack(padding.get(i)));
    }

    static void check(MinecraftServer server) {
        require(TempModifierRegistry.containsKey(ColdSweatCompat.PLANET), "Planet modifier is not registered with Cold Sweat");

        ServerPlayer player = moonPlayer(server, "cold-sweat-check");
        var event = new GatherDefaultTempModifiersEvent(player, new ArrayList<>(), Temperature.Trait.WORLD);
        NeoForge.EVENT_BUS.post(event);
        TempModifier modifier = event.getModifiers().stream().filter(m -> m instanceof ColdSweatCompat.PlanetTempModifier).findFirst().orElse(null);
        require(modifier != null, "Planet modifier was not added to a player's world temperature");
        if (modifier == null) return;

        int ambient = PlanetTemperature.ambientCelsius(player).orElseThrow();
        double felt = Temperature.convert(modifier.update(0.0, player, Temperature.Trait.WORLD), Temperature.Units.MC, Temperature.Units.C, true);
        LOGGER.info("Cold Sweat: Moon is {}°C, Cold Sweat world temperature became {}°C", ambient, felt);
        require(Math.abs(felt - ambient) < 0.5, "Cold Sweat did not take the Moon's temperature");

        pad(player);
        double padded = Temperature.convert(modifier.update(0.0, player, Temperature.Trait.WORLD), Temperature.Units.MC, Temperature.Units.C, true);
        LOGGER.info("Cold Sweat: fully padded the same player feels {}°C", padded);
        require(Math.abs(padded - PlanetTemperature.HABITAT) < 0.5, "Full thermal padding did not insulate");

        ServerPlayer earth = FakePlayerFactory.get(server.overworld(), new GameProfile(UUID.randomUUID(), "cold-sweat-earth"));
        double untouched = modifier.update(0.37, earth, Temperature.Trait.WORLD);
        require(untouched == 0.37, "Earth's biome temperature was overridden (" + untouched + ")");
    }

}

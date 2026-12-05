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

import com.github.thedeathlycow.thermoo.api.environment.event.ServerPlayerEnvironmentTickEvents;
import com.github.thedeathlycow.thermoo.api.temperature.event.EnvironmentTickContext;
import com.github.thedeathlycow.thermoo.api.temperature.TemperatureAware;
import com.mojang.authlib.GameProfile;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.atmosphere.PlanetTemperature;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.List;
import java.util.UUID;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

final class ThermooCheck {
    private ThermooCheck() {}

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

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void check(MinecraftServer server) {
        ServerPlayer player = moonPlayer(server, "thermoo-check");
        ServerLevel moon = player.serverLevel();
        long base = moon.getDayTime();
        long night = base;
        int coldest = Integer.MAX_VALUE;
        for (long t = 0; t < 2_000_000; t += 4_000) {
            moon.setDayTime(base + t);
            int temperature = PlanetTemperature.ambientCelsius(player).orElseThrow();
            if (temperature < coldest) {
                coldest = temperature;
                night = base + t;
            }
        }
        moon.setDayTime(night);
        EnvironmentTickContext context = new EnvironmentTickContext() {
            @Override public TemperatureAware affected() { return (TemperatureAware) (Object) player; }
            @Override public ServerLevel level() { return moon; }
            @Override public BlockPos pos() { return player.blockPosition(); }
            @Override public DataComponentMap components() { return DataComponentMap.EMPTY; }
        };
        int change = ServerPlayerEnvironmentTickEvents.GET_TEMPERATURE_CHANGE.invoker().addPointChange(context);
        LOGGER.info("Thermoo: Moon night is {}°C, point change per tick {}", coldest, change);
        require(change == PlanetTemperature.severity(coldest) && change < 0, "Thermoo did not chill the player on the Moon night");
        pad(player);
        int padded = ServerPlayerEnvironmentTickEvents.GET_TEMPERATURE_CHANGE.invoker().addPointChange(context);
        require(padded == 0, "Full padding did not cancel Thermoo's chill (" + padded + ")");
        moon.setDayTime(base);
    }
}

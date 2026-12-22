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

package dev.galacticraft.mod.gametest;

import com.mojang.authlib.GameProfile;
import dev.galacticraft.api.accessor.LevelBodyAccessor;
import dev.galacticraft.mod.compat.thermoo.ThermooCompat;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.damage.GCDamageTypes;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.atmosphere.PlanetTemperature;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

public final class PlanetTemperatureTestSuite implements GalacticraftGameTest {
    private static final int CHUNK = 2020;

    @GameTest(template = EMPTY_STRUCTURE)
    public void severityGrowsPastTheThresholds(GameTestHelper context) {
        int[][] cases = {{20, 0}, {-29, 0}, {-30, -1}, {-80, -2}, {-180, -3}, {-500, -3}, {59, 0}, {60, 1}, {120, 2}, {470, 3}};
        for (int[] c : cases) {
            int severity = PlanetTemperature.severity(c[0]);
            context.assertTrue(severity == c[1], c[0] + "°C should be severity " + c[1] + ", got " + severity);
        }
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void earthIsLeftToTheBiome(GameTestHelper context) {
        ServerPlayer player = player(context.getLevel(), context.absolutePos(BlockPos.ZERO));
        context.assertTrue(PlanetTemperature.ambientCelsius(player).isEmpty(), "Earth should not get a planet temperature");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void theMoonReportsItsSurfaceAndHabitatsAreRoomTemperature(GameTestHelper context) {
        onTheMoon(context, (moon, player, eyes) -> {
            int surface = PlanetTemperature.surfaceTemperature(((LevelBodyAccessor) moon).galacticraft$getCelestialBody().value(), moon);
            context.assertTrue(PlanetTemperature.ambientCelsius(player).orElseThrow() == surface, "outside should be the Moon's surface temperature");
            moon.setBreathable(eyes, true);
            try {
                context.assertTrue(PlanetTemperature.ambientCelsius(player).orElseThrow() == PlanetTemperature.HABITAT, "a sealed habitat should be room temperature");
            } finally {
                moon.setBreathable(eyes, false);
            }
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void paddingCountsEachSlot(GameTestHelper context) {
        ServerPlayer player = player(context.getLevel(), context.absolutePos(BlockPos.ZERO));
        context.assertTrue(PlanetTemperature.paddingFraction(player) == 0.0F, "no padding");
        pad(player, 2);
        context.assertTrue(PlanetTemperature.paddingFraction(player) == 0.5F, "two of four slots padded");
        pad(player, 4);
        context.assertTrue(PlanetTemperature.paddingFraction(player) == 1.0F, "fully padded");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void slimelingsShrugOffTheMoonNight(GameTestHelper context) {
        onTheMoon(context, (moon, player, eyes) -> {
            long previous = moon.getDayTime();
            moon.setDayTime(coldestTime(moon));
            try {
                context.assertTrue(freezes(moon, EntityType.WOLF, player), "an unpadded wolf should freeze (control)");
                context.assertTrue(!freezes(moon, GCEntityTypes.SLIMELING, player), "a Slimeling should not freeze");
            } finally {
                moon.setDayTime(previous);
            }
        });
    }

    private static boolean freezes(ServerLevel level, EntityType<? extends TamableAnimal> type, ServerPlayer at) {
        TamableAnimal animal = type.create(level);
        animal.setPos(at.position());
        boolean frozen = false;
        for (int i = 0; i < 60; i++) {
            animal.tickCount++;
            animal.invulnerableTime = 0;
            animal.baseTick();
            DamageSource last = animal.getLastDamageSource();
            frozen |= last != null && last.is(GCDamageTypes.COLD);
        }
        return frozen;
    }

    /** Needs -PthermooRuntime. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void thermooFeelsTheMoonNight(GameTestHelper context) {
        if (!FabricLoader.getInstance().isModLoaded("thermoo")) {
            context.succeed();
            return;
        }
        onTheMoon(context, (moon, player, eyes) -> {
            long night = coldestTime(moon);
            long previous = moon.getDayTime();
            moon.setDayTime(night);
            try {
                int expected = PlanetTemperature.severity(PlanetTemperature.ambientCelsius(player).orElseThrow());
                int felt = ThermooEvents.fire(player);
                context.assertTrue(expected < 0 && felt == expected, "Moon night should chill " + expected + " per tick, Thermoo got " + felt);
                pad(player, 4);
                context.assertTrue(ThermooEvents.fire(player) == 0, "full padding should cancel the chill");
                context.assertTrue(ThermooCompat.pointChange(player) == 0, "direct call should agree");
            } finally {
                moon.setDayTime(previous);
            }
        });
    }

    private interface MoonBody {
        void run(ServerLevel moon, ServerPlayer player, BlockPos eyes);
    }

    private static void onTheMoon(GameTestHelper context, MoonBody body) {
        ServerLevel moon = context.getLevel().getServer().getLevel(GCDimensions.MOON);
        context.assertTrue(moon != null, "the Moon should be loaded");
        moon.setChunkForced(CHUNK, CHUNK, true);
        try {
            BlockPos feet = new BlockPos((CHUNK << 4) + 8, moon.getMaxBuildHeight() - 24, (CHUNK << 4) + 8);
            ServerPlayer player = player(moon, feet);
            body.run(moon, player, BlockPos.containing(player.getEyePosition()));
            context.succeed();
        } finally {
            moon.setChunkForced(CHUNK, CHUNK, false);
        }
    }

    // Never added to the level: the helpers only read its position, level and gear.
    private static ServerPlayer player(ServerLevel level, BlockPos feet) {
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "thermal-test"), ClientInformation.createDefault());
        player.setPos(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
        return player;
    }

    private static void pad(ServerPlayer player, int slots) {
        var armor = player.galacticraft$getThermalArmor();
        var padding = List.of(GCItems.THERMAL_PADDING_HELMET, GCItems.THERMAL_PADDING_CHESTPIECE, GCItems.THERMAL_PADDING_LEGGINGS, GCItems.THERMAL_PADDING_BOOTS);
        for (int i = 0; i < armor.getContainerSize(); i++) armor.setItem(i, i < slots ? new ItemStack(padding.get(i)) : ItemStack.EMPTY);
    }

    private static long coldestTime(ServerLevel level) {
        var body = ((LevelBodyAccessor) level).galacticraft$getCelestialBody().value();
        long base = level.getDayTime();
        long coldest = base;
        int lowest = Integer.MAX_VALUE;
        for (long t = 0; t < 2_000_000; t += 4_000) {
            level.setDayTime(base + t);
            int temperature = PlanetTemperature.surfaceTemperature(body, level);
            if (temperature < lowest) {
                lowest = temperature;
                coldest = base + t;
            }
        }
        level.setDayTime(base);
        return coldest;
    }
}

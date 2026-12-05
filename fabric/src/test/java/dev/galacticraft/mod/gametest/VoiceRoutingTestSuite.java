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

import dev.galacticraft.mod.compat.voicechat.VoiceRouting;
import dev.galacticraft.mod.compat.voicechat.VoiceRouting.Route;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

public final class VoiceRoutingTestSuite implements GalacticraftGameTest {
    // Away from spawn and every other suite's fixtures.
    private static final int CHUNK = 1960;
    private static final double RANGE = 48.0;
    // Chunk offsets the tested distances land in: 0-60 blocks, and the 600-block radio limit.
    private static final int[] CHUNKS = {0, 1, 2, 3, 4, 38};

    @GameTest(template = EMPTY_STRUCTURE)
    public void earthAirCarriesTheFullRange(GameTestHelper context) {
        at(context, Level.OVERWORLD, (level, origin) -> {
            expect(context, Route.DIRECT, level, origin, 40, false, false, false);
            expect(context, Route.BLOCKED, level, origin, 60, false, false, false);
            expect(context, Route.RADIO, level, origin, 60, false, true, true);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void theMoonNeedsContactOrRadio(GameTestHelper context) {
        at(context, GCDimensions.MOON, (level, origin) -> {
            expect(context, Route.BLOCKED, level, origin, 10, false, false, false);
            expect(context, Route.DIRECT, level, origin, 1.2, false, false, false);
            expect(context, Route.RADIO, level, origin, 10, false, true, true);
            expect(context, Route.BLOCKED, level, origin, 10, false, true, false);
            expect(context, Route.BLOCKED, level, origin, 10, true, true, true);
            expect(context, Route.BLOCKED, level, origin, 600, false, true, true);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void aMoonHabitatCarriesVoices(GameTestHelper context) {
        at(context, GCDimensions.MOON, (level, origin) -> {
            BlockPos speaker = BlockPos.containing(origin);
            BlockPos listener = BlockPos.containing(origin.add(10, 0, 0));
            level.setBreathable(speaker, true);
            level.setBreathable(listener, true);
            try {
                expect(context, Route.DIRECT, level, origin, 10, false, false, false);
                level.setBreathable(listener, false);
                expect(context, Route.BLOCKED, level, origin, 10, false, false, false);
            } finally {
                level.setBreathable(speaker, false);
                level.setBreathable(listener, false);
            }
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void marsThinAirShortensVoices(GameTestHelper context) {
        at(context, GCDimensions.MARS, (level, origin) -> {
            expect(context, Route.DIRECT, level, origin, 10, false, false, false);
            expect(context, Route.BLOCKED, level, origin, 20, false, false, false);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void aFrequencyModuleIsARadio(GameTestHelper context) {
        var player = context.makeMockServerPlayerInLevel();
        context.assertFalse(VoiceRouting.hasRadio(player), "a player without a module has no radio");
        var accessories = player.galacticraft$getAccessories();
        accessories.setItem(accessories.getContainerSize() - 1, new ItemStack(GCItems.FREQUENCY_MODULE));
        context.assertTrue(VoiceRouting.hasRadio(player), "a worn frequency module is a radio");
        context.getLevel().getServer().getPlayerList().remove(player);
        context.succeed();
    }

    private static void expect(GameTestHelper context, Route expected, ServerLevel level, Vec3 origin, double distance,
                               boolean whispering, boolean speakerRadio, boolean listenerRadio) {
        Route actual = VoiceRouting.route(level, origin, origin.add(distance, 0, 0), RANGE, whispering, speakerRadio, listenerRadio);
        context.assertTrue(actual == expected, level.dimension().location() + " at " + distance + " blocks (whisper="
                + whispering + ", radios=" + speakerRadio + "/" + listenerRadio + ") routed " + actual + ", expected " + expected);
    }

    private static void at(GameTestHelper context, ResourceKey<Level> key, BiConsumer<ServerLevel, Vec3> body) {
        ServerLevel level = context.getLevel().getServer().getLevel(key);
        context.assertTrue(level != null, key.location() + " should be loaded");
        for (int dx : CHUNKS) level.setChunkForced(CHUNK + dx, CHUNK, true);
        try {
            body.accept(level, new Vec3((CHUNK << 4) + 8.5, level.getMaxBuildHeight() - 24, (CHUNK << 4) + 8.5));
            context.succeed();
        } finally {
            for (int dx : CHUNKS) level.setChunkForced(CHUNK + dx, CHUNK, false);
        }
    }
}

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
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.test.compat.VoicechatEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class VoicechatPluginTestSuite implements GalacticraftGameTest {
    private static final int CHUNK = 2080;

    @GameTest(template = EMPTY_STRUCTURE)
    public void theMoonsVacuumStopsVoices(GameTestHelper context) {
        ServerLevel moon = context.getLevel().getServer().getLevel(GCDimensions.MOON);
        moon.setChunkForced(CHUNK, CHUNK, true);
        try {
            BlockPos base = new BlockPos((CHUNK << 4) + 2, moon.getMaxBuildHeight() - 24, (CHUNK << 4) + 2);
            ServerPlayer speaker = player(moon, base);
            ServerPlayer listener = player(moon, base.east(10));
            ServerPlayer touching = player(moon, base.east(1));
            var events = VoicechatEvents.standalone();
            context.assertTrue(events.proximityBlocked(speaker, listener, false), "voices carried through the Moon's vacuum");
            context.assertFalse(events.proximityBlocked(speaker, touching, false), "helmets touching should still carry a voice");

            for (ServerPlayer player : new ServerPlayer[]{speaker, listener}) {
                moon.setBreathable(BlockPos.containing(player.getEyePosition()), true);
            }
            context.assertFalse(events.proximityBlocked(speaker, listener, false), "a sealed habitat should carry voices");
            moon.setBreathable(BlockPos.containing(listener.getEyePosition()), false);
            context.assertTrue(events.proximityBlocked(speaker, listener, false), "speech should not leave the habitat into vacuum");
            moon.setBreathable(BlockPos.containing(speaker.getEyePosition()), false);
            context.succeed();
        } finally {
            moon.setChunkForced(CHUNK, CHUNK, false);
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void earthAirCarriesVoices(GameTestHelper context) {
        ServerPlayer speaker = player(context.getLevel(), context.absolutePos(BlockPos.ZERO));
        ServerPlayer listener = player(context.getLevel(), context.absolutePos(new BlockPos(10, 0, 0)));
        context.assertFalse(VoicechatEvents.standalone().proximityBlocked(speaker, listener, false), "Earth's air should carry a voice 10 blocks");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void frequencyModulesAreRadios(GameTestHelper context) {
        ServerPlayer speaker = context.makeMockServerPlayerInLevel();
        ServerPlayer listener = context.makeMockServerPlayerInLevel();
        ServerPlayer unequipped = context.makeMockServerPlayerInLevel();
        try {
            listener.teleportTo(speaker.getX() + 100, speaker.getY(), speaker.getZ());
            unequipped.teleportTo(speaker.getX() - 100, speaker.getY(), speaker.getZ());
            radio(speaker);
            radio(listener);
            var events = VoicechatEvents.standalone();
            events.speak(speaker, false);
            context.assertTrue(events.radioReceivers.contains(listener), "an equipped listener 100 blocks off should get the radio");
            context.assertFalse(events.radioReceivers.contains(unequipped), "a listener without a module should not");
            events.radioReceivers.clear();
            events.speak(speaker, true);
            context.assertTrue(events.radioReceivers.isEmpty(), "a whisper should not go out over the radio");
            context.succeed();
        } finally {
            for (ServerPlayer player : new ServerPlayer[]{speaker, listener, unequipped}) {
                context.getLevel().getServer().getPlayerList().remove(player);
            }
        }
    }

    private static void radio(ServerPlayer player) {
        var accessories = player.galacticraft$getAccessories();
        accessories.setItem(accessories.getContainerSize() - 1, new ItemStack(GCItems.FREQUENCY_MODULE));
    }

    // Never added to the level: the proximity handler only reads positions, levels and gear.
    private static ServerPlayer player(ServerLevel level, BlockPos feet) {
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "voice"), ClientInformation.createDefault());
        player.setPos(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
        return player;
    }
}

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
import dev.galacticraft.mod.compat.voicechat.GalacticraftVoicechatPlugin;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** Hearing real audio still needs two clients with microphones. */
public final class VoicechatCheck {
    private static final int CHUNK = 2080;

    private VoicechatCheck() {}

    public static void check(MinecraftServer server) {
        try {
            var plugins = VoicechatEvents.installedPlugins();
            LOGGER.info("Voice Chat plugins: {}", plugins.stream().map(p -> p.getClass().getName()).toList());
            require(plugins.stream().anyMatch(GalacticraftVoicechatPlugin.class::isInstance), "Voice Chat did not register Galacticraft's plugin");
            proximity(server, VoicechatEvents.installed());
            radio(server, VoicechatEvents.installed());
        } catch (ReflectiveOperationException e) {
            require(false, "Could not reach Voice Chat's plugin manager: " + e);
        }
    }

    private static void proximity(MinecraftServer server, VoicechatEvents events) {
        ServerLevel moon = server.getLevel(GCDimensions.MOON);
        moon.setChunkForced(CHUNK, CHUNK, true);
        try {
            BlockPos base = new BlockPos((CHUNK << 4) + 2, moon.getMaxBuildHeight() - 24, (CHUNK << 4) + 2);
            ServerPlayer speaker = detached(moon, base);
            ServerPlayer listener = detached(moon, base.east(10));
            require(events.proximityBlocked(speaker, listener, false), "Voices carried through the Moon's vacuum");
            require(!events.proximityBlocked(speaker, detached(moon, base.east(1)), false), "Helmets touching should still carry a voice");

            moon.setBreathable(BlockPos.containing(speaker.getEyePosition()), true);
            moon.setBreathable(BlockPos.containing(listener.getEyePosition()), true);
            require(!events.proximityBlocked(speaker, listener, false), "A sealed habitat should carry voices");
            moon.setBreathable(BlockPos.containing(listener.getEyePosition()), false);
            require(events.proximityBlocked(speaker, listener, false), "Speech should not leave the habitat into vacuum");
            moon.setBreathable(BlockPos.containing(speaker.getEyePosition()), false);

            ServerLevel earth = server.overworld();
            BlockPos spawn = earth.getSharedSpawnPos();
            require(!events.proximityBlocked(detached(earth, spawn), detached(earth, spawn.east(10)), false), "Earth's air should carry a voice 10 blocks");
        } finally {
            moon.setChunkForced(CHUNK, CHUNK, false);
        }
    }

    private static void radio(MinecraftServer server, VoicechatEvents events) {
        ServerLevel earth = server.overworld();
        BlockPos spawn = earth.getSharedSpawnPos();
        ServerPlayer speaker = detached(earth, spawn);
        ServerPlayer listener = detached(earth, spawn.east(100));
        ServerPlayer unequipped = detached(earth, spawn.west(100));
        // The radio walks the level's player list; a real join would also need a client connection.
        var players = List.of(speaker, listener, unequipped);
        earth.players().addAll(players);
        try {
            equipRadio(speaker);
            equipRadio(listener);
            events.speak(speaker, false);
            require(events.radioReceivers.contains(listener), "An equipped listener 100 blocks off should get the radio");
            require(!events.radioReceivers.contains(unequipped), "A listener without a frequency module should not");
            events.radioReceivers.clear();
            events.speak(speaker, true);
            require(events.radioReceivers.isEmpty(), "A whisper should not go out over the radio");
        } finally {
            earth.players().removeAll(players);
        }
    }

    private static void equipRadio(ServerPlayer player) {
        var accessories = player.galacticraft$getAccessories();
        accessories.setItem(accessories.getContainerSize() - 1, new ItemStack(GCItems.FREQUENCY_MODULE));
    }

    // Never joined to the server: the handlers only read positions, levels and gear.
    private static ServerPlayer detached(ServerLevel level, BlockPos feet) {
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "voice"), ClientInformation.createDefault());
        player.setPos(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
        return player;
    }
}

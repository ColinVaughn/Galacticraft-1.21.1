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

package dev.galacticraft.mod.compat.voicechat;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import dev.galacticraft.mod.Constant;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/** Fabric finds this through the "voicechat" entrypoint, NeoForge through the annotation. */
@ForgeVoicechatPlugin
public class GalacticraftVoicechatPlugin implements VoicechatPlugin {
    private double voiceDistance = 48.0;

    @Override
    public String getPluginId() {
        return Constant.MOD_ID;
    }

    @Override
    public void initialize(VoicechatApi api) {
        this.voiceDistance = api.getVoiceChatDistance();
        Constant.LOGGER.info("Simple Voice Chat found: voices now follow the atmosphere");
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(EntitySoundPacketEvent.class, this::onProximityPacket);
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophonePacket);
    }

    private static @Nullable ServerPlayer player(@Nullable VoicechatConnection connection) {
        return connection != null && connection.getPlayer().getPlayer() instanceof ServerPlayer player ? player : null;
    }

    /** Fired once per listener in range. */
    private void onProximityPacket(EntitySoundPacketEvent event) {
        ServerPlayer speaker = player(event.getSenderConnection());
        ServerPlayer listener = player(event.getReceiverConnection());
        if (speaker == null || listener == null || speaker.level() != listener.level()) return;
        var packet = event.getPacket();
        if (!packet.getEntityUuid().equals(speaker.getUUID())) return;
        VoiceRouting.Route route = VoiceRouting.route(speaker.level(), speaker.getEyePosition(), listener.getEyePosition(),
                packet.getDistance(), packet.isWhispering(), VoiceRouting.hasRadio(speaker), VoiceRouting.hasRadio(listener));
        if (route != VoiceRouting.Route.DIRECT) event.cancel();
    }

    private void onMicrophonePacket(MicrophonePacketEvent event) {
        VoicechatConnection sender = event.getSenderConnection();
        ServerPlayer speaker = player(sender);
        if (speaker == null || sender.isInGroup() || !VoiceRouting.hasRadio(speaker)) return;
        VoicechatServerApi api = event.getVoicechat();
        var packet = event.getPacket();
        for (ServerPlayer listener : speaker.serverLevel().players()) {
            if (listener == speaker || !VoiceRouting.hasRadio(listener)) continue;
            VoiceRouting.Route route = VoiceRouting.route(speaker.level(), speaker.getEyePosition(), listener.getEyePosition(),
                    this.voiceDistance, packet.isWhispering(), true, true);
            if (route != VoiceRouting.Route.RADIO) continue;
            VoicechatConnection connection = api.getConnectionOf(listener.getUUID());
            if (connection != null && connection.isConnected()) {
                api.sendStaticSoundPacketTo(connection, packet.staticSoundPacketBuilder().build());
            }
        }
    }
}

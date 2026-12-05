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

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import de.maxhenkel.voicechat.api.events.Event;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.packets.EntitySoundPacket;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import de.maxhenkel.voicechat.api.packets.StaticSoundPacket;
import dev.galacticraft.mod.compat.voicechat.GalacticraftVoicechatPlugin;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class VoicechatEvents {
    private final BiConsumer<Class<? extends Event>, Event> dispatch;
    public final List<ServerPlayer> radioReceivers = new ArrayList<>();

    private VoicechatEvents(BiConsumer<Class<? extends Event>, Event> dispatch) {
        this.dispatch = dispatch;
    }

    @SuppressWarnings("unchecked")
    public static VoicechatEvents standalone() {
        Map<Class<?>, Consumer<Event>> handlers = new HashMap<>();
        new GalacticraftVoicechatPlugin().registerEvents(proxy(EventRegistration.class, (name, args) -> {
            if (name.equals("registerEvent")) handlers.put((Class<?>) args[0], (Consumer<Event>) args[1]);
            return null;
        }));
        return new VoicechatEvents((type, event) -> handlers.get(type).accept(event));
    }

    public static VoicechatEvents installed() throws ReflectiveOperationException {
        Object manager = pluginManager();
        Method dispatch = manager.getClass().getMethod("dispatchEvent", Class.class, Event.class);
        return new VoicechatEvents((type, event) -> {
            try {
                dispatch.invoke(manager, type, event);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    public static List<?> installedPlugins() throws ReflectiveOperationException {
        Object manager = pluginManager();
        var field = manager.getClass().getDeclaredField("plugins");
        field.setAccessible(true);
        return (List<?>) field.get(manager);
    }

    private static Object pluginManager() throws ReflectiveOperationException {
        return Class.forName("de.maxhenkel.voicechat.plugins.PluginManager").getMethod("instance").invoke(null);
    }

    public boolean proximityBlocked(ServerPlayer speaker, ServerPlayer listener, boolean whispering) {
        boolean[] cancelled = {false};
        EntitySoundPacket packet = proxy(EntitySoundPacket.class, (name, args) -> switch (name) {
            case "getEntityUuid", "getSender" -> speaker.getUUID();
            case "isWhispering" -> whispering;
            case "getDistance" -> 48.0F;
            default -> null;
        });
        EntitySoundPacketEvent event = proxy(EntitySoundPacketEvent.class, (name, args) -> switch (name) {
            case "getPacket" -> packet;
            case "getSenderConnection" -> connection(speaker);
            case "getReceiverConnection" -> connection(listener);
            case "isCancellable" -> true;
            case "cancel" -> cancelled[0] = true;
            case "isCancelled" -> cancelled[0];
            default -> null;
        });
        this.dispatch.accept(EntitySoundPacketEvent.class, event);
        return cancelled[0];
    }

    public void speak(ServerPlayer speaker, boolean whispering) {
        StaticSoundPacket staticPacket = proxy(StaticSoundPacket.class, (name, args) -> null);
        Object[] builder = new Object[1];
        builder[0] = Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{StaticSoundPacket.Builder.class},
                (self, method, args) -> method.getName().equals("build") ? staticPacket : self);
        MicrophonePacket packet = proxy(MicrophonePacket.class, (name, args) -> switch (name) {
            case "isWhispering" -> whispering;
            case "staticSoundPacketBuilder" -> builder[0];
            default -> null;
        });
        VoicechatServerApi api = proxy(VoicechatServerApi.class, (name, args) -> switch (name) {
            case "getConnectionOf" -> connection(speaker.serverLevel().players().stream()
                    .filter(player -> player.getUUID().equals(args[0])).findFirst().orElse(null));
            case "sendStaticSoundPacketTo" -> {
                this.radioReceivers.add((ServerPlayer) ((VoicechatConnection) args[0]).getPlayer().getPlayer());
                yield null;
            }
            default -> null;
        });
        MicrophonePacketEvent event = proxy(MicrophonePacketEvent.class, (name, args) -> switch (name) {
            case "getPacket" -> packet;
            case "getSenderConnection" -> connection(speaker);
            case "getVoicechat" -> api;
            default -> null;
        });
        this.dispatch.accept(MicrophonePacketEvent.class, event);
    }

    private static VoicechatConnection connection(ServerPlayer player) {
        if (player == null) return null;
        de.maxhenkel.voicechat.api.ServerPlayer wrapped = proxy(de.maxhenkel.voicechat.api.ServerPlayer.class, (name, args) -> switch (name) {
            case "getPlayer", "getEntity" -> player;
            case "getUuid" -> player.getUUID();
            default -> null;
        });
        return proxy(VoicechatConnection.class, (name, args) -> switch (name) {
            case "getPlayer" -> wrapped;
            case "isInGroup", "isDisabled" -> false;
            case "isConnected", "isInstalled" -> true;
            default -> null;
        });
    }

    private interface Answer {
        Object answer(String method, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, Answer answer) {
        return (T) Proxy.newProxyInstance(VoicechatEvents.class.getClassLoader(), new Class<?>[]{type}, (self, method, args) -> {
            if (method.getName().equals("equals")) return self == args[0];
            if (method.getName().equals("hashCode")) return System.identityHashCode(self);
            if (method.getName().equals("toString")) return type.getSimpleName();
            Object result = answer.answer(method.getName(), args);
            if (result == null && method.getReturnType() == boolean.class) return false;
            return result;
        });
    }
}

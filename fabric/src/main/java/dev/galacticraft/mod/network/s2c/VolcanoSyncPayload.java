/*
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

package dev.galacticraft.mod.network.s2c;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.impl.network.s2c.S2CPayload;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Lets eruptions show beyond simulation distance. */
public record VolcanoSyncPayload(List<Entry> volcanoes) implements S2CPayload {
    public record Entry(long id, int x, int y, int z, byte kind, byte phase, float intensity, float radius) {
        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.of((buf, e) -> {
            buf.writeLong(e.id);
            ByteBufCodecs.VAR_INT.encode(buf, e.x);
            ByteBufCodecs.VAR_INT.encode(buf, e.y);
            ByteBufCodecs.VAR_INT.encode(buf, e.z);
            buf.writeByte(e.kind);
            buf.writeByte(e.phase);
            buf.writeFloat(e.intensity);
            buf.writeFloat(e.radius);
        }, buf -> new Entry(buf.readLong(), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf), buf.readByte(), buf.readByte(), buf.readFloat(), buf.readFloat()));
    }

    public static final StreamCodec<ByteBuf, VolcanoSyncPayload> STREAM_CODEC = Entry.STREAM_CODEC
            .apply(ByteBufCodecs.list(64))
            .map(VolcanoSyncPayload::new, VolcanoSyncPayload::volcanoes);
    public static final ResourceLocation ID = Constant.id("volcano_sync");
    public static final Type<VolcanoSyncPayload> TYPE = new Type<>(ID);

    @Override
    public Runnable handle(NetworkManager.@NotNull PacketContext context) {
        return () -> ClientVolcanoes.accept(this);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

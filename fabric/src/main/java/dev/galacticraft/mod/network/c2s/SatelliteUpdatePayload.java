/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.network.c2s;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.api.accessor.SatelliteAccessor;
import dev.galacticraft.impl.network.c2s.C2SPayload;
import dev.galacticraft.impl.network.s2c.UpdateSatellitePayload;
import dev.galacticraft.impl.universe.position.config.SatelliteConfig;
import dev.galacticraft.mod.Constant;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import org.jetbrains.annotations.NotNull;

// Only the name travels, so a client can't rewrite who owns a station.
public record SatelliteUpdatePayload(ResourceLocation id, String name) implements C2SPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, SatelliteUpdatePayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            SatelliteUpdatePayload::id,
            ByteBufCodecs.stringUtf8(Constant.CelestialScreen.MAX_SPACE_STATION_NAME_LENGTH * 4),
            SatelliteUpdatePayload::name,
            SatelliteUpdatePayload::new);

    public static final ResourceLocation ID = Constant.id("satellite_update");
    public static final Type<SatelliteUpdatePayload> TYPE = new Type<>(ID);

    @Override
    public void handle(NetworkManager.@NotNull PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        var satellite = ((SatelliteAccessor) player.server).galacticraft$getSatellites().get(this.id);
        if (satellite == null || !rename(satellite.config(), player, this.name)) return;
        ((SatelliteAccessor) player.server).galacticraft$updateSatellite(satellite);
        NetworkManager.sendToPlayers(player.server.getPlayerList().getPlayers(), new UpdateSatellitePayload(satellite.config()));
    }

    public static boolean rename(SatelliteConfig station, ServerPlayer player, String name) {
        if (!station.getOwnershipData().owner().equals(player.getUUID())) return false;
        String filtered = StringUtil.filterText(name).strip();
        station.setCustomName(filtered.substring(0, Math.min(filtered.length(), Constant.CelestialScreen.MAX_SPACE_STATION_NAME_LENGTH)));
        return true;
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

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

package dev.galacticraft.mod.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.galacticraft.impl.network.s2c.S2CPayload;
import dev.galacticraft.mod.network.c2s.*;
import dev.galacticraft.mod.network.s2c.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class GCPackets {
    public static void register() {
        if (Platform.getEnvironment() == Env.SERVER) {
            registerS2C(BubbleSizePayload.TYPE, BubbleSizePayload.STREAM_CODEC);
            registerS2C(BubbleUpdatePayload.TYPE, BubbleUpdatePayload.STREAM_CODEC);
            registerS2C(TerraformerUpdatePayload.TYPE, TerraformerUpdatePayload.STREAM_CODEC);
            registerS2C(OpenCelestialScreenPayload.TYPE, OpenCelestialScreenPayload.STREAM_CODEC);
            registerS2C(FootprintPacket.TYPE, FootprintPacket.STREAM_CODEC);
            registerS2C(FootprintRemovedPacket.TYPE, FootprintRemovedPacket.STREAM_CODEC);
            registerS2C(ResetPerspectivePacket.TYPE, ResetPerspectivePacket.STREAM_CODEC);
            registerS2C(LandingSitePayload.TYPE, LandingSitePayload.STREAM_CODEC);
            registerS2C(CapeAssignmentsPacket.TYPE, CapeAssignmentsPacket.STREAM_CODEC);
            registerS2C(DustStormSyncPayload.TYPE, DustStormSyncPayload.STREAM_CODEC);
            registerS2C(SolarFlareSyncPayload.TYPE, SolarFlareSyncPayload.STREAM_CODEC);
            registerS2C(dev.galacticraft.mod.network.s2c.VolcanoSyncPayload.TYPE, dev.galacticraft.mod.network.s2c.VolcanoSyncPayload.STREAM_CODEC);
            registerS2C(dev.galacticraft.mod.network.s2c.VolcanoBlastPayload.TYPE, dev.galacticraft.mod.network.s2c.VolcanoBlastPayload.STREAM_CODEC);
            registerS2C(dev.galacticraft.mod.network.s2c.TelescopePayload.TYPE, dev.galacticraft.mod.network.s2c.TelescopePayload.STREAM_CODEC);
            registerS2C(dev.galacticraft.mod.network.s2c.TravelGatePayload.TYPE, dev.galacticraft.mod.network.s2c.TravelGatePayload.STREAM_CODEC);
            registerS2C(JupiterPressurePayload.TYPE, JupiterPressurePayload.STREAM_CODEC);
            registerS2C(MeteorShowerSyncPayload.TYPE, MeteorShowerSyncPayload.STREAM_CODEC);
            registerS2C(ServerStatisticsPayload.TYPE, ServerStatisticsPayload.STREAM_CODEC);
            registerS2C(GlobalStatisticsPayload.TYPE, GlobalStatisticsPayload.STREAM_CODEC);
            registerS2C(SensorGlassesLeakPayload.TYPE, SensorGlassesLeakPayload.STREAM_CODEC);
            registerS2C(SpaceflightHandoffPayload.TYPE, SpaceflightHandoffPayload.STREAM_CODEC);
            registerS2C(SpaceflightArrivalPayload.TYPE, SpaceflightArrivalPayload.STREAM_CODEC);
            registerS2C(TeamFlagPayload.TYPE, TeamFlagPayload.STREAM_CODEC);
            registerS2C(dev.galacticraft.mod.network.s2c.OpenSlimelingScreenPayload.TYPE, dev.galacticraft.mod.network.s2c.OpenSlimelingScreenPayload.STREAM_CODEC);
        }

        registerC2S(AirlockPlayerNamePayload.TYPE, AirlockPlayerNamePayload.STREAM_CODEC);
        registerC2S(dev.galacticraft.mod.network.c2s.TelescopeObservationPayload.TYPE, dev.galacticraft.mod.network.c2s.TelescopeObservationPayload.STREAM_CODEC);
        registerC2S(BubbleMaxPayload.TYPE, BubbleMaxPayload.STREAM_CODEC);
        registerC2S(BubbleVisibilityPayload.TYPE, BubbleVisibilityPayload.STREAM_CODEC);
        registerC2S(TerraformerTogglePayload.TYPE, TerraformerTogglePayload.STREAM_CODEC);
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ControlEntityPayload.TYPE, ControlEntityPayload.STREAM_CODEC,
                (payload, context) -> context.queue(() -> payload.apply((ServerPlayer) context.getPlayer())));
        registerC2S(EjectCanPayload.TYPE, EjectCanPayload.STREAM_CODEC);
        registerC2S(CompressionModePayload.TYPE, CompressionModePayload.STREAM_CODEC);
        registerC2S(LaunchPadRoutePayload.TYPE, LaunchPadRoutePayload.STREAM_CODEC);
        registerC2S(TelepadAddressPayload.TYPE, TelepadAddressPayload.STREAM_CODEC);
        registerC2S(RocketPaintPayload.TYPE, RocketPaintPayload.STREAM_CODEC);
        registerC2S(LaunchControllerSettingsPayload.TYPE, LaunchControllerSettingsPayload.STREAM_CODEC);
        registerC2S(OpenGcInventoryPayload.TYPE, OpenGcInventoryPayload.STREAM_CODEC);
        registerC2S(OpenPetInventoryPayload.TYPE, OpenPetInventoryPayload.STREAM_CODEC);
        registerC2S(OpenRocketPayload.TYPE, OpenRocketPayload.STREAM_CODEC);
        registerC2S(CloudDiverActionPayload.TYPE, CloudDiverActionPayload.STREAM_CODEC);
        registerC2S(ToggleBurrowerTunnelPayload.TYPE, ToggleBurrowerTunnelPayload.STREAM_CODEC);
        registerC2S(ToggleRocketLandingPayload.TYPE, ToggleRocketLandingPayload.STREAM_CODEC);
        registerC2S(SpaceflightReadyPayload.TYPE, SpaceflightReadyPayload.STREAM_CODEC);
        registerC2S(PlanetTeleportPayload.TYPE, PlanetTeleportPayload.STREAM_CODEC);
        registerC2S(SatelliteCreationPayload.TYPE, SatelliteCreationPayload.STREAM_CODEC);
        registerC2S(SatelliteUpdatePayload.TYPE, SatelliteUpdatePayload.STREAM_CODEC);
        registerC2S(CapeSelectionPayload.TYPE, CapeSelectionPayload.STREAM_CODEC);
        registerC2S(CreativeGcTransferItemPayload.TYPE, CreativeGcTransferItemPayload.STREAM_CODEC);
        registerC2S(ServerStatisticsRequestPayload.TYPE, ServerStatisticsRequestPayload.STREAM_CODEC);
        registerC2S(GlobalStatisticsRequestPayload.TYPE, GlobalStatisticsRequestPayload.STREAM_CODEC);
        registerC2S(TeamFlagRequestPayload.TYPE, TeamFlagRequestPayload.STREAM_CODEC);
        registerC2S(dev.galacticraft.mod.network.c2s.SlimelingActionPayload.TYPE, dev.galacticraft.mod.network.c2s.SlimelingActionPayload.STREAM_CODEC);
    }

    private static <P extends S2CPayload> void registerS2C(CustomPacketPayload.Type<P> type,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
        NetworkManager.registerS2CPayloadType(type, codec);
    }

    private static <P extends dev.galacticraft.impl.network.c2s.C2SPayload> void registerC2S(
            net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<P> type,
            net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, P> codec) {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, type, codec,
                (payload, context) -> context.queue(() -> payload.handle(context)));
    }
}

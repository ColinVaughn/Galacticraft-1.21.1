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

package dev.galacticraft.mod.network.c2s;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.impl.network.c2s.C2SPayload;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.TelescopeObservations;
import dev.galacticraft.mod.content.advancements.GCTriggers;
import dev.galacticraft.mod.content.block.special.TelescopeBlock;
import dev.galacticraft.mod.network.s2c.TelescopePayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record TelescopeObservationPayload(BlockPos pos, ResourceLocation body) implements C2SPayload {
    public static final StreamCodec<ByteBuf, TelescopeObservationPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TelescopeObservationPayload::pos,
            ResourceLocation.STREAM_CODEC, TelescopeObservationPayload::body,
            TelescopeObservationPayload::new);
    public static final ResourceLocation ID = Constant.id("telescope_observation");
    public static final Type<TelescopeObservationPayload> TYPE = new Type<>(ID);

    @Override
    public void handle(NetworkManager.@NotNull PacketContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) return;
        var level = player.serverLevel();
        if (!TelescopeObservations.observable(this.body)) return;
        if (!level.isLoaded(this.pos) || !(level.getBlockState(this.pos).getBlock() instanceof TelescopeBlock)) return;
        if (player.distanceToSqr(Vec3.atCenterOf(this.pos)) > 6.0 * 6.0 || !TelescopeBlock.hasClearSky(level, this.pos)) return;
        var here = level.galacticraft$getCelestialBody();
        if (here != null && here.unwrapKey().map(key -> key.location().equals(this.body)).orElse(false)) return;
        GCTriggers.OBSERVE_CELESTIAL_BODY.trigger(player, this.body);
        NetworkManager.sendToPlayer(player, new TelescopePayload(this.pos, false, TelescopeObservations.observed(player)));
        dev.galacticraft.mod.content.TelescopeTravelGate.sync(player);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

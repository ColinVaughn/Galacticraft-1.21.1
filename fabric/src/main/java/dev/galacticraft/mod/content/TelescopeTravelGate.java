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

package dev.galacticraft.mod.content;

import dev.architectury.event.EventResult;
import dev.architectury.networking.NetworkManager;
import dev.galacticraft.api.event.CelestialEvents;
import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.network.s2c.TravelGatePayload;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Earth is never gated, so there is always a way home. */
public final class TelescopeTravelGate {
    private TelescopeTravelGate() {
    }

    public static boolean enabled() {
        return Galacticraft.CONFIG.telescopeRequiredForTravel();
    }

    public static boolean gates(ResourceLocation body) {
        return TelescopeObservations.observable(body) && !body.getPath().equals("earth");
    }

    public static boolean allows(ServerPlayer player, ResourceLocation body) {
        if (!enabled() || !gates(body) || player.isCreative() || player.isSpectator()) return true;
        return TelescopeObservations.observed(player).contains(body);
    }

    public static void register() {
        CelestialEvents.BEFORE_TRAVEL.register((player, to, from) -> {
            // A null screen state is the operator travel screen, not survival travel.
            if (player.galacticraft$isCelestialScreenActive() && player.galacticraft$getCelestialScreenState() == null) return EventResult.pass();
            ResourceLocation body = player.server.registryAccess().registryOrThrow(AddonRegistries.CELESTIAL_BODY).getKey(to);
            if (body == null || allows(player, body)) return EventResult.pass();
            player.sendSystemMessage(Component.translatable(Translations.Telescope.TRAVEL_LOCKED, to.name()));
            return EventResult.interruptFalse();
        });
    }

    public static void sync(ServerPlayer player) {
        boolean bypass = player.isCreative() || player.isSpectator();
        NetworkManager.sendToPlayer(player, new TravelGatePayload(enabled() && !bypass, TelescopeObservations.observed(player)));
    }
}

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

package dev.galacticraft.mod.events;

import dev.galacticraft.mod.client.render.dimension.SpaceDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.EmptyWeatherRenderer;
import dev.galacticraft.mod.client.render.dimension.EmptyCloudRenderer;
import dev.galacticraft.mod.client.render.dimension.ConfigurableSkyRenderer;
import dev.galacticraft.api.event.RocketEvents;
import dev.galacticraft.api.rocket.LaunchStage;
import dev.galacticraft.api.rocket.entity.Rocket;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.machinelib.client.api.event.MachineStatusEvents;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.OldJarWarning;
import dev.galacticraft.mod.client.gui.overlay.CountdownOverlay;
import dev.galacticraft.mod.client.gui.overlay.LanderOverlay;
import dev.galacticraft.mod.client.gui.overlay.OxygenOverlay;
import dev.galacticraft.mod.client.gui.overlay.RocketOverlay;
import dev.galacticraft.mod.client.gui.overlay.SensorGlassesOverlay;
import dev.galacticraft.mod.client.render.MeteorSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.meteor.ClientMeteorShowers;
import dev.galacticraft.mod.client.render.FootprintRenderer;
import dev.galacticraft.mod.client.render.GCBlockOutlineRenderer;
import dev.galacticraft.mod.client.render.dimension.SatelliteSkyRenderer;
import dev.galacticraft.mod.compat.astrocraft.AstrocraftCompat;
import dev.galacticraft.mod.client.sounds.GCSoundManager;
import dev.galacticraft.mod.client.sounds.RocketSound;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.misc.footprint.FootprintManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import dev.galacticraft.mod.client.render.dimension.GCDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.duststorm.ClientDustStorms;
import dev.galacticraft.mod.client.gui.overlay.DustStormOverlay;
import dev.galacticraft.mod.client.render.dimension.solarflare.ClientSolarFlares;
import dev.galacticraft.mod.client.gui.overlay.SolarFlareOverlay;
import net.minecraft.core.Holder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public class ClientEventHandler {
    public static void init() {
        RocketEvents.STAGE_CHANGED.register(ClientEventHandler::rocketLaunchSound);
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register(ClientEventHandler::initializeSatelliteSkybox);
        ClientTickEvents.END_CLIENT_TICK.register(ClientEventHandler::clientTick);
        WorldRenderEvents.BLOCK_OUTLINE.register(GCBlockOutlineRenderer::renderBlockOutlines);
        WorldRenderEvents.LAST.register(FootprintRenderer::renderFootprints);
        WorldRenderEvents.LAST.register(MeteorSkyRenderer::renderStreaks);
        ClientTickEvents.END_WORLD_TICK.register(ClientEventHandler::tickFootprints);
        MachineStatusEvents.MACHINE_STATUS_CHANGED.register(GCSoundManager::onStatusChanged);
        HudRenderCallback.EVENT.register(OxygenOverlay::onHudRender);
        HudRenderCallback.EVENT.register(dev.galacticraft.mod.client.gui.overlay.JupiterPressureOverlay::onHudRender);
        HudRenderCallback.EVENT.register(DustStormOverlay::onHudRender);
        HudRenderCallback.EVENT.register(SolarFlareOverlay::onHudRender);
        HudRenderCallback.EVENT.register(dev.galacticraft.mod.client.gui.overlay.TelescopeOverlay::onHudRender);
        HudRenderCallback.EVENT.register(SensorGlassesOverlay::onHudRender);
        HudRenderCallback.EVENT.register(RocketOverlay::onHudRender);
        HudRenderCallback.EVENT.register(GCKeyBinds::renderBurrowerMode);
        HudRenderCallback.EVENT.register(LanderOverlay::onRenderHud);
        HudRenderCallback.EVENT.register(CountdownOverlay::renderCountdown);
    }

    public static void rocketLaunchSound(Rocket rocket, LaunchStage oldStage) {
        if (rocket instanceof RocketEntity rocketEntity) {
            LaunchStage launchStage = rocketEntity.getLaunchStage();
            if (launchStage == LaunchStage.IGNITED || (launchStage == LaunchStage.LAUNCHED && oldStage == LaunchStage.IDLE)) {
                RocketSound.play(rocketEntity);
            }
        }
    }

    public static void initializeSatelliteSkybox(Minecraft minecraft, ClientLevel level) {
        if (AstrocraftCompat.isLoaded()) {
            return;
        }

        Holder<CelestialBody<?, ?>> holder = level.galacticraft$getCelestialBody();
        if (GCDimensionEffects.SATELLITE.equals(level.dimensionType().effectsLocation())
                || holder != null && holder.value().isSatellite()) {
            DimensionRenderingRegistry.registerSkyRenderer(level.dimension(), GCDimensionEffects.sky(SatelliteSkyRenderer.INSTANCE::render));
        } else if (SpaceDimensionEffects.ID.equals(level.dimensionType().effectsLocation())) {
            DimensionRenderingRegistry.registerSkyRenderer(level.dimension(), GCDimensionEffects.sky(ConfigurableSkyRenderer.INSTANCE::render));
            DimensionRenderingRegistry.registerCloudRenderer(level.dimension(), EmptyCloudRenderer.INSTANCE);
            DimensionRenderingRegistry.registerWeatherRenderer(level.dimension(), EmptyWeatherRenderer.INSTANCE);
        }
    }

    public static void clientTick(Minecraft client) {
        OxygenOverlay.clientTick();
        LanderOverlay.clientTick();
        ClientDustStorms.clientTick();
        ClientSolarFlares.clientTick();
        dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes.clientTick();
        dev.galacticraft.mod.client.telescope.TelescopeView.clientTick();
        ClientMeteorShowers.clientTick();
        SensorGlassesOverlay.clientTick(client);
        GCKeyBinds.handleKeybinds(client);
        OldJarWarning.clientTick(client);
    }

    public static void tickFootprints(ClientLevel level) {
        FootprintManager footprintManager = level.galacticraft$getFootprintManager();
        footprintManager.getFootprints().forEach((packedPos, footprints) -> {
            footprintManager.tick(level, packedPos);
        });
    }
}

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

package dev.galacticraft.mod.client.render.dimension;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.ShaderPackSkyLayer;
import dev.galacticraft.mod.compat.astrocraft.AstrocraftCompat;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import dev.galacticraft.fabric.client.FabricWorldRenderContext;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public class GCDimensionEffects {
    public static final ResourceLocation MOON = Constant.id("moon");
    public static final ResourceLocation VENUS = Constant.id("venus");
    public static final ResourceLocation MARS = Constant.id("mars");
    public static final ResourceLocation MERCURY = Constant.id("mercury");
    public static final ResourceLocation ASTEROID = Constant.id("asteroid");
    public static final ResourceLocation JUPITER = Constant.id("jupiter");
    public static final ResourceLocation SATELLITE = Constant.id("satellite");

    public static void register() {
        boolean astrocraft = AstrocraftCompat.isLoaded();

        DimensionRenderingRegistry.registerDimensionEffects(Constant.id("solar_system"), MoonDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.SOLAR_SYSTEM, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.SOLAR_SYSTEM, EmptyWeatherRenderer.INSTANCE);
        DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.SOLAR_SYSTEM,
                sky(SolarSystemSkyRenderer.INSTANCE::render));

        DimensionRenderingRegistry.registerDimensionEffects(MOON, MoonDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MOON, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MOON, EmptyWeatherRenderer.INSTANCE);
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MOON, sky(MoonSkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(VENUS, VenusDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.VENUS, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.VENUS, context -> VenusWeatherRenderer.INSTANCE.render(new FabricWorldRenderContext(context)));
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.VENUS, sky(VenusSkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(MARS, MarsDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MARS, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MARS, EmptyWeatherRenderer.INSTANCE);
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MARS, sky(MarsSkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(MERCURY, MercuryDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MERCURY, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MERCURY, EmptyWeatherRenderer.INSTANCE);
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MERCURY, sky(MercurySkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(ASTEROID, AsteroidDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ASTEROID, EmptyCloudRenderer.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.ASTEROID, EmptyWeatherRenderer.INSTANCE);
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.ASTEROID, sky(AsteroidSkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(JUPITER, JupiterDimensionEffects.INSTANCE);
        DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.JUPITER, EmptyWeatherRenderer.INSTANCE);
        if (!astrocraft) {
            DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.JUPITER,
                    sky(ConfigurableSkyRenderer.INSTANCE::render));
        }

        DimensionRenderingRegistry.registerDimensionEffects(SATELLITE, AsteroidDimensionEffects.INSTANCE);

        // Addon dimensions opt into a configurable space sky with "effects": "galacticraft:space".
        // Fabric keys sky renderers by dimension, so those are attached as each level loads.
        DimensionRenderingRegistry.registerDimensionEffects(SpaceDimensionEffects.ID, SpaceDimensionEffects.INSTANCE);
    }

    public static DimensionRenderingRegistry.SkyRenderer sky(Consumer<GCWorldRenderContext> renderer) {
        return context -> ShaderPackSkyLayer.sky(() -> renderer.accept(new FabricWorldRenderContext(context)));
    }
}

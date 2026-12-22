package dev.galacticraft.mod.client.render.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.client.render.ShaderPackCompat;
import dev.galacticraft.mod.client.render.ShaderPackSkyLayer;
import dev.galacticraft.mod.client.render.dimension.duststorm.ClientDustStorms;
import dev.galacticraft.mod.client.telescope.TelescopeView;
import dev.galacticraft.mod.world.dimension.SpaceTravel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3d;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SurfaceCelestialRenderer {
    // Only a fallback for stars SkyScale doesn't know (addon stars).
    static final double SUN_RADIUS = 42;
    private static final SpaceTravel.Destination SUN = new SpaceTravel.Destination(
            Constant.key(AddonRegistries.CELESTIAL_BODY, "sol"), SpaceTravel.SUN_POSITION, SUN_RADIUS,
            Constant.id("textures/environment/solar_system/sun.png"), SpaceTravel.SUN_SPIN);

    /** {@code trueDiameterDegrees} is NaN for bodies {@link SkyScale} does not know. */
    public record Sighting(ResourceKey<CelestialBody<?, ?>> body, String name, Vec3 direction, double diameterDegrees,
                           double trueDiameterDegrees, boolean sun) {
    }

    private record Scene(SpaceTravel.Destination observer, String home, SpaceTravel.Destination sun, Matrix3d frame,
                         List<SpaceTravel.Destination> bodies, List<Vec3> positions, List<Double> radii, List<Double> trueSizes, double days) {
    }

    private SurfaceCelestialRenderer() { }

    static boolean available() {
        return GCRenderTypes.getSpacePlanetShader() != null && !ShaderPackCompat.ownsSkyDraws();
    }

    /** Returns false when the caller should use its existing shader-pack/legacy sun path. */
    public static boolean render(GCWorldRenderContext context) {
        if (!available()) return false;
        return render(context.world(), context.positionMatrix(), context.tickCounter().getGameTimeDeltaPartialTick(true), false);
    }

    public static void renderEarthPlanets(ClientLevel world, Matrix4f view, float partialTick) {
        if (world.dimension() != Level.OVERWORLD || !TelescopeView.isActive() || GCRenderTypes.getSpacePlanetShader() == null) return;
        ShaderPackSkyLayer.overlay(() -> render(world, view, partialTick, true));
    }

    private static boolean render(ClientLevel world, Matrix4f view, float partialTick, boolean planetsOnly) {
        Scene scene = scene(world, partialTick);
        if (scene == null) return false;
        var shader = GCRenderTypes.getSpacePlanetShader();
        float time = (float) (scene.days % 10);
        String home = scene.home;
        Vec3 sunPosition = transform(scene.frame, scene.sun.center().subtract(scene.observer.center()));
        float night = Math.clamp(world.getStarBrightness(partialTick) * 2F, 0F, 1F);
        float transmission = switch (home) {
            case "mars" -> 1F - ClientDustStorms.intensity(partialTick) * .9F;
            case "venus" -> .12F;
            case "jupiter" -> (float) Math.clamp((net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y - 128) / 192, 0, .35);
            default -> 1F;
        };
        float planets = switch (home) {
            case "mars" -> .08F + .82F * night;
            case "venus", "jupiter" -> .08F * night;
            // Telescope-only, so faintly visible even by day.
            case "earth" -> .25F + .75F * night;
            default -> 1F;
        };
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        FogRenderer.setupNoFog();
        // Callers keep drawing with the current shader, and the planet shader would turn that into suns.
        var previous = RenderSystem.getShader();
        RenderSystem.setShader(() -> shader);
        shader.safeGetUniform("ViewMat").set(view);
        shader.safeGetUniform("HorizonFade").set(1F);
        try {
            for (int i = 0; i < scene.bodies.size(); i++) {
                var body = scene.bodies.get(i);
                boolean sun = body == scene.sun;
                if (planetsOnly && (sun || id(body).equals("moon"))) continue;
                if (!sun && body.resolve(world.registryAccess()) == null) continue;
                String name = sun ? "sun" : body.body().location().getNamespace().equals(Constant.MOD_ID) ? body.body().location().getPath() : "addon";
                Vec3 position = scene.positions.get(i);
                var apparent = new SpaceTravel.Destination(body.body(), position, scene.radii.get(i), body.texture(), body.spin());
                Matrix3d orientation = home.equals("moon") && name.equals("earth")
                        ? body.spin().orientation(scene.days)
                        : new Matrix3d(scene.frame).mul(body.spin().orientation(scene.days));
                Vec3 light = sunPosition.subtract(position).normalize();
                shader.safeGetUniform("Opacity").set(transmission * (sun ? 1F : planets));
                SolarSystemSkyRenderer.renderBody(shader, apparent, Vec3.ZERO, name, time, orientation, light);
            }
        } finally {
            // These uniforms are shared with flight, including the retained world during a seamless handoff.
            shader.safeGetUniform("HorizonFade").set(0F);
            shader.safeGetUniform("Opacity").set(1F);
            RenderSystem.setShader(() -> previous);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
        }
        return true;
    }

    /** On Earth the Sun and Moon follow vanilla's sky rather than the flight map. */
    public static List<Sighting> sightings(ClientLevel world, float partialTick) {
        List<Sighting> out = new ArrayList<>();
        Scene scene = scene(world, partialTick);
        if (scene != null) {
            for (int i = 0; i < scene.bodies.size(); i++) {
                var body = scene.bodies.get(i);
                boolean sun = body == scene.sun;
                if (scene.home.equals("earth") && (sun || id(body).equals("moon"))) continue;
                Vec3 position = scene.positions.get(i);
                double length = position.length();
                if (length < 1.0E-6) continue;
                double diameter = Math.toDegrees(2.0 * Math.atan(scene.radii.get(i) / length));
                out.add(new Sighting(body.body(), sun ? "sun" : id(body), position.scale(1.0 / length), diameter, scene.trueSizes.get(i), sun));
            }
        }
        if (world.dimension() == Level.OVERWORLD) {
            double angle = world.getTimeOfDay(partialTick) * Math.PI * 2.0;
            Vec3 sun = new Vec3(-Math.sin(angle), Math.cos(angle), 0.0);
            out.add(new Sighting(SUN.body(), "sun", sun, 0.53 * SkyScale.DRAMATIC, 0.53, true));
            out.add(new Sighting(Constant.key(AddonRegistries.CELESTIAL_BODY, "moon"), "moon", sun.scale(-1.0), 0.52 * SkyScale.DRAMATIC, 0.52, false));
        }
        return out;
    }

    @Nullable
    private static Scene scene(ClientLevel world, float partialTick) {
        var observer = SpaceTravel.fromLevel(world);
        if (observer == null) return null;
        var configuredSun = SpaceTravel.sun(world.registryAccess(), observer, true);
        double sunScale = SpaceDimensionEffects.sky(world).sunSize() / 2.0;
        var allBodies = SpaceTravel.systemBodies(world.registryAccess(), observer);
        Map<String, Vec3> map = new HashMap<>();
        for (var body : allBodies) map.put(id(body), body.center());
        map.put(id(configuredSun), configuredSun.center());
        String here = id(observer);
        // Shrink the floor with magnification so far planets resolve into discs.
        double magnification = TelescopeView.magnification();
        double minimum = magnification > 1.0 ? SkyScale.MIN_DIAMETER_DEGREES * 2.5 / magnification : SkyScale.MIN_DIAMETER_DEGREES;
        double drama = 1.0 + (SkyScale.DRAMATIC - 1.0) / TelescopeView.magnification();
        double sunRadius = configuredSun.radius();
        double sunDiameter = SkyScale.drawnDiameterDegrees(here, id(configuredSun), map, minimum, drama);
        if (!Double.isNaN(sunDiameter)) {
            sunRadius = SkyScale.renderRadius(configuredSun.center().distanceTo(observer.center()), sunDiameter);
        }
        var sunBody = new SpaceTravel.Destination(configuredSun.body(), configuredSun.center(),
                Math.max(0.001, sunRadius * sunScale), configuredSun.texture(), configuredSun.spin());
        double days = SpaceTravel.days(world, partialTick);
        String home = observer.body().location().getNamespace().equals(Constant.MOD_ID) ? observer.body().location().getPath() : "addon";
        Matrix3d frame = skyFrame(observer, world.getTimeOfDay(partialTick), sunBody);
        var bodies = new ArrayList<>(allBodies);
        bodies.removeIf(body -> body.body().equals(sunBody.body()));
        bodies.remove(observer);
        if (sunScale > 0) bodies.add(sunBody);
        bodies.sort(Comparator.comparingDouble((SpaceTravel.Destination body) ->
                body.center().distanceToSqr(observer.center())).reversed());
        List<Vec3> positions = new ArrayList<>();
        List<Double> radii = new ArrayList<>();
        List<Double> trueSizes = new ArrayList<>();
        for (var body : bodies) {
            trueSizes.add(SkyScale.trueDiameterDegrees(here, id(body), map));
            Vec3 position = apparentPosition(observer, body, frame);
            double radius = body.radius();
            if (body != sunBody) {
                double diameter = SkyScale.drawnDiameterDegrees(here, id(body), map, minimum, drama);
                if (!Double.isNaN(diameter)) radius = SkyScale.renderRadius(position.length(), diameter);
            }
            positions.add(position);
            radii.add(radius);
        }
        return new Scene(observer, home, sunBody, frame, bodies, positions, radii, trueSizes, days);
    }

    /** Addon ids stay namespaced so {@link SkyScale} never matches them. */
    private static String id(SpaceTravel.Destination body) {
        var location = body.body().location();
        return location.getNamespace().equals(Constant.MOD_ID) ? location.getPath() : location.toString();
    }

    static Matrix3d skyFrame(SpaceTravel.Destination observer, float timeOfDay) {
        return skyFrame(observer, timeOfDay, SUN);
    }

    static Matrix3d skyFrame(SpaceTravel.Destination observer, float timeOfDay, SpaceTravel.Destination star) {
        Vec3 sun = star.center().subtract(observer.center()).normalize();
        Matrix3d align = new Matrix3d().rotation(new Quaterniond().rotationTo(sun.x, sun.y, sun.z, 0, 1, 0));
        String name = observer.body().location().getNamespace().equals(Constant.MOD_ID) ? observer.body().location().getPath() : "addon";
        // Match each existing sky's sun path, so lighting, dust halos and lunar exposure remain aligned.
        double angle = timeOfDay * Math.PI * 2;
        Matrix3d daily = name.equals("moon") || name.equals("asteroid") || name.equals("jupiter")
                ? new Matrix3d().rotateZ(angle)
                // Vanilla's sun rises in the east; Galacticraft skies turn the other way.
                : name.equals("earth") ? new Matrix3d().rotateY(Math.PI / 2).rotateX(-angle)
                : new Matrix3d().rotateY(-Math.PI / 2).rotateX(-angle);
        return daily.mul(align);
    }

    static Vec3 apparentPosition(SpaceTravel.Destination observer, SpaceTravel.Destination body, Matrix3d frame) {
        Vec3 offset = body.center().subtract(observer.center());
        if (observer.body().location().equals(Constant.id("moon")) && body.body().location().equals(Constant.id("earth"))) {
            // The lunar surface is tidally locked; Earth's phase changes, but its position does not.
            return transform(new Matrix3d().rotateY(Math.toRadians(32)).rotateZ(Math.toRadians(46)),
                    new Vec3(0, offset.length(), 0));
        }
        return transform(frame, offset);
    }

    private static Vec3 transform(Matrix3d matrix, Vec3 value) {
        Vector3d result = matrix.transform(new Vector3d(value.x, value.y, value.z));
        return new Vec3(result.x, result.y, result.z);
    }
}

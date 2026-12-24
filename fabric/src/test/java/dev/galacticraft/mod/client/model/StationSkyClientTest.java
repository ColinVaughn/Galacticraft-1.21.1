package dev.galacticraft.mod.client.model;

import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.impl.universe.celestialbody.type.SatelliteType;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCCelestialBodies;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.Map;

public final class StationSkyClientTest implements ClientModInitializer {
    private static final String WORLD = "station-sky-" + System.currentTimeMillis();
    private int stage, ticks, timeout;
    private static final java.util.List<ResourceKey<dev.galacticraft.api.universe.celestialbody.CelestialBody<?, ?>>> PARENTS =
            java.util.List.of(GCCelestialBodies.EARTH, GCCelestialBodies.MARS, GCCelestialBodies.JUPITER);
    private int parent;
    private volatile ResourceKey<Level> station;
    private volatile net.minecraft.core.BlockPos stationPos;
    private Boolean bodyKnownOnJoin;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("galacticraft.station-sky.client-test")) return;
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        // Registered after Galacticraft's own listener, so this sees the same level state it did.
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, level) -> {
            if (stage == 6 && level.dimension().equals(station)) bodyKnownOnJoin = level.galacticraft$getCelestialBody() != null;
        });
    }

    private void tick(Minecraft client) {
        if (++timeout > 8000) throw new AssertionError("Station sky check timed out at stage " + stage + " on " + client.screen);
        // Reopening a world with custom dimensions asks for confirmation first; load it as it is.
        if (stage == 6 && client.screen != null && client.level == null) proceed(client.screen);
        if (stage >= 2 && client.screen instanceof PauseScreen) client.setScreen(null);
        if (client.getOverlay() != null) return;
        switch (stage) {
            case 0 -> {
                if (client.screen == null) return;
                org.lwjgl.glfw.GLFW.glfwHideWindow(client.getWindow().getWindow());
                org.lwjgl.glfw.GLFW.glfwSetWindowSize(client.getWindow().getWindow(), 1280, 720);
                client.options.renderDistance().set(4);
                client.options.pauseOnLostFocus = false;
                client.options.hideGui = true;
                client.options.fov().set(45);
                client.options.tutorialStep = TutorialSteps.NONE;
                client.createWorldOpenFlows().createFreshLevel(WORLD,
                        new LevelSettings("Station Sky Check", GameType.SPECTATOR, false, Difficulty.PEACEFUL,
                                true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(73, false, false),
                        registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                                .value().createWorldDimensions(), client.screen);
                stage = 1;
            }
            case 1 -> {
                if (client.player == null || client.getSingleplayerServer() == null || client.screen != null) return;
                client.options.setCameraType(CameraType.FIRST_PERSON);
                var server = client.getSingleplayerServer();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    var structure = server.getStructureManager().get(Constant.Structure.SPACE_STATION).orElseThrow();
                    var satellite = SatelliteType.registerSatellite(server, player, PARENTS.get(parent), structure,
                            server.registryAccess().registryOrThrow(AddonRegistries.CELESTIAL_BODY));
                    stationPos = satellite.config().getStationPos();
                    station = satellite.config().getWorld();
                });
                stage = 8;
                ticks = 0;
            }
            case 8 -> {
                // The new dimension type reaches the client a little after the station is created.
                if (station == null || ++ticks < 40) return;
                var server = client.getSingleplayerServer();
                server.execute(() -> server.getPlayerList().getPlayers().getFirst().teleportTo(server.getLevel(station),
                        stationPos.getX() - 40, stationPos.getY() + 6, stationPos.getZ() - 40, 58, -44));
                stage = 2;
                ticks = 0;
            }
            case 2, 6 -> {
                if (client.level == null || station == null || !client.level.dimension().equals(station) || client.screen != null) return;
                if (++ticks < 100) return;
                String name = PARENTS.get(parent).location().getPath() + (stage == 2 ? "-first-visit" : "-after-rejoin");
                if (ticks == 100) {
                    Screenshot.grab(client.gameDirectory, name + "-up.png", client.getMainRenderTarget(), ignored -> {});
                    client.player.setXRot(60);
                    client.player.xRotO = 60;
                    return;
                }
                if (ticks < 130) return;
                if (DimensionRenderingRegistry.getSkyRenderer(station) == null)
                    throw new AssertionError("Station has no sky renderer " + (stage == 2 ? "on its first visit" : "after rejoining on it"));
                int error = org.lwjgl.opengl.GL11.glGetError();
                if (error != org.lwjgl.opengl.GL11.GL_NO_ERROR) throw new AssertionError("Station sky GL error: " + error);
                Screenshot.grab(client.gameDirectory, name + "-down.png", client.getMainRenderTarget(), ignored -> {});
                checkPlanetBelow(client, name);
                if (stage == 2 && parent + 1 < PARENTS.size()) {
                    parent++;
                    station = null;
                    stage = 1;
                    return;
                }
                if (stage == 6) {
                    Constant.LOGGER.info("STATION SKY CLIENT CHECK PASSED (station body known when the level arrived: {})", bodyKnownOnJoin);
                    client.stop();
                    stage = 7;
                    return;
                }
                // Forget the sky attached on this visit, so rejoining has to attach it again.
                skyRenderers().remove(station);
                client.level.disconnect();
                client.disconnect(new TitleScreen());
                stage = 3;
            }
            case 3 -> {
                if (client.level != null || !(client.screen instanceof TitleScreen)) return;
                stage = 6;
                ticks = 0;
                client.createWorldOpenFlows().openWorld(WORLD, () -> client.setScreen(new TitleScreen()));
            }
            default -> { }
        }
    }

    /** Earth is mostly blue; Mars and Jupiter are both warmer. */
    private void checkPlanetBelow(Minecraft client, String name) {
        long red = 0, blue = 0;
        try (var image = Screenshot.takeScreenshot(client.getMainRenderTarget())) {
            for (int x = image.getWidth() / 3; x < image.getWidth() * 2 / 3; x += 8) {
                for (int y = image.getHeight() / 2; y < image.getHeight(); y += 8) {
                    int color = image.getPixelRGBA(x, y);
                    red += color & 255;
                    blue += color >> 16 & 255;
                }
            }
        }
        Constant.LOGGER.info("STATION SKY {} below: red {} blue {}", name, red, blue);
        if (red + blue == 0 || red < blue != PARENTS.get(parent).equals(GCCelestialBodies.EARTH))
            throw new AssertionError("Wrong planet below " + name + ": red " + red + ", blue " + blue);
    }

    private static void proceed(net.minecraft.client.gui.screens.Screen screen) {
        for (var child : screen.children()) {
            if (child instanceof net.minecraft.client.gui.components.Button button
                    && button.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents text
                    && java.util.Set.of("selectWorld.backupJoinSkipButton", "gui.proceed", "gui.yes").contains(text.getKey())) {
                button.onPress();
                return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceKey<Level>, ?> skyRenderers() {
        try {
            var field = Class.forName("net.fabricmc.fabric.impl.client.rendering.DimensionRenderingRegistryImpl").getDeclaredField("SKY_RENDERERS");
            field.setAccessible(true);
            return (Map<ResourceKey<Level>, ?>) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot reach Fabric's sky renderer table", exception);
        }
    }
}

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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.SpaceflightTransition;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.mercury.CalorisSentinelEntity;
import dev.galacticraft.mod.world.biome.GCBiomes;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.mercury.MercurySun;
import dev.galacticraft.mod.world.gen.feature.CalorisVaultFeature;
import dev.galacticraft.mod.world.gen.mercury.MercuryLandforms;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Run with {@code gradlew :fabric:runClient -PmercuryClientTest -Prei=false -Pastrocraft=false}. */
public final class MercuryClientTest implements ClientModInitializer {
    private static final long DAY = 96000L;

    private record Shot(String name, Vec3 eye, Vec3 target, double dayFraction, int holdTicks, Consumer<ServerLevel> setup) {
    }

    private final List<Shot> shots = new ArrayList<>();
    private final List<String> failures = java.util.Collections.synchronizedList(new ArrayList<>());
    private int stage, shot, ticks, timeout;
    private MercuryLandforms.Site basin, crater, chaos;
    private volatile BlockPos vault;
    private volatile int vaultFloor;
    private boolean sawBeam, beamNow;
    private final List<BlockPos> sunTestBlocks = new ArrayList<>();
    private BlockPos shadedIce;

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("galacticraft.mercury.client-test")) ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (++timeout > 16000) throw new AssertionError("Mercury check timed out in stage " + stage + ", shot " + shot);
        if (stage >= 2 && client.screen instanceof PauseScreen) client.setScreen(null);
        if (client.getOverlay() != null || SpaceflightTransition.isActive()) return;
        if (stage == 0) {
            if (client.screen == null) return;
            stage = 1;
            org.lwjgl.glfw.GLFW.glfwHideWindow(client.getWindow().getWindow());
            org.lwjgl.glfw.GLFW.glfwSetWindowSize(client.getWindow().getWindow(), 1280, 720);
            client.options.renderDistance().set(14);
            client.options.simulationDistance().set(12);
            client.options.particles().set(ParticleStatus.ALL);
            client.options.pauseOnLostFocus = false;
            client.options.hideGui = true;
            client.options.tutorialStep = TutorialSteps.NONE;
            client.createWorldOpenFlows().createFreshLevel("mercury-" + System.currentTimeMillis(),
                    new LevelSettings("Mercury Check", GameType.SURVIVAL, false, Difficulty.NORMAL,
                            true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(73, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions(), client.screen);
            return;
        }
        if (client.player == null || client.level == null || client.getSingleplayerServer() == null) return;
        if (stage == 1) {
            if (client.screen != null) return;
            client.options.setCameraType(CameraType.FIRST_PERSON);
            ServerLevel mercury = client.getSingleplayerServer().getLevel(GCDimensions.MERCURY);
            if (mercury == null) throw new AssertionError("The integrated server has no Mercury");
            MercuryLandforms field = MercuryLandforms.forLevel(mercury);
            this.basin = field.calorisAt(0, 0);
            this.chaos = field.chaosAt(0, 0);
            this.crater = nearestCrater(field);
            BlockPos center = CalorisVaultFeature.center(field, basin.cx(), basin.cz());
            this.vault = center;
            Constant.LOGGER.info("MERCURY CLIENT TEST basin {} chaos {} crater {}", basin, chaos, crater);
            planShots();
            stage = 2;
            goTo(client, shots.get(0));
            return;
        }
        if (stage != 2) return;

        Shot current = shots.get(shot);
        if (!client.level.dimension().equals(GCDimensions.MERCURY) || client.screen != null) return;
        if (client.player.position().distanceTo(current.eye.subtract(0, client.player.getEyeHeight(), 0)) > 2.0) return;
        aim(client, current);
        if (current.name.startsWith("sentinel")) {
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            watchSentinel(client);
            client.getSingleplayerServer().execute(() -> client.getSingleplayerServer().getPlayerList().getPlayers().getFirst().clearFire());
        }
        if (++ticks < current.holdTicks) return;

        if (current.name.equals("sentinel-beam") && !beamNow && ticks < current.holdTicks + 600) return;
        Screenshot.grab(client.gameDirectory, "mercury-" + current.name + ".png", client.getMainRenderTarget(), ignored -> {});
        Constant.LOGGER.info("MERCURY SHOT {}", current.name);
        if (current.name.equals("cold-trap")) checkSunEffects(client);
        if (++shot < shots.size()) {
            ticks = 0;
            goTo(client, shots.get(shot));
            return;
        }
        if (!sawBeam) failures.add("the Caloris Sentinel never fired its beam");
        if (!failures.isEmpty()) throw new AssertionError("Mercury check failed: " + String.join("; ", failures));
        Constant.LOGGER.info("MERCURY CLIENT CHECK PASSED");
        client.stop();
        stage = 3;
    }

    private static MercuryLandforms.Site nearestCrater(MercuryLandforms field) {
        MercuryLandforms.Site best = null;
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                MercuryLandforms.Site site = field.crater(x, z);
                if (site != null && (best == null || Math.hypot(site.cx(), site.cz()) < Math.hypot(best.cx(), best.cz()))) best = site;
            }
        }
        if (best == null) throw new AssertionError("No cold trap within four crater cells");
        return best;
    }

    private void planShots() {
        Vec3 chaosEye = new Vec3(chaos.cx() - 70, 125, chaos.cz() - 70);
        shots.add(new Shot("chaotic-terrain", chaosEye, new Vec3(chaos.cx() + 40, 70, chaos.cz() + 40), 0.18, 300, level -> {}));
        // Galacticraft suns rise in the west (-x).
        Vec3 dawnEye = new Vec3(chaos.cx() + 60, 120, chaos.cz());
        Vec3 east = dawnEye.add(-200, 40, 0);
        shots.add(new Shot("false-sunrise", dawnEye, east, 0.009, 80, level -> {}));
        shots.add(new Shot("sun-sinks-back", dawnEye, east, 0.0286, 60, level -> {}));
        shots.add(new Shot("sun-rises-again", dawnEye, east.add(0, 30, 0), 0.06, 60, level -> {}));

        double rimR = crater.radius() * 0.98;
        Vec3 craterEye = new Vec3(crater.cx() - rimR, crater.rimY() + 12, crater.cz());
        shots.add(new Shot("cold-trap", craterEye, new Vec3(crater.cx() + 10, crater.floorY(), crater.cz()), 0.25, 240, this::placeSunTest));

        Vec3 basinEye = new Vec3(basin.cx() - basin.radius() * 1.08, 175, basin.cz() - basin.radius() * 0.25);
        shots.add(new Shot("caloris-basin", basinEye, new Vec3(basin.cx(), basin.floorY(), basin.cz()), 0.2, 340, level -> {}));
        shots.add(new Shot("vault-plaza", new Vec3(vault.getX() - 18, basin.floorY() + 14, vault.getZ() - 18),
                new Vec3(vault.getX(), basin.floorY() + 2, vault.getZ()), 0.2, 260, level -> this.vaultFloor = findVaultFloor(level)));
        shots.add(new Shot("creatures", new Vec3(basin.cx() + 120, basin.floorY() + 6, basin.cz() + 120),
                new Vec3(basin.cx() + 128, basin.floorY() + 2, basin.cz() + 128), 0.48, 160, this::spawnCreatures));
        shots.add(new Shot("sentinel-awake", null, null, 0.2, 120, level -> {}));
        shots.add(new Shot("sentinel-beam", null, null, 0.2, 60, level -> {}));
    }

    private void goTo(Minecraft client, Shot requested) {
        if (requested.eye == null) {
            Vec3 eye = new Vec3(vault.getX() - 8.5, vaultFloor + 3.6, vault.getZ() - 8.5);
            Vec3 target = new Vec3(vault.getX() + 0.5, vaultFloor + 2.5, vault.getZ() + 0.5);
            requested = new Shot(requested.name, eye, target, requested.dayFraction, requested.holdTicks, requested.setup);
            this.shots.set(this.shot, requested);
        }
        Shot shot = requested;
        client.getSingleplayerServer().execute(() -> {
            ServerLevel mercury = client.getSingleplayerServer().getLevel(GCDimensions.MERCURY);
            mercury.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, mercury.getServer());
            mercury.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, mercury.getServer());
            mercury.setDayTime(Math.round(shot.dayFraction * DAY));
            ServerPlayer player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.getAbilities().invulnerable = true;
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            Vec3 eye = shot.eye;
            shot.setup.accept(mercury);
            player.teleportTo(mercury, eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        });
    }

    /** Server-side rotations don't reach the client, so this runs every tick. */
    private static void aim(Minecraft client, Shot shot) {
        Vec3 d = shot.target.subtract(shot.eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        client.player.setYRot(yaw);
        client.player.setXRot(pitch);
        client.player.yRotO = yaw;
        client.player.xRotO = pitch;
        client.player.setDeltaMovement(Vec3.ZERO);
    }

    private int findVaultFloor(ServerLevel level) {
        int surface = surfaceY(level, vault.getX(), vault.getZ());
        int bricks = 0, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -32; dx <= 32; dx++) {
            for (int dz = -32; dz <= 32; dz++) {
                for (int y = surface - 60; y <= surface + 6; y++) {
                    m.set(vault.getX() + dx, y, vault.getZ() + dz);
                    var state = level.getBlockState(m);
                    if (state.is(GCBlocks.BOSS_SPAWNER)) {
                        Constant.LOGGER.info("MERCURY VAULT spawner at {} (expected column {}, surface {})", m, vault, surface);
                        this.vault = new BlockPos(m.getX(), 0, m.getZ());
                        return m.getY() - 1;
                    }
                    if (state.is(GCBlocks.CALORIS_VAULT_BRICKS)) {
                        bricks++;
                        minY = Math.min(minY, y);
                        maxY = Math.max(maxY, y);
                    }
                }
            }
        }
        Constant.LOGGER.info("MERCURY VAULT no spawner near {} (surface {}): {} vault bricks between y {} and {}", vault, surface, bricks, minY, maxY);
        failures.add("no boss spawner under the Caloris vault plaza");
        return surface - 25;
    }

    /** Loads the chunk first: an unloaded chunk reports the bottom of the world. */
    private static int surfaceY(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
    }

    private void placeSunTest(ServerLevel level) {
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(600, level.getServer());
        int x = (int) Math.floor(crater.cx() - crater.radius() * 1.6), z = (int) Math.floor(crater.cz());
        for (int i = 0; i < 6; i++) {
            BlockPos column = new BlockPos(x + i * 2, 0, z);
            BlockPos top = column.atY(surfaceY(level, column.getX(), column.getZ()));
            level.setBlockAndUpdate(top, (i & 1) == 0 ? GCBlocks.HOLLOW_DEPOSIT.defaultBlockState() : GCBlocks.POLAR_ICE.defaultBlockState());
            sunTestBlocks.add(top);
        }
        BlockPos floor = BlockPos.containing(crater.cx(), 0, crater.cz());
        this.shadedIce = floor.atY(surfaceY(level, floor.getX(), floor.getZ()));
        level.setBlockAndUpdate(this.shadedIce, GCBlocks.POLAR_ICE.defaultBlockState());

        int floorC = MercurySun.celsiusAt(level, this.shadedIce.above());
        Constant.LOGGER.info("MERCURY NOON: cold-trap floor {} C ({})", floorC, level.getBiome(this.shadedIce.above()).unwrapKey().orElseThrow().location());
        if (floorC != MercurySun.COLD_TRAP_CELSIUS) failures.add("the cold-trap floor is " + floorC + " C, not shadowed");
    }

    private void checkSunEffects(Minecraft client) {
        client.getSingleplayerServer().execute(() -> {
            ServerLevel level = client.getSingleplayerServer().getLevel(GCDimensions.MERCURY);
            // Measured after the hold, once freshly generated chunks have skylight.
            int openC = MercurySun.celsiusAt(level, sunTestBlocks.getFirst().above(2));
            Constant.LOGGER.info("MERCURY NOON: open ground {} C", openC);
            if (openC < MercurySun.LETHAL_CELSIUS) failures.add("open ground at noon is only " + openC + " C");
            int left = 0;
            for (BlockPos pos : sunTestBlocks) {
                if (level.getBlockState(pos).is(GCBlocks.HOLLOW_DEPOSIT) || level.getBlockState(pos).is(GCBlocks.POLAR_ICE)) left++;
            }
            Constant.LOGGER.info("MERCURY SUN: {} of {} exposed volatile blocks left after noon; shaded ice {}", left, sunTestBlocks.size(),
                    level.getBlockState(shadedIce).getBlock());
            if (left > 1) failures.add(left + " exposed hollow/ice blocks survived the noon sun");
            if (!level.getBlockState(shadedIce).is(GCBlocks.POLAR_ICE)) failures.add("polar ice on the cold-trap floor sublimated");
            if (!level.getBiome(shadedIce.above()).is(GCBiomes.Mercury.MERCURY_COLD_TRAP)) failures.add("the crater floor is not in the cold-trap biome");
            level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(3, level.getServer());
        });
    }

    private void spawnCreatures(ServerLevel level) {
        BlockPos at = BlockPos.containing(basin.cx() + 128, 0, basin.cz() + 128);
        int y = surfaceY(level, at.getX(), at.getZ());
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 2; dz <= 6; dz++) {
                for (int dy = -2; dy <= 0; dy++) level.setBlockAndUpdate(at.offset(dx, y + dy - 1, dz), Blocks.LAVA.defaultBlockState());
            }
        }
        spawn(level, GCEntityTypes.MAGMA_EEL, at.getX() + 0.5, y - 2.0, at.getZ() + 4.5);
        for (int i = 0; i < 3; i++) spawn(level, GCEntityTypes.DUSK_SKITTER, at.getX() - 2.5 + i * 2.2, y, at.getZ() - 1.5 + (i & 1));
    }

    private static void spawn(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, double x, double y, double z) {
        var mob = type.create(level);
        if (mob == null) return;
        mob.moveTo(x, y, z, 200.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null);
        mob.setPersistenceRequired();
        mob.setNoAi(type == GCEntityTypes.DUSK_SKITTER);
        level.addFreshEntity(mob);
    }

    private void watchSentinel(Minecraft client) {
        beamNow = false;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof CalorisSentinelEntity sentinel && sentinel.action() == CalorisSentinelEntity.BEAM && sentinel.actionTicks() > 8) {
                sawBeam = true;
                beamNow = true;
            }
        }
    }
}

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

package dev.galacticraft.test.compat.client;

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.content.GCCelestialBodies;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.vehicle.AutomaticLanderEntity;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.content.item.OxygenTankItem;
import dev.galacticraft.mod.network.c2s.PlanetTeleportPayload;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;

import java.util.function.Supplier;

/** Issue #26: a survival player picks Mars on the planet map and rides the landing balloons down. */
public final class MarsLandingScenario implements ClientScenario {
    private int stage, wait;
    private ServerPlayer rider;
    private AutomaticLanderEntity balloons;
    private float deepestFall, lastHealth;
    private String fallDamage;

    @Override
    public GameType gameType() {
        return GameType.SURVIVAL;
    }

    @Override
    public boolean tick(Minecraft client, int ticks) {
        MinecraftServer server = client.getSingleplayerServer();
        switch (stage) {
            case 0 -> {
                onServer(client, () -> {
                    // Otherwise a death parks the client on the death screen, where scenarios stop ticking.
                    server.getGameRules().getRule(GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(true, server);
                    var player = player(server);
                    var gear = player.galacticraft$getGearInv();
                    gear.setItem(GCAccessorySlots.OXYGEN_MASK_SLOT, new ItemStack(GCItems.OXYGEN_MASK));
                    gear.setItem(GCAccessorySlots.OXYGEN_GEAR_SLOT, new ItemStack(GCItems.OXYGEN_GEAR));
                    gear.setItem(GCAccessorySlots.OXYGEN_TANK_1_SLOT, OxygenTankItem.getFullTank(GCItems.MEDIUM_OXYGEN_TANK));
                    gear.setItem(GCAccessorySlots.OXYGEN_TANK_2_SLOT, OxygenTankItem.getFullTank(GCItems.MEDIUM_OXYGEN_TANK));
                    player.galacticraft$openCelestialScreen(null);
                    return null;
                });
                NetworkManager.sendToServer(new PlanetTeleportPayload(GCCelestialBodies.MARS.location()));
                next(1);
            }
            case 1 -> {
                Boolean boarded = onServer(client, () -> {
                    var player = player(server);
                    if (!player.level().dimension().equals(GCDimensions.MARS)) return false;
                    check(player.getVehicle() instanceof AutomaticLanderEntity lander && lander.getType() == GCEntityTypes.LANDING_BALLOONS,
                            "arrived on Mars without the landing balloons, riding " + player.getVehicle());
                    rider = player;
                    balloons = (AutomaticLanderEntity) player.getVehicle();
                    lastHealth = player.getHealth();
                    return true;
                });
                if (!boarded) {
                    check(++wait < 600, "never arrived on Mars");
                    return false;
                }
                next(2);
            }
            case 2 -> {
                Boolean settled = onServer(client, () -> {
                    sampleRider();
                    if (rider.isDeadOrDying() || deaths(server) > 0) {
                        throw new AssertionError("the rider died landing on Mars after a " + deepestFall + "-block balloon descent: "
                                + (fallDamage != null ? fallDamage : rider.getCombatTracker().getDeathMessage().getString()));
                    }
                    check(!balloons.isRemoved(), "the landing balloons vanished");
                    deepestFall = Math.max(deepestFall, balloons.fallDistance);
                    return balloons.onGround() && balloons.bounces() == 14;
                });
                if (!settled) {
                    check(++wait < 2400, "the landing balloons never settled");
                    return false;
                }
                check(fallDamage == null, "the rider took fall damage riding the balloons: " + fallDamage);
                check(deepestFall > 100, "the balloons only fell " + deepestFall + " blocks");
                next(3);
            }
            case 3 -> {
                if (++wait < 10) return false;
                Screenshot.grab(client.gameDirectory, "mars-balloons-landed.png", client.getMainRenderTarget(), ignored -> {});
                ClientScenarios.LOGGER.info("Landed on Mars with {} health after a {}-block balloon fall", lastHealth, deepestFall);
                return true;
            }
            default -> { }
        }
        return false;
    }

    private void sampleRider() {
        float health = rider.getHealth();
        if (health < lastHealth) {
            DamageSource source = rider.getLastDamageSource();
            String hit = (lastHealth - health) + " from " + (source == null ? "an unknown source" : source.getMsgId());
            if (source != null && source.is(DamageTypeTags.IS_FALL)) {
                fallDamage = fallDamage == null ? hit : fallDamage + ", " + hit;
            } else {
                ClientScenarios.LOGGER.info("Rider took {}, not counted as a fall", hit);
            }
        }
        lastHealth = health;
    }

    private void next(int stage) {
        this.stage = stage;
        this.wait = 0;
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static int deaths(MinecraftServer server) {
        return player(server).getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
    }

    private static <T> T onServer(Minecraft client, Supplier<T> task) {
        return client.getSingleplayerServer().submit(task).join();
    }

    private static void check(boolean condition, String failure) {
        if (!condition) throw new AssertionError(failure);
    }
}

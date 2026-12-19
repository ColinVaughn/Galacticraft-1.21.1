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

import com.mojang.authlib.GameProfile;
import dev.architectury.networking.NetworkManager;
import dev.galacticraft.api.accessor.SatelliteAccessor;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.api.satellite.SatelliteOwnershipData;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.impl.network.s2c.UpdateSatellitePayload;
import dev.galacticraft.impl.universe.celestialbody.type.SatelliteType;
import dev.galacticraft.impl.universe.position.config.SatelliteConfig;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.attachments.GCServerPlayer;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.client.gui.screen.ingame.CelestialSelectionScreen;
import dev.galacticraft.mod.content.GCCelestialBodies;
import dev.galacticraft.mod.content.block.entity.ParachestBlockEntity;
import dev.galacticraft.mod.content.entity.ParachestEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketCargoLogic;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.network.c2s.SatelliteUpdatePayload;
import dev.galacticraft.mod.screen.ParachestMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/** NeoForge forbids a test class in the screen's own package, so the screen's state is read through reflection. */
public final class StationScenario implements ClientScenario {
    private static final long FUEL = 45_740;
    private int stage, wait;
    private volatile ResourceLocation ownId, rivalId;
    private volatile BlockPos anchor;
    private CelestialSelectionScreen screen;
    private Vec3 release;
    private BlockPos landing;
    private int serverChestSize, serverMenuSlots;

    @Override
    public boolean tick(Minecraft client, int ticks) {
        switch (stage) {
            case 0 -> {
                var server = client.getSingleplayerServer();
                onServer(client, () -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    var structure = server.getStructureManager().get(Constant.Structure.SPACE_STATION).orElseThrow();
                    var bodies = server.registryAccess().registryOrThrow(AddonRegistries.CELESTIAL_BODY);
                    var own = SatelliteType.registerSatellite(server, player, GCCelestialBodies.EARTH, structure, bodies);
                    var rivalPlayer = new ServerPlayer(server, server.overworld(), new GameProfile(UUID.randomUUID(), "Rival"), ClientInformation.createDefault());
                    var rival = SatelliteType.registerSatellite(server, rivalPlayer, GCCelestialBodies.EARTH, structure, bodies);
                    rival.config().setOwnershipData(SatelliteOwnershipData.create(rivalPlayer.getUUID(), "Rival", new LinkedList<>(List.of(player.getUUID())), false));
                    NetworkManager.sendToPlayers(server.getPlayerList().getPlayers(), new UpdateSatellitePayload(rival.config()));
                    anchor = own.config().getStationPos();
                    rivalId = rival.config().getId();
                    ownId = own.config().getId();
                    return null;
                });
                next(1);
            }
            case 1 -> {
                // The new stations reach the client a little later.
                if (++wait < 40) return false;
                openScreen(client);
                // Picked from the map: nothing in the owner list has been clicked.
                select(client, ownId);
                var own = selected();
                this.screen.mouseClicked(this.screen.width / 2.0, lhs() + 5, 0);
                check(selected() == own, "clicking Rename deselected the station");
                check(renaming(), "clicking Rename on our own station did not open the rename dialog");

                for (char c : "Alpha Base".toCharArray()) this.screen.charTyped(c, 0);
                this.screen.mouseClicked(lhs() + 200, this.screen.height - lhs() - 20, 0);
                check(selected() == own && renaming(), "a click outside the rename dialog dropped it");
                // Apply
                this.screen.mouseClicked(this.screen.width / 2.0 - 90 + 17 + 30, this.screen.height / 2.0 - 38 + 59 + 6, 0);
                check(!renaming(), "Apply did not close the rename dialog");
                client.setScreen(null);
                next(2);
            }
            case 2 -> {
                if (!"Alpha Base".equals(onServer(client, () -> serverStation(client, ownId).getCustomName()))) {
                    check(++wait < 100, "the new name never reached the server");
                    return false;
                }
                NetworkManager.sendToServer(new SatelliteUpdatePayload(rivalId, "Hijacked"));
                next(3);
            }
            case 3 -> {
                if (++wait < 20) return false;
                check(!"Hijacked".equals(onServer(client, () -> serverStation(client, rivalId).getCustomName())), "a forged packet renamed someone else's station");
                check("Alpha Base".equals(clientStation(client, ownId).config().getCustomName()), "the client never heard about the new name");

                openScreen(client);
                select(client, ownId);
                for (int row = 0; row < 2; row++) {
                    this.screen.mouseClicked(rhs() - 60, lhs() + 56 + row * 14, 0);
                    var picked = selected();
                    check(picked != null && picked.isSatellite(), "owner-list row " + row + " deselected the station");
                    String owner = ((SatelliteConfig) picked.config()).getOwnershipData().username();
                    check(owner.equals(stationOwner()), "row " + row + " shows " + stationOwner() + " but selected " + owner + "'s station");
                    if (!owner.equals("Rival")) continue;
                    this.screen.mouseClicked(this.screen.width / 2.0, lhs() + 5, 0);
                    check(selected() == picked, "clicking Rename on someone else's station deselected it");
                    check(!renaming(), "the rename dialog opened for someone else's station");
                }

                var server = client.getSingleplayerServer();
                onServer(client, () -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    player.getInventory().clearContent();
                    var stored = GCServerPlayer.get(player);
                    // Less than a full row of cargo gives a parachest with no cargo rows, which hid #29.
                    var hold = NonNullList.withSize(RocketCargoLogic.storageSlots(1, 3) + 2, ItemStack.EMPTY);
                    hold.set(0, new ItemStack(Items.DIAMOND, 5));
                    stored.setRocketStacks(hold);
                    stored.setLaunchpadStack(new ItemStack(GCBlocks.ROCKET_LAUNCH_PAD, 9));
                    ItemStack rocket = GCItems.ROCKET.getDefaultInstance();
                    rocket.set(GCDataComponents.ROCKET_FUEL, FUEL);
                    stored.finishReturnInventory(rocket);
                    player.galacticraft$openCelestialScreen(null);
                    return null;
                });
                select(client, ownId);
                this.screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
                next(4);
            }
            case 4 -> {
                var station = clientStation(client, ownId).config().getWorld();
                if (!client.level.dimension().equals(station)) {
                    check(++wait < 400, "never arrived at the station");
                    return false;
                }
                var server = client.getSingleplayerServer();
                Vec3 found = onServer(client, () -> {
                    var level = server.getLevel(station);
                    var player = server.getPlayerList().getPlayers().getFirst();
                    check(!player.getInventory().hasAnyMatching(stack -> stack.is(GCItems.ROCKET)), "the rocket went straight into the inventory");
                    var chests = level.getEntitiesOfClass(ParachestEntity.class, new AABB(anchor).inflate(20, 60, 20));
                    return chests.isEmpty() ? null : chests.getFirst().position();
                });
                // The arrival chunk's entities only become visible once it finishes loading.
                if (found == null) {
                    check(++wait < 500, "no parachest is falling over the station");
                    return false;
                }
                release = found.subtract(anchor.getX(), anchor.getY(), anchor.getZ());
                check(Math.abs(release.x - 1.5) < 0.01 && Math.abs(release.z - 1.5) < 0.01 && release.y > 1 && release.y <= 27.01,
                        "the parachest is falling at " + release + " from the station anchor, not over the landing bay");
                client.player.setYRot(130);
                client.player.setXRot(20);
                next(5);
            }
            case 5 -> {
                ++wait;
                var server = client.getSingleplayerServer();
                var station = clientStation(client, ownId).config().getWorld();
                landing = anchor.offset(1, 1, 1);
                String result = onServer(client, () -> {
                    var level = server.getLevel(station);
                    if (!level.getBlockState(landing).is(GCBlocks.PARACHEST)) return null;
                    var chest = (ParachestBlockEntity) level.getBlockEntity(landing);
                    ItemStack rocket = chest.getItems().stream().filter(stack -> stack.is(GCItems.ROCKET)).findFirst().orElse(ItemStack.EMPTY);
                    if (rocket.getOrDefault(GCDataComponents.ROCKET_FUEL, 0L) != FUEL) return "the landed parachest has no fueled rocket";
                    if (chest.getItems().stream().noneMatch(stack -> stack.is(Items.DIAMOND) && stack.getCount() == 5)) return "the landed parachest lost the hold";
                    if (chest.getItems().stream().noneMatch(stack -> stack.is(GCBlocks.ROCKET_LAUNCH_PAD.asItem()) && stack.getCount() == 9)) return "the landed parachest lost the launch pad";
                    return "";
                });
                if (result == null) {
                    check(wait < 200, "the parachest released at " + release + " never landed in the bay");
                    return false;
                }
                check(result.isEmpty(), result);
                next(6);
            }
            case 6 -> {
                if (++wait < 10) return false;
                Screenshot.grab(client.gameDirectory, "station-parachest-landed.png", client.getMainRenderTarget(), ignored -> {});
                ClientScenarios.LOGGER.info("Station parachest released at {} from the station anchor", release);
                var server = client.getSingleplayerServer();
                var station = clientStation(client, ownId).config().getWorld();
                int[] sizes = onServer(client, () -> {
                    var level = server.getLevel(station);
                    var player = server.getPlayerList().getPlayers().getFirst();
                    level.getBlockState(landing).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(landing), Direction.UP, landing, false));
                    var chest = (ParachestBlockEntity) level.getBlockEntity(landing);
                    return new int[]{chest.getContainerSize(), player.containerMenu.slots.size()};
                });
                serverChestSize = sizes[0];
                serverMenuSlots = sizes[1];
                next(7);
            }
            case 7 -> {
                if (!(client.player.containerMenu instanceof ParachestMenu menu)) {
                    check(++wait < 100, "opening the landed parachest never opened its menu on the client");
                    return false;
                }
                int clientChestSize = ((Container) client.level.getBlockEntity(landing)).getContainerSize();
                check(clientChestSize == serverChestSize, "the client's parachest has " + clientChestSize + " slots, the server's " + serverChestSize);
                check(menu.slots.size() == serverMenuSlots, "the client's parachest menu has " + menu.slots.size() + " slots, the server's " + serverMenuSlots);
                check(menu.slots.stream().anyMatch(slot -> slot.container == menu.getContainer() && slot.getItem().is(Items.DIAMOND)),
                        "the hold never showed up in the client's parachest menu");
                ClientScenarios.LOGGER.info("Station parachest opened: {} chest slots, {} menu slots on both sides", clientChestSize, menu.slots.size());
                client.player.closeContainer();
                return true;
            }
            default -> { }
        }
        return false;
    }

    @Override
    public boolean ticksOver(Screen screen) {
        return stage == 7 && screen instanceof AbstractContainerScreen<?>;
    }

    private void next(int stage) {
        this.stage = stage;
        this.wait = 0;
    }

    private void openScreen(Minecraft client) {
        this.screen = new CelestialSelectionScreen(false, null, true, null);
        client.setScreen(this.screen);
    }

    private void select(Minecraft client, ResourceLocation id) {
        set("selectedBody", clientStation(client, id));
        set("selectionState", selectionState("SELECTED"));
        set("selectedStationOwner", "");
    }

    private CelestialBody<?, ?> selected() { return (CelestialBody<?, ?>) get("selectedBody"); }
    private boolean renaming() { return (boolean) get("renamingSpaceStation"); }
    private String stationOwner() { return (String) get("selectedStationOwner"); }
    private int lhs() { return (int) get("LHS"); }
    private int rhs() { return (int) get("RHS"); }

    private Object get(String name) {
        try {
            return field(name).get(this.screen);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void set(String name, Object value) {
        try {
            field(name).set(this.screen, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static Field field(String name) throws NoSuchFieldException {
        for (Class<?> type = CelestialSelectionScreen.class; type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object selectionState(String name) {
        try {
            return Enum.valueOf((Class) Class.forName(CelestialSelectionScreen.class.getPackageName() + ".CelestialScreen$EnumSelection"), name);
        } catch (ClassNotFoundException e) {
            throw new AssertionError(e);
        }
    }

    private static CelestialBody<SatelliteConfig, SatelliteType> clientStation(Minecraft client, ResourceLocation id) {
        return ((SatelliteAccessor) client.getConnection()).galacticraft$getSatellites().get(id);
    }

    private static SatelliteConfig serverStation(Minecraft client, ResourceLocation id) {
        return ((SatelliteAccessor) client.getSingleplayerServer()).galacticraft$getSatellites().get(id).config();
    }

    private static <T> T onServer(Minecraft client, Supplier<T> task) {
        return client.getSingleplayerServer().submit(task).join();
    }

    private static void check(boolean condition, String failure) {
        if (!condition) throw new AssertionError(failure);
    }
}

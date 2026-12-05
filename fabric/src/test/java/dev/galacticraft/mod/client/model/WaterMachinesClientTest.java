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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.machinelib.api.block.MachineBlock;
import dev.galacticraft.mod.client.gui.screen.ingame.GasProcessingScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.MoistureCondenserScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.WaterPumpScreen;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.entity.machine.MoistureCondenserBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.WaterElectrolyzerBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.WaterPumpBlockEntity;
import dev.galacticraft.mod.content.item.GCItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.material.Fluids;
import org.slf4j.LoggerFactory;

public final class WaterMachinesClientTest implements ClientModInitializer {
    private static final BlockPos PUMP = new BlockPos(0, 65, 0), CONDENSER = new BlockPos(2, 65, 0), ELECTROLYZER = new BlockPos(4, 65, 0);
    private boolean opened, placed, cameraSet;
    private int ticks;
    private volatile ArmorStand camera;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("galacticraft.water-machines.client-test")) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getOverlay() != null) return;
            if (!opened && client.screen != null) {
                opened = true;
                client.options.renderDistance().set(4);
                client.options.pauseOnLostFocus = false;
                client.options.guiScale().set(3);
                client.createWorldOpenFlows().createFreshLevel("water-machines-" + System.currentTimeMillis(),
                        new LevelSettings("Water Machine Check", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                                true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(23, false, false),
                        registry -> registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                                .value().createWorldDimensions(), client.screen);
                return;
            }
            if (client.level == null || client.player == null || client.getSingleplayerServer() == null) return;
            if (!placed) {
                if (client.screen != null) return;
                placed = true;
                client.getSingleplayerServer().execute(() -> place(client));
                return;
            }
            if (camera == null || client.level.getEntity(camera.getId()) == null || client.level.getBlockEntity(ELECTROLYZER) == null) return;
            if (!cameraSet) {
                client.setCameraEntity(client.level.getEntity(camera.getId()));
                client.options.setCameraType(CameraType.FIRST_PERSON);
                client.options.hideGui = true;
                client.mouseHandler.releaseMouse();
                cameraSet = true;
            }
            ticks++;
            if (ticks == 40) {
                for (BlockPos pos : new BlockPos[]{PUMP, CONDENSER, ELECTROLYZER}) {
                    var state = client.level.getBlockState(pos);
                    require(state.getValue(MachineBlock.ACTIVE), state.getBlock() + " is not running: " + state);
                }
                capture(client, "water-machines-front.png");
            }
            if (ticks == 44) capture(client, "water-machines-front-later.png");
            // The camera stand's eye sits ~1.8 above its feet.
            if (ticks == 46) client.getCameraEntity().moveTo(ELECTROLYZER.getX() + 1.1, 64.75, -0.9, 23.2F, 33);
            if (ticks == 50) capture(client, "water-electrolyzer-closeup.png");
            if (ticks == 52) client.getCameraEntity().moveTo(CONDENSER.getX() + 1.1, 64.75, -0.9, 23.2F, 33);
            if (ticks == 56) capture(client, "moisture-condenser-closeup.png");
            if (ticks == 58) client.getCameraEntity().moveTo(PUMP.getX() + 1.1, 64.9, -0.9, 23.2F, 30);
            if (ticks == 62) capture(client, "water-pump-closeup.png");
            if (ticks == 65) capture(client, "water-pump-closeup-later.png");
            if (ticks == 72) {
                client.options.hideGui = false;
                client.setCameraEntity(client.player);
                open(client, PUMP);
            }
            if (ticks == 92) {
                require(client.screen instanceof WaterPumpScreen, "Water pump screen did not open: " + client.screen);
                capture(client, "water-pump-gui.png");
                client.player.closeContainer();
                open(client, CONDENSER);
            }
            if (ticks == 112) {
                require(client.screen instanceof MoistureCondenserScreen, "Condenser screen did not open: " + client.screen);
                capture(client, "moisture-condenser-gui.png");
                client.player.closeContainer();
                // Empty, so the screen shows its longest status ("Not Enough Water") for the overlap check.
                client.getSingleplayerServer().execute(() -> ((WaterElectrolyzerBlockEntity) client.getSingleplayerServer().overworld()
                        .getBlockEntity(ELECTROLYZER)).fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK).set(Fluids.EMPTY, 0));
                open(client, ELECTROLYZER);
            }
            if (ticks == 132) {
                require(client.screen instanceof GasProcessingScreen<?>, "Electrolyzer screen did not open: " + client.screen);
                capture(client, "water-electrolyzer-gui.png");
                LoggerFactory.getLogger("WaterMachinesClientTest").info("WATER MACHINE CLIENT CHECK PASSED: running models, item forms, screens");
            }
            if (ticks == 140) client.stop();
        });
    }

    private void place(Minecraft client) {
        var server = client.getSingleplayerServer();
        var player = server.getPlayerList().getPlayers().getFirst();
        var level = player.serverLevel();
        player.teleportTo(2.5, 65, -2.5);
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        for (BlockPos pos : BlockPos.betweenClosed(-4, 63, -3, 8, 64, 4)) level.setBlockAndUpdate(pos, Blocks.SMOOTH_STONE.defaultBlockState());
        // A 3x3 pool refills itself, so the pump runs for the whole capture.
        for (BlockPos pos : BlockPos.betweenClosed(-1, 64, -1, 1, 64, 1)) level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(PUMP, GCBlocks.WATER_PUMP.defaultBlockState());
        level.setBlockAndUpdate(CONDENSER, GCBlocks.MOISTURE_CONDENSER.defaultBlockState());
        level.setBlockAndUpdate(ELECTROLYZER, GCBlocks.WATER_ELECTROLYZER.defaultBlockState());
        var pump = (WaterPumpBlockEntity) level.getBlockEntity(PUMP);
        pump.itemStorage().slot(WaterPumpBlockEntity.CHARGE_SLOT).set(GCItems.INFINITE_BATTERY, 1);
        var condenser = (MoistureCondenserBlockEntity) level.getBlockEntity(CONDENSER);
        condenser.itemStorage().slot(MoistureCondenserBlockEntity.CHARGE_SLOT).set(GCItems.INFINITE_BATTERY, 1);
        var electrolyzer = (WaterElectrolyzerBlockEntity) level.getBlockEntity(ELECTROLYZER);
        electrolyzer.itemStorage().slot(WaterElectrolyzerBlockEntity.CHARGE_SLOT).set(GCItems.INFINITE_BATTERY, 1);
        electrolyzer.fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK).set(Fluids.WATER, electrolyzer.fluidStorage().slot(WaterElectrolyzerBlockEntity.WATER_TANK).getCapacity());
        player.getInventory().setItem(0, GCBlocks.WATER_PUMP.asItem().getDefaultInstance());
        player.getInventory().setItem(1, GCBlocks.MOISTURE_CONDENSER.asItem().getDefaultInstance());
        player.getInventory().setItem(2, GCBlocks.WATER_ELECTROLYZER.asItem().getDefaultInstance());
        camera = new ArmorStand(level, 2.5, 66.4, -3.6);
        camera.moveTo(2.5, 66.4, -3.6, 0, 22);
        camera.setYHeadRot(0);
        camera.setNoGravity(true);
        camera.setInvisible(true);
        level.addFreshEntity(camera);
    }

    private static void open(Minecraft client, BlockPos pos) {
        client.getSingleplayerServer().execute(() -> {
            var player = client.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            var level = player.serverLevel();
            var state = level.getBlockState(pos);
            ((dev.galacticraft.machinelib.api.block.BaseBlock) state.getBlock()).useWithoutItem(state, level, pos, player,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
        });
    }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void capture(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(),
                message -> LoggerFactory.getLogger("WaterMachinesClientTest").info("{}", message.getString()));
    }
}

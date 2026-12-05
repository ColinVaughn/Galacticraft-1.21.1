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

package dev.galacticraft.test.compat;

import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import dan200.computercraft.impl.Peripherals;
import dev.galacticraft.mod.content.GCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

final class ComputerCraftCheck {
    private ComputerCraftCheck() {}

    static void check(MinecraftServer server) {
        expect(server, new BlockPos(0, 120, 0), GCBlocks.OXYGEN_SEALER, Set.of("galacticraft_machine", "galacticraft_oxygen_sealer"),
                List.of("getMachineStatus", "getMachineEnergy", "isSealed"));
        expect(server, new BlockPos(2, 120, 0), GCBlocks.LAUNCH_CONTROLLER, Set.of("galacticraft_machine", "galacticraft_launch_controller"),
                List.of("getRocket", "launch", "setRoute"));
    }

    private static void expect(MinecraftServer server, BlockPos pos, Block block, Set<String> types, List<String> methods) {
        var level = server.overworld();
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
        // Mirrors CC's own resolution: the capability first, then a generic peripheral.
        IPeripheral peripheral = level.getCapability(PeripheralCapability.get(), pos, Direction.UP);
        if (peripheral == null) peripheral = Peripherals.getGenericPeripheral(level, pos, Direction.UP, level.getBlockEntity(pos));
        require(peripheral != null, block + " is not a peripheral");
        if (peripheral == null) return;
        Set<String> found = new HashSet<>(peripheral.getAdditionalTypes());
        found.add(peripheral.getType());
        List<String> names = peripheral instanceof IDynamicPeripheral dynamic ? List.of(dynamic.getMethodNames()) : List.of();
        LOGGER.info("CC: {} is a peripheral of types {} with methods {}", block, found, names);
        require(found.containsAll(types), block + " lacks types " + types);
        require(names.containsAll(methods), block + " lacks methods " + methods);
    }
}

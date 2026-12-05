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

package dev.galacticraft.mod.gametest;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import dan200.computercraft.impl.Peripherals;
import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.mod.compat.computercraft.GalacticraftPeripherals;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.entity.machine.OxygenBubbleDistributorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class ComputerCraftLookup {
    private ComputerCraftLookup() {}

    static void functionsReadTheMachine(GameTestHelper context) {
        BlockPos pos = new BlockPos(1, 1, 1);
        context.setBlock(pos, GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR);
        var distributor = (OxygenBubbleDistributorBlockEntity) context.getBlockEntity(pos);
        var machine = new GalacticraftPeripherals.Machine();
        context.assertFalse(machine.getMachineStatus((MachineBlockEntity) distributor).isEmpty(), "status should read as text");
        context.assertTrue(machine.getMachineEnergyCapacity(distributor) > 0, "a distributor stores energy");
        var bubble = new GalacticraftPeripherals.BubbleDistributor();
        try {
            bubble.setBubbleTargetSize(distributor, 7);
        } catch (LuaException e) {
            context.fail("a size of 7 should be accepted: " + e.getMessage());
        }
        context.assertTrue(bubble.getBubbleTargetSize(distributor) == 7, "target size should change");
        boolean refused = false;
        try {
            bubble.setBubbleTargetSize(distributor, 0);
        } catch (LuaException expected) {
            refused = true;
        }
        context.assertTrue(refused && distributor.getTargetSize() == 7, "a zero bubble should be refused and change nothing");
    }

    static void computersSeePeripherals(GameTestHelper context) {
        expect(context, new BlockPos(1, 1, 1), GCBlocks.OXYGEN_SEALER, Set.of("galacticraft_machine", "galacticraft_oxygen_sealer"),
                List.of("getMachineStatus", "getMachineEnergy", "isSealed"));
        expect(context, new BlockPos(3, 1, 1), GCBlocks.LAUNCH_CONTROLLER, Set.of("galacticraft_machine", "galacticraft_launch_controller"),
                List.of("getRocket", "launch", "setRoute"));
    }

    private static void expect(GameTestHelper context, BlockPos pos, Block block, Set<String> types, List<String> methods) {
        context.setBlock(pos, block);
        // Mirrors CC's own resolution: the lookup first, then a generic peripheral.
        BlockPos at = context.absolutePos(pos);
        IPeripheral peripheral = PeripheralLookup.get().find(context.getLevel(), at, Direction.UP);
        if (peripheral == null) {
            peripheral = Peripherals.getGenericPeripheral(context.getLevel(), at, Direction.UP, context.getLevel().getBlockEntity(at));
        }
        context.assertTrue(peripheral != null, block + " is not a peripheral");
        Set<String> found = new HashSet<>(peripheral.getAdditionalTypes());
        found.add(peripheral.getType());
        List<String> names = peripheral instanceof IDynamicPeripheral dynamic ? List.of(dynamic.getMethodNames()) : List.of();
        context.assertTrue(found.containsAll(types), block + " types " + found + " lack " + types);
        context.assertTrue(names.containsAll(methods), block + " methods " + names + " lack " + methods);
    }
}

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

package dev.galacticraft.mod.compat.computercraft;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.GenericPeripheral;
import dan200.computercraft.api.peripheral.PeripheralType;
import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.LaunchControllerBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.OxygenBubbleDistributorBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.OxygenSealerBlockEntity;
import dev.galacticraft.mod.content.block.special.launchpad.LaunchPadBlockEntity;
import dev.galacticraft.mod.content.entity.vehicle.CargoRocketEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;

import java.util.HashMap;
import java.util.Map;

/** Fluids and items come from CC's own generic peripherals. */
public final class GalacticraftPeripherals {
    private GalacticraftPeripherals() {}

    public static void register() {
        ComputerCraftAPI.registerGenericSource(new Machine());
        ComputerCraftAPI.registerGenericSource(new Sealer());
        ComputerCraftAPI.registerGenericSource(new BubbleDistributor());
        ComputerCraftAPI.registerGenericSource(new LaunchController());
    }

    public static final class Machine implements GenericPeripheral {
        @Override
        public String id() {
            return "galacticraft:machine";
        }

        @Override
        public PeripheralType getType() {
            return PeripheralType.ofAdditional("galacticraft_machine");
        }

        @LuaFunction(mainThread = true)
        public String getMachineStatus(MachineBlockEntity machine) {
            return machine.getState().getStatusText(machine.getRedstoneMode()).getString();
        }

        @LuaFunction(mainThread = true)
        public boolean isMachineActive(MachineBlockEntity machine) {
            return machine.isActive();
        }

        @LuaFunction(mainThread = true)
        public String getRedstoneMode(MachineBlockEntity machine) {
            return machine.getRedstoneMode().getSerializedName();
        }

        @LuaFunction(mainThread = true)
        public long getMachineEnergy(MachineBlockEntity machine) {
            return machine.energyStorage().getAmount();
        }

        @LuaFunction(mainThread = true)
        public long getMachineEnergyCapacity(MachineBlockEntity machine) {
            return machine.energyStorage().getCapacity();
        }
    }

    public static final class Sealer implements GenericPeripheral {
        @Override
        public String id() {
            return "galacticraft:oxygen_sealer";
        }

        @Override
        public PeripheralType getType() {
            return PeripheralType.ofAdditional("galacticraft_oxygen_sealer");
        }

        @LuaFunction(mainThread = true)
        public boolean isSealed(OxygenSealerBlockEntity sealer) {
            return sealer.isSealed();
        }
    }

    public static final class BubbleDistributor implements GenericPeripheral {
        @Override
        public String id() {
            return "galacticraft:bubble_distributor";
        }

        @Override
        public PeripheralType getType() {
            return PeripheralType.ofAdditional("galacticraft_bubble_distributor");
        }

        @LuaFunction(mainThread = true)
        public double getBubbleSize(OxygenBubbleDistributorBlockEntity distributor) {
            return distributor.getSize();
        }

        @LuaFunction(mainThread = true)
        public int getBubbleTargetSize(OxygenBubbleDistributorBlockEntity distributor) {
            return distributor.getTargetSize();
        }

        @LuaFunction(mainThread = true)
        public void setBubbleTargetSize(OxygenBubbleDistributorBlockEntity distributor, int size) throws LuaException {
            if (size < 1) throw new LuaException("Bubble size must be at least 1");
            distributor.setTargetSize(size);
            distributor.setChanged();
        }
    }

    public static final class LaunchController implements GenericPeripheral {
        @Override
        public String id() {
            return "galacticraft:launch_controller";
        }

        @Override
        public PeripheralType getType() {
            return PeripheralType.ofAdditional("galacticraft_launch_controller");
        }

        @LuaFunction(mainThread = true)
        public int getFrequency(LaunchControllerBlockEntity controller) {
            return controller.getFrequency();
        }

        @LuaFunction(mainThread = true)
        public int getDestination(LaunchControllerBlockEntity controller) {
            return controller.getDestination();
        }

        @LuaFunction(mainThread = true)
        public void setRoute(LaunchControllerBlockEntity controller, int frequency, int destination) throws LuaException {
            if (!controller.configure(frequency, destination, controller.getCondition().ordinal(), controller.getOptions())) {
                throw new LuaException("Invalid or taken frequency/destination");
            }
        }

        @LuaFunction(mainThread = true)
        public boolean canRoute(LaunchControllerBlockEntity controller) {
            return controller.canRoute();
        }

        /** Fuel and capacity are in millibuckets. */
        @LuaFunction(mainThread = true)
        public Map<String, Object> getRocket(LaunchControllerBlockEntity controller) {
            LaunchPadBlockEntity pad = controller.getConnectedPad();
            if (pad == null) return null;
            Map<String, Object> info = new HashMap<>();
            if (pad.getDockedEntity() instanceof CargoRocketEntity cargo) {
                info.put("type", "cargo");
                info.put("fuel", cargo.getFuelTankAmount() / 81);
                info.put("capacity", cargo.getFuelTankCapacity() / 81);
            } else if (pad.getDockedEntity() instanceof RocketEntity rocket) {
                info.put("type", "rocket");
                info.put("fuel", rocket.getFuel() / 81);
                info.put("capacity", rocket.getFuelTankCapacity() / 81);
                info.put("crewed", !rocket.getPassengers().isEmpty());
            } else {
                return null;
            }
            return info;
        }

        @LuaFunction(mainThread = true)
        public boolean launch(LaunchControllerBlockEntity controller) {
            LaunchPadBlockEntity pad = controller.getConnectedPad();
            if (pad == null) return false;
            if (pad.getDockedEntity() instanceof CargoRocketEntity cargo) return cargo.ignite();
            if (pad.getDockedEntity() instanceof RocketEntity rocket) return rocket.igniteFromController();
            return false;
        }
    }
}

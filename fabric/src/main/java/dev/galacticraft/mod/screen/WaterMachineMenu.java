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

package dev.galacticraft.mod.screen;

import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.machinelib.api.menu.MachineMenu;
import dev.galacticraft.machinelib.api.menu.MenuData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class WaterMachineMenu<M extends MachineBlockEntity & WaterMachineMenu.Readout> extends MachineMenu<M> {
    public int readoutA;
    public int readoutB;

    public interface Readout {
        int readoutA();
        int readoutB();
    }

    public WaterMachineMenu(MenuType<? extends MachineMenu<M>> type, int id, Player player, M machine) {
        super(type, id, player, machine);
    }

    public WaterMachineMenu(MenuType<? extends MachineMenu<M>> type, int id, Inventory inventory, BlockPos pos) {
        super(type, id, inventory, pos, 8, 84);
    }

    @Override
    public void registerData(MenuData data) {
        super.registerData(data);
        data.registerInt(this.be::readoutA, value -> this.readoutA = value);
        data.registerInt(this.be::readoutB, value -> this.readoutB = value);
    }
}

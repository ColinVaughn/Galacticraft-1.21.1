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

package dev.galacticraft.mod.client.gui.screen.ingame;

import dev.galacticraft.mod.content.block.entity.machine.WaterPumpBlockEntity;
import dev.galacticraft.mod.screen.WaterMachineMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class WaterPumpScreen extends WaterMachineScreen<WaterPumpBlockEntity> {
    public WaterPumpScreen(WaterMachineMenu<WaterPumpBlockEntity> menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "water_pump");
    }

    @Override
    protected float gauge() {
        return menu.readoutB / (float) (WaterPumpBlockEntity.TICKS_PER_BUCKET - 1);
    }

    @Override
    protected Component detail() {
        if (menu.readoutA < 0) return Component.translatable("ui.galacticraft.water_pump.unlimited");
        if (menu.readoutA == 0) return Component.translatable("ui.galacticraft.water_pump.no_source");
        return Component.translatable("ui.galacticraft.water_pump.sources", menu.readoutA);
    }

    @Override
    protected Component gaugeTooltip() {
        return Component.translatable("ui.galacticraft.water_pump.stroke", 20 / WaterPumpBlockEntity.TICKS_PER_BUCKET);
    }
}

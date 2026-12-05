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

import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.machinelib.client.api.screen.MachineScreen;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.screen.WaterMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public abstract class WaterMachineScreen<M extends MachineBlockEntity & WaterMachineMenu.Readout> extends MachineScreen<M, WaterMachineMenu<M>> {
    static final int GAUGE_X = 50, GAUGE_Y = 19, GAUGE_WIDTH = 70, GAUGE_HEIGHT = 5;
    static final int GAUGE_U = 0, GAUGE_V = 168;
    private static final int TEXT = 0x404040;
    private final ResourceLocation background;

    protected WaterMachineScreen(WaterMachineMenu<M> menu, Inventory inventory, Component title, String texture) {
        this(menu, title, Constant.id("textures/gui/" + texture + ".png"));
    }

    private WaterMachineScreen(WaterMachineMenu<M> menu, Component title, ResourceLocation texture) {
        super(menu, title, texture);
        this.background = texture;
    }

    /** Gauge fill from 0 to 1. */
    protected abstract float gauge();

    protected abstract Component detail();

    protected abstract Component gaugeTooltip();

    @Override
    protected void renderMachineBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int width = Math.round(GAUGE_WIDTH * Math.clamp(gauge(), 0, 1));
        if (width > 0) graphics.blit(background, leftPos + GAUGE_X, topPos + GAUGE_Y, GAUGE_U, GAUGE_V, width, GAUGE_HEIGHT);
        if (mouseIn(mouseX, mouseY, leftPos + GAUGE_X - 1, topPos + GAUGE_Y - 1, GAUGE_WIDTH + 2, GAUGE_HEIGHT + 2)) {
            setTooltipForNextRenderPass(gaugeTooltip());
        }
    }

    @Override
    protected void drawTitle(GuiGraphics graphics) {
        graphics.drawString(font, title, 88 - font.width(title) / 2, 5, TEXT, false);
        Component status = menu.state.getStatusText(menu.redstoneMode);
        graphics.drawString(font, status, 88 - font.width(status) / 2, 32, TEXT, false);
        Component detail = detail();
        graphics.drawString(font, detail, 88 - font.width(detail) / 2, 44, TEXT, false);
        graphics.drawString(font, playerInventoryTitle, 28, 73, TEXT, false);
    }
}

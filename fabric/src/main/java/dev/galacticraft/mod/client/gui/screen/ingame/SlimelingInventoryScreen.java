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
package dev.galacticraft.mod.client.gui.screen.ingame;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.screen.SlimelingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class SlimelingInventoryScreen extends AbstractContainerScreen<SlimelingMenu> {
    private static final ResourceLocation PANEL = Constant.id("textures/gui/slimeling_inventory.png");

    public SlimelingInventoryScreen(SlimelingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 210;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = this.leftPos + 151, y = this.topPos + 108;
        if (this.menu.slimeling != null && mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            var slimeling = this.menu.slimeling;
            this.minecraft.player.closeContainer();
            this.minecraft.setScreen(new SlimelingScreen(slimeling));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float delta, int mouseX, int mouseY) {
        if (this.menu.slimeling != null) SlimelingScreen.drawSlimelingWindow(graphics, this.menu.slimeling, this.leftPos, this.topPos, mouseX, mouseY);
        graphics.blit(PANEL, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        if (this.menu.slimeling != null) SlimelingScreen.drawColor(graphics, this.font, this.menu.slimeling, this.leftPos, this.topPos, PANEL);
        graphics.blit(PANEL, this.leftPos + 151, this.topPos + 108, 176, 27, 18, 18);
        graphics.blit(PANEL, this.leftPos + 8, this.topPos + 29, 176, 9, 18, 18);
        if (this.menu.hasBag()) for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) {
            graphics.blit(PANEL, this.leftPos + 7 + column * 18, this.topPos + 53 + row * 18, 176, 9, 18, 18);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}

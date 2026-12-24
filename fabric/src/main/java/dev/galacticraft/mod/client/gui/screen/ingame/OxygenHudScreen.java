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

import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.api.config.HudPosition;
import dev.galacticraft.mod.client.gui.overlay.OxygenOverlay;
import dev.galacticraft.mod.config.ConfigImpl;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class OxygenHudScreen extends Screen {
    private static final Component HINT = Component.translatable(Translations.Ui.OXYGEN_HUD_HINT);

    private final ConfigImpl config = (ConfigImpl) Galacticraft.CONFIG;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public OxygenHudScreen() {
        super(Component.translatable(Translations.Keybindings.MOVE_OXYGEN_HUD));
    }

    @Override
    protected void init() {
        int y = this.height / 2 + 10;
        this.addRenderableWidget(Button.builder(Component.translatable("controls.reset"),
                button -> this.config.setOxygenHudPosition(ConfigImpl.DEFAULT_OXYGEN_HUD_POSITION)).bounds(this.width / 2 - 82, y, 80, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE,
                button -> this.onClose()).bounds(this.width / 2 + 2, y, 80, 20).build());
    }

    private int left() {
        return this.config.oxygenHudPosition().left(OxygenOverlay.width(this.minecraft.player), this.width);
    }

    private int top() {
        return this.config.oxygenHudPosition().top(OxygenOverlay.HEIGHT, this.height);
    }

    private boolean isOverTanks(double mouseX, double mouseY) {
        int left = this.left();
        int top = this.top();
        return mouseX >= left && mouseX < left + OxygenOverlay.width(this.minecraft.player) && mouseY >= top && mouseY < top + OxygenOverlay.HEIGHT;
    }

    private void moveTo(int left, int top) {
        this.config.setOxygenHudPosition(HudPosition.of(left, top,
                OxygenOverlay.width(this.minecraft.player), OxygenOverlay.HEIGHT, this.width, this.height));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Checked before the buttons, so tanks dropped on top of one can be picked up again.
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.isOverTanks(mouseX, mouseY)) {
            this.dragging = true;
            this.grabX = mouseX - this.left();
            this.grabY = mouseY - this.top();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.dragging) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        this.moveTo((int) Math.round(mouseX - this.grabX), (int) Math.round(mouseY - this.grabY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT -> this.moveTo(this.left() - 1, this.top());
            case GLFW.GLFW_KEY_RIGHT -> this.moveTo(this.left() + 1, this.top());
            case GLFW.GLFW_KEY_UP -> this.moveTo(this.left(), this.top() - 1);
            case GLFW.GLFW_KEY_DOWN -> this.moveTo(this.left(), this.top() + 1);
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 24, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, HINT, this.width / 2, this.height / 2 - 10, 0xFFAAAAAA);
        OxygenOverlay.drawOxygenTanks(graphics, this.minecraft.player, this.left(), this.top());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // No blur, so the rest of the HUD stays visible.
    }

    @Override
    public void removed() {
        this.config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

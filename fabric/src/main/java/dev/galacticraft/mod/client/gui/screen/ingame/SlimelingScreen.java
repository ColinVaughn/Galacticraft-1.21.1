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

import dev.architectury.networking.NetworkManager;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.entity.SlimelingRenderer;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import dev.galacticraft.mod.network.c2s.SlimelingActionPayload;
import dev.galacticraft.mod.network.s2c.OpenSlimelingScreenPayload;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class SlimelingScreen extends Screen {
    static final ResourceLocation PANEL = Constant.id("textures/gui/slimeling_panel.png");
    private static final int WIDTH = 176, HEIGHT = 147;

    private final SlimelingEntity slimeling;
    private EditBox nameField;
    private Button stayButton;
    private int left, top;

    public SlimelingScreen(SlimelingEntity slimeling) {
        super(Component.translatable("entity.galacticraft.slimeling"));
        this.slimeling = slimeling;
    }

    public static void open(int entityId, byte screen) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.level.getEntity(entityId) instanceof SlimelingEntity slimeling)) return;
        // A server menu still open here would close later and wipe this screen, so close it first.
        if (minecraft.player != null && minecraft.player.containerMenu != minecraft.player.inventoryMenu) minecraft.player.closeContainer();
        minecraft.setScreen(screen == OpenSlimelingScreenPayload.FEED ? new SlimelingFeedScreen(slimeling) : new SlimelingScreen(slimeling));
    }

    static void send(SlimelingEntity slimeling, byte action, String text) {
        NetworkManager.sendToServer(new SlimelingActionPayload(slimeling.getId(), action, text));
    }

    boolean isOwner() {
        return this.minecraft != null && this.minecraft.player != null && this.slimeling.isOwnedBy(this.minecraft.player);
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        this.stayButton = this.addRenderableWidget(Button.builder(Component.empty(),
                button -> send(this.slimeling, SlimelingEntity.ACTION_SIT, "")).bounds(this.left + 120, this.top + 122, 50, 20).build());
        this.stayButton.active = this.isOwner();
        this.nameField = new EditBox(this.font, this.left + 44, this.top + 59, 103, 12, Component.translatable(Translations.Slimeling.NAME));
        this.nameField.setBordered(false);
        this.nameField.setMaxLength(30);
        this.nameField.setValue(this.slimeling.hasCustomName() ? this.slimeling.getCustomName().getString() : "");
        this.nameField.setHint(Component.translatable(Translations.Slimeling.UNNAMED));
        this.nameField.setEditable(this.isOwner());
        this.nameField.setResponder(name -> send(this.slimeling, SlimelingEntity.ACTION_RENAME, name));
        this.addRenderableWidget(this.nameField);
        if (this.isOwner()) this.setInitialFocus(this.nameField);
    }

    @Override
    public void tick() {
        if (!this.slimeling.isAlive()) this.onClose();
        this.stayButton.setMessage(Component.translatable(this.slimeling.isInSittingPose() ? Translations.Slimeling.FOLLOW : Translations.Slimeling.SIT));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = this.left + 151, y = this.top + 76;
        if (this.isOwner() && mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            send(this.slimeling, SlimelingEntity.ACTION_OPEN_INVENTORY, "");
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderBackground(graphics, mouseX, mouseY, delta);
        drawSlimelingWindow(graphics, this.slimeling, this.left, this.top, mouseX, mouseY);
        graphics.blit(PANEL, this.left, this.top, 0, 0, WIDTH, HEIGHT);
        drawColor(graphics, this.font, this.slimeling, this.left, this.top, PANEL);
        graphics.blit(PANEL, this.left + 151, this.top + 76, 176, 9, 18, 18);
        graphics.fill(this.left + 40, this.top + 55, this.left + 156, this.top + 70, 0xFFA0A0A0);
        graphics.fill(this.left + 41, this.top + 56, this.left + 155, this.top + 69, 0xFF000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int x = this.left + 10, y = this.top + 59;
        graphics.drawString(this.font, Component.translatable(Translations.Slimeling.NAME).append(": "), x, y, 0x404040, false);
        graphics.drawString(this.font, Component.translatable(Translations.Slimeling.OWNER).append(": " + this.slimeling.getOwnerName()), x, y + 13, 0x404040, false);
        graphics.drawString(this.font, Component.translatable(Translations.Slimeling.KILLS).append(": " + this.slimeling.getKills()), x, y + 26, 0x404040, false);
        graphics.drawString(this.font, Component.translatable(Translations.Slimeling.SCALE).append(": " + percent(this.slimeling.getGrowth() / (float) SlimelingEntity.MAX_GROWTH) + "%"), x, y + 39, 0x404040, false);
        graphics.drawString(this.font, Component.translatable(Translations.Slimeling.DAMAGE).append(": " + Math.round(this.slimeling.getDamage() * 100.0F) / 100.0F), x, y + 52, 0x404040, false);
        Component food = Component.translatable(Translations.Slimeling.FOOD).append(": ");
        graphics.drawString(this.font, food, x, y + 65, 0x404040, false);
        ItemStack favorite = new ItemStack(this.slimeling.getFavoriteFood());
        int foodX = x + this.font.width(food), foodY = y + 61;
        graphics.renderItem(favorite, foodX, foodY);
        Component status = Component.translatable(this.slimeling.isInSittingPose() ? Translations.Slimeling.SITTING : Translations.Slimeling.FOLLOWING);
        graphics.drawString(this.font, status, this.left + 145 - this.font.width(status) / 2, this.top + 112, 0x404040, false);
        if (mouseX >= foodX && mouseX < foodX + 16 && mouseY >= foodY && mouseY < foodY + 16) {
            graphics.renderTooltip(this.font, favorite, mouseX, mouseY);
        }
    }

    static String percent(float fraction) {
        return String.valueOf(Math.round(fraction * 1000.0F) / 10.0F);
    }

    static void drawSlimelingWindow(GuiGraphics graphics, SlimelingEntity slimeling, int left, int top, int mouseX, int mouseY) {
        graphics.fill(left + 5, top + 5, left + 171, top + 48, 0xFF000000);
        SlimelingRenderer.renderingInGui = true;
        try {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, left + 5, top + 5, left + 171, top + 48, 34, 0.0625F, mouseX, mouseY, slimeling);
        } finally {
            SlimelingRenderer.renderingInGui = false;
        }
    }

    static void drawColor(GuiGraphics graphics, Font font, SlimelingEntity slimeling, int left, int top, ResourceLocation panel) {
        int color = slimeling.getColor();
        int[] shift = {16, 8, 0};
        int[] text = {0xFFFF0000, 0xFF00FF00, 0xFF0000FF};
        for (int i = 0; i < 3; i++) {
            int y = top + 9 + i * 13;
            graphics.blit(panel, left + 161, y, 176 + i * 9, 0, 9, 9);
            String value = percent((color >> shift[i] & 255) / 255.0F) + "% ";
            graphics.drawString(font, value, left + 161 - font.width(value), y + 1, text[i], true);
        }
    }
}

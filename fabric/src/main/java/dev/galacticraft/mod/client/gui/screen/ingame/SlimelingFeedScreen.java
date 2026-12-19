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
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SlimelingFeedScreen extends Screen {
    private static final ResourceLocation PANEL = Constant.id("textures/gui/slimeling_feed.png");
    private static final int WIDTH = 138, HEIGHT = 51;

    private final SlimelingEntity slimeling;
    private Button grow, breed, strengthen, heal;

    public SlimelingFeedScreen(SlimelingEntity slimeling) {
        super(Component.translatable("entity.galacticraft.slimeling"));
        this.slimeling = slimeling;
    }

    @Override
    protected void init() {
        int top = (this.height - HEIGHT) / 2;
        int center = this.width / 2;
        this.grow = this.addRenderableWidget(this.button(Translations.Slimeling.GROW, SlimelingEntity.ACTION_GROW, center - 65, top - 15));
        this.breed = this.addRenderableWidget(this.button(Translations.Slimeling.BREED, SlimelingEntity.ACTION_BREED, center + 1, top - 15));
        this.strengthen = this.addRenderableWidget(this.button(Translations.Slimeling.STRENGTHEN, SlimelingEntity.ACTION_STRENGTHEN, center - 65, top + 7));
        this.heal = this.addRenderableWidget(this.button(Translations.Slimeling.HEAL, SlimelingEntity.ACTION_HEAL, center + 1, top + 7));
        this.tick();
    }

    private Button button(String key, byte action, int x, int y) {
        return Button.builder(Component.translatable(key), b -> {
            SlimelingScreen.send(this.slimeling, action, "");
            this.minecraft.setScreen(null);
        }).bounds(x, y, 64, 20).build();
    }

    @Override
    public void tick() {
        if (!this.slimeling.isAlive()) {
            this.minecraft.setScreen(null);
            return;
        }
        this.heal.active = this.slimeling.getHealth() < Math.floor(this.slimeling.getMaxHealth());
        this.grow.active = this.slimeling.getGrowth() < SlimelingEntity.MAX_GROWTH;
        this.strengthen.active = this.slimeling.getAttackPower() < SlimelingEntity.MAX_ATTACK_POWER;
        this.breed.active = !this.slimeling.isInLove() && !this.slimeling.isBaby();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !this.grow.active && !this.breed.active && !this.strengthen.active && !this.heal.active;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.blit(PANEL, (this.width - WIDTH) / 2, (this.height - HEIGHT) / 2 - 20, 0, 0, WIDTH, HEIGHT);
    }
}

/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.client.gui.overlay;

import com.mojang.blaze3d.platform.Window;
import dev.galacticraft.impl.internal.accessor.LivingEntityOxygenAccessor;
import dev.galacticraft.machinelib.client.api.util.GraphicsUtil;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.api.config.HudPosition;
import dev.galacticraft.mod.client.gui.screen.ingame.OxygenHudScreen;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.content.entity.vehicle.LanderEntity;
import dev.galacticraft.mod.content.item.OxygenTankItem;
import dev.galacticraft.mod.tag.GCItemTags;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

public class OxygenOverlay {
    public static final int HEIGHT = Constant.ScreenTexture.OXYGEN_TANK_HEIGHT;
    private static final int TANK_SPACING = 4;
    private static long tickCount;
    private static final Component WARNING_TEXT = Component.translatable(Translations.Ui.OXYGEN_WARNING);
    private static final Component INVALID_SETUP = Component.translatable(Translations.Ui.OXYGEN_SETUP_INVALID);

    public static void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.hideGui && mc.level != null && mc.player != null && !(mc.player.isSpectator() || mc.player.isCreative())) {
            if (mc.player.getVehicle() instanceof LanderEntity) {
                return;
            }

            boolean nonBreathable = !mc.level.getDefaultBreathable();
            Container gear = mc.player.galacticraft$getGearInv();
            boolean hasEquippedSetup = gear.getContainerSize() > GCAccessorySlots.OXYGEN_GEAR_SLOT
                    && gear.getItem(GCAccessorySlots.OXYGEN_MASK_SLOT).is(GCItemTags.OXYGEN_MASKS)
                    && gear.getItem(GCAccessorySlots.OXYGEN_GEAR_SLOT).is(GCItemTags.OXYGEN_GEAR);
            boolean hasMaskAndGear = hasEquippedSetup || mc.player.galacticraft$hasMaskAndGear();
            if (nonBreathable || hasMaskAndGear) {
                HudPosition position = Galacticraft.CONFIG.oxygenHudPosition();
                int x = position.left(width(mc.player), graphics.guiWidth());
                int y = position.top(HEIGHT, graphics.guiHeight());
                // The editor draws the tanks itself, above its buttons.
                boolean hasOxygen = mc.screen instanceof OxygenHudScreen ? hasOxygen(mc.player) : drawOxygenTanks(graphics, mc.player, x, y);

                boolean headBreathable = ((LivingEntityOxygenAccessor) mc.player).galacticraft$isEyePositionBreathable();
                if (nonBreathable && !((hasMaskAndGear && hasOxygen) || headBreathable)) {
                    drawSuffocationWarning(graphics, mc);
                } else if (nonBreathable && (!hasMaskAndGear || !hasOxygen)) {
                    // Less obtrusive warning for if the player currently has oxygen, but has an invalid oxygen setup
                    graphics.pose().pushPose();
                    graphics.pose().scale(2.0F, 2.0F, 0.0F);
                    graphics.pose().translate(0.5F * x + 0.25F * (width(mc.player) - 14), 0.5F * y + 0.25F * (HEIGHT - 14), 0.0F);
                    graphics.blit(Constant.ScreenTexture.WARNING_SIGN, 0, 0, 0.0F, 0.0F, 7, 7, 8, 8);
                    graphics.pose().popPose();
                }
            }
        }
    }

    public static int width(Player player) {
        return player.galacticraft$getOxygenTanks().getContainerSize() * (Constant.ScreenTexture.OXYGEN_TANK_WIDTH + TANK_SPACING) - TANK_SPACING;
    }

    private static boolean hasOxygen(Player player) {
        Container inv = player.galacticraft$getOxygenTanks();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.getItem() instanceof OxygenTankItem && OxygenTankItem.getStorage(stack).getAmount() > 0) return true;
        }
        return false;
    }

    public static boolean drawOxygenTanks(GuiGraphics graphics, Player player, int left, int y) {
        Container inv = player.galacticraft$getOxygenTanks();
        final int outline = 0x99FFFFFF;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            int x = left + i * (Constant.ScreenTexture.OXYGEN_TANK_WIDTH + TANK_SPACING);

            long amount = 0;
            long capacity = 1;

            var stack = inv.getItem(i);
            if (stack.getItem() instanceof OxygenTankItem) {
                var storage = OxygenTankItem.getStorage(stack);
                amount = storage.getAmount();
                capacity = storage.getCapacity();
            }

            graphics.fill(x - 1, y - 1, x + Constant.ScreenTexture.OXYGEN_TANK_WIDTH + 1, y + Constant.ScreenTexture.OXYGEN_TANK_HEIGHT + 1, outline);
            GraphicsUtil.drawCapacitor(graphics, x, y, capacity, amount, true);
        }
        return hasOxygen(player);
    }

    private static void drawSuffocationWarning(GuiGraphics graphics, Minecraft mc) {
        final Window scaledresolution = mc.getWindow();
        final int width = scaledresolution.getGuiScaledWidth();
        final int height = scaledresolution.getGuiScaledHeight();
        final int textWidth = mc.font.width(WARNING_TEXT);
        final int topY = height / 8 - 16;
        final float offset = 0.25F * (float) (width - 2 * textWidth + 2);

        graphics.pose().pushPose();
        graphics.pose().scale(2.0F, 2.0F, 0.0F);
        graphics.pose().translate(offset, 0.0F, 0.0F);

        graphics.blit(Constant.ScreenTexture.WARNING_SIGN, -11, topY, 0.0F, 0.0F, 7, 7, 8, 8);
        graphics.drawString(mc.font, WARNING_TEXT, 0, topY, FastColor.ARGB32.color(255, 255, 0, 0), false);
        graphics.blit(Constant.ScreenTexture.WARNING_SIGN, textWidth + 3, topY, 0.0F, 0.0F, 7, 7, 8, 8);

        if (mc.player.isAlive()) {
            graphics.pose().translate(-offset, 0.0F, 0.0F);

            final int alpha = (int) (200 * (Math.sin(tickCount) * 0.5F + 0.5F)) + 5;
            graphics.drawString(mc.font, INVALID_SETUP, width / 4 - mc.font.width(INVALID_SETUP) / 2, height / 8,
                    FastColor.ARGB32.color(alpha, alpha, alpha, alpha), false);
        }

        graphics.pose().popPose();
    }

    public static void clientTick() {
        tickCount++;
    }
}

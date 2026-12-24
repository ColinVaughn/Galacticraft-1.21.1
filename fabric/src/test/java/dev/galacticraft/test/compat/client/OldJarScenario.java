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
package dev.galacticraft.test.compat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;

import static dev.galacticraft.test.compat.client.ClientScenarios.require;

/** Put a Boobcat Edition release jar in the run's mods folder first, and run with a newer -Pmod.version. */
public final class OldJarScenario implements ClientScenario {
    private int ticks;

    @Override
    public boolean readyForWorld(Minecraft client) {
        if (client.screen instanceof AccessibilityOnboardingScreen onboarding) {
            onboarding.onClose();
            return false;
        }
        ticks++;
        if (client.screen instanceof ConfirmScreen popup) {
            if (ticks < 60) return false;
            Screenshot.grab(client.gameDirectory, "old-jar.png", client.getMainRenderTarget(), message -> {});
            ((Button) popup.children().get(1)).onPress();
            require(client.screen instanceof TitleScreen, "Continue did not return to the title screen");
            return true;
        }
        if (ticks < 400) return false;
        require(false, "no old jar popup on the title screen");
        return true;
    }

    @Override
    public boolean tick(Minecraft client, int ticks) {
        return true;
    }
}
